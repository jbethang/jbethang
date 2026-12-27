package org.thakhin.keyboard;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.ArrayList;

public final class KeyboardService extends InputMethodService {
    private enum Mode {MY,EN,NUM,SYM,EMOJI,EXTRA}
    private enum Panel {NONE,MENU,CLIPBOARD,PHRASES,CALCULATOR,CALC_SETTINGS,CONVERTER,TRANSLATION,HAND,HEIGHT}
    private Panel panel=Panel.NONE;
    private String toolText="",converted="",calcText=""; private boolean calcDone=false;
    private FrameLayout floatingRoot; private LinearLayout floatingCard;
    private int floatingX=-1,floatingY=-1;
    private Mode mode=Mode.MY,lastLanguage=Mode.MY;
    private boolean shift=false,pendingE=false,privateField=false,romanAllowed=false,visible=false;
    private final RomanInput roman=new RomanInput();
    private LinearLayout keyboard,candidateRow;
    private IconKey micKey;
    private Typeface myFont;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private ThemePalette palette;private int themeKey,themeAction,themeInk,themeAccent;
    private SpeechRecognizer recognizer;
    private VoiceSession voiceSession;
    private boolean voiceProcessing=false;
    private TextView voicePreview;
    private long speechEditorGeneration=0;
    private LiveTranslation liveTranslation;
    private boolean translateConsentVisible=false;
    private long translateEditorGeneration;
    private int editorSelectionStart=-1,editorSelectionEnd=-1;
    private TextView translateSource,translatePreview;
    private Button translateAccept;
    private Runnable translateDebounce;
    private java.util.concurrent.Future<?> translateFuture;
    private final java.util.concurrent.ExecutorService translateWorker=java.util.concurrent.Executors.newSingleThreadExecutor();
    private android.graphics.Bitmap customLogo;
    private EmojiCatalog emojis;
    private int emojiGroup=0,emojiPage=0,flagMode=0;
    private String[] glideChoices=new String[0];
    private String glideToken="";
    private volatile EnglishSpelling englishSpelling;
    private volatile MyanmarSpelling myanmarSpelling;
    private String undoOriginal="",undoReplacement="";
    private boolean mySwipeComposing=false,myToolbarOpen=true;private String[] mySwipeChoices=new String[0];
    private Button repeatDelete;
    private boolean repeating=false;

    private SharedPreferences prefs(){return getSharedPreferences("appearance",MODE_PRIVATE);}
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private InputConnection connection(){return getCurrentInputConnection();}
    private void say(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void readTheme(){
        boolean dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        palette=ThemePalette.get(prefs().getInt("theme",0),dark);
        themeKey=palette.key;themeAction=palette.action;themeInk=palette.ink;themeAccent=palette.accent;
    }
    @Override public void onCreate(){super.onCreate();try{myFont=Typeface.createFromAsset(getAssets(),"NotoSansMyanmar-Regular.ttf");}catch(Exception ignored){}new Thread(()->{try{englishSpelling=new EnglishSpelling(new java.io.InputStreamReader(getAssets().open("english-lexicon.txt"),java.nio.charset.StandardCharsets.UTF_8));handler.post(()->{if(visible)updateCandidates();});}catch(java.io.IOException ignored){}},"thakhin-spelling").start();new Thread(()->{try{myanmarSpelling=new MyanmarSpelling(new java.io.InputStreamReader(getAssets().open("myanmar-lexicon.tsv"),java.nio.charset.StandardCharsets.UTF_8));handler.post(()->{if(visible)updateCandidates();});}catch(java.io.IOException ignored){}},"thakhin-myanmar-spelling").start();}
    @Override public boolean onEvaluateFullscreenMode(){return false;}
    @Override public void onStartInput(EditorInfo info,boolean restarting){
        super.onStartInput(info,restarting);
        ++speechEditorGeneration;editorSelectionStart=info==null?-1:info.initialSelStart;editorSelectionEnd=info==null?-1:info.initialSelEnd;stopVoice();closeLiveTranslation(false);
        if(!restarting){clearUndo();stopVoice();roman.clear();clearMyanmarSwipe();pendingE=false;panel=Panel.NONE;toolText="";converted="";calcText="";myToolbarOpen=true;}
        privateField=false;romanAllowed=false;
        if(info!=null){int type=info.inputType,cls=type&InputType.TYPE_MASK_CLASS,var=type&InputType.TYPE_MASK_VARIATION;
            privateField=(cls==InputType.TYPE_CLASS_TEXT&&(var==InputType.TYPE_TEXT_VARIATION_PASSWORD||var==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||var==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))||(cls==InputType.TYPE_CLASS_NUMBER&&var==InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            boolean plain=cls==InputType.TYPE_CLASS_TEXT&&!privateField&&var!=InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS&&var!=InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS&&var!=InputType.TYPE_TEXT_VARIATION_URI;
            romanAllowed=plain&&(type&InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)==0;
            if(cls==InputType.TYPE_CLASS_NUMBER||cls==InputType.TYPE_CLASS_PHONE||cls==InputType.TYPE_CLASS_DATETIME){mode=Mode.NUM;}
            else if(privateField||!plain){mode=Mode.EN;}else if(mode==Mode.NUM||mode==Mode.SYM||mode==Mode.EMOJI||mode==Mode.EXTRA)mode=lastLanguage;
        }
        if(privateField){stopVoice();roman.clear();clearMyanmarSwipe();pendingE=false;panel=Panel.NONE;toolText="";converted="";}
    }
    @Override public void onStartInputView(EditorInfo info,boolean restarting){super.onStartInputView(info,restarting);visible=true;refresh();}
    @Override public void onFinishInputView(boolean finishingInput){visible=false;stopRepeat();stopVoice();closeLiveTranslation(false);finishRoman();pendingE=false;panel=Panel.NONE;toolText="";converted="";super.onFinishInputView(finishingInput);}
    @Override public void onFinishInput(){stopVoice();closeLiveTranslation(false);roman.clear();clearMyanmarSwipe();pendingE=false;super.onFinishInput();}
    @Override public void onDestroy(){visible=false;stopVoice();closeLiveTranslation(false);translateWorker.shutdownNow();stopRepeat();handler.removeCallbacksAndMessages(null);super.onDestroy();}
    @Override public void onUpdateSelection(int oldStart,int oldEnd,int newStart,int newEnd,int candStart,int candEnd){
        super.onUpdateSelection(oldStart,oldEnd,newStart,newEnd,candStart,candEnd);
        editorSelectionStart=newStart;editorSelectionEnd=newEnd;
        if(voiceSession!=null&&(oldStart!=newStart||oldEnd!=newEnd))stopVoice();
        if(liveTranslation!=null&&(oldStart!=newStart||oldEnd!=newEnd)){closeLiveTranslation(true);return;}
        if(!visible||privateField||panel!=Panel.NONE)return;
        if(romanAllowed){RomanInput.Editor editor=romanEditor();if(editor!=null)roman.syncSelection(editor,newStart,newEnd,candEnd);}
        if(mySwipeComposing&&(newStart!=newEnd||(candEnd>=0&&newEnd!=candEnd)))finishMyanmarSwipe();
        if(newStart!=newEnd){pendingE=false;clearUndo();}
        updateCandidates();
    }
    @Override public View onCreateInputView(){return createKeyboard();}
    private void refresh(){setInputView(createKeyboard());}
    private LinearLayout rowContainer(){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);return row;}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private Button style(Button b,String label,boolean action,int fontSize){
        b.setAllCaps(false);b.setText(label);b.setTextColor(themeInk);b.setTextSize(fontSize);b.setGravity(Gravity.CENTER);b.setPadding(dp(1),0,dp(1),0);b.setMinWidth(0);b.setMinHeight(0);b.setMinimumWidth(0);b.setMinimumHeight(0);b.setIncludeFontPadding(true);b.setBackground(shape(action?themeAction:themeKey,palette.radius));b.setElevation(0);b.setStateListAnimator(null);if(myFont!=null&&label.matches("(?s).*[\\u1000-\\u109f].*"))b.setTypeface(myFont);return b;
    }
    private Button make(String label,boolean action,int fontSize){return style(new Button(this),label,action,fontSize);}
    private void add(LinearLayout row,Button b,float weight,int height){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(height),weight);p.setMargins(dp(1.5f),dp(1.5f),dp(1.5f),dp(1.5f));row.addView(b,p);}
    private boolean landscape(){return getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE;}
    private int letterHeight(){int preferred=prefs().getInt("keyHeight",56);return mode==Mode.MY?ThemePalette.myKeyHeight(preferred,landscape()):mode==Mode.EMOJI?ThemePalette.keyHeight(preferred,landscape())-7:ThemePalette.keyboardRowHeight(preferred,landscape(),4);}
    private int toolHeight(){return mode==Mode.MY?30:36;}
    private int candidateHeight(){return 43;}
    private int fontSize(){return ThemePalette.fontSize(prefs().getInt("myFontSize",26));}
    private View createKeyboard(){
        readTheme();floatingRoot=null;floatingCard=null;voicePreview=null;translateSource=null;translatePreview=null;translateAccept=null;candidateRow=null; if(panel!=Panel.NONE)return wrap(createToolPanel());customLogo=LogoStore.read(this,ThemePalette.normalize(prefs().getInt("theme",0)));keyboard=liveTranslation==null&&romanAllowed&&!privateField&&((mode==Mode.EN&&prefs().getBoolean("glide",true))||(mode==Mode.MY&&prefs().getBoolean("myGlide",true)))?new GlideLayout(this,themeAccent,this::onSwipe):new LinearLayout(this);keyboard.setOrientation(LinearLayout.VERTICAL);keyboard.setPadding(dp(3),dp(2),dp(3),dp(4));keyboard.setBackground(new ThemeArt.Backdrop(palette));micKey=null;
        if(mode==Mode.MY){if(liveTranslation!=null)addLiveTranslationUi();else myanmarToolbar();addVoicePreview();for(String spec:shift?MyanmarLayout.SHIFT:MyanmarLayout.MAIN)row(spec);updateCandidates();updateMic();return wrap(keyboard);}
        if(liveTranslation!=null)addLiveTranslationUi();else if(mode==Mode.EN)myanmarToolbar();
        else{LinearLayout tools=rowContainer();toolIcon(tools,"emoji","Emoji",()->changeMode(mode==Mode.EMOJI?lastLanguage:Mode.EMOJI));toolIcon(tools,"grid","Keyboard menu",()->openPanel(Panel.MENU));addMic(tools);keyboard.addView(tools);candidateRow=rowContainer();keyboard.addView(candidateRow,new LinearLayout.LayoutParams(-1,dp(candidateHeight())));}
        addVoicePreview();
        switch(mode){
          case MY:break;
          case EN:row(shift?"Q|W|E|R|T|Y|U|I|O|P":"q|w|e|r|t|y|u|i|o|p");row(shift?"A|S|D|F|G|H|J|K|L":"a|s|d|f|g|h|j|k|l");row(shift?"<SHIFT>|Z|X|C|V|B|N|M|<DEL>":"<SHIFT>|z|x|c|v|b|n|m|<DEL>");break;
          case NUM:if(lastLanguage==Mode.MY){row("၁|၂|၃|၄|၅|၆|၇|၈|၉|၀");row("1|2|3|4|5|6|7|8|9|0");}else{row("1|2|3|4|5|6|7|8|9|0");row("၁|၂|၃|၄|၅|၆|၇|၈|၉|၀");}row("@|#|$|%|&|*|+|-|=|<DEL>");row(lastLanguage==Mode.MY?"(|)|[|]|/|?|!|:|၊|။":"(|)|[|]|/|?|!|:|;|,");break;
          case SYM:row("€|£|¥|₹|₩|¢|©|®|™|•");row("@|#|$|%|&|*|+|-|=|<DEL>");row("✓|★|♥|…|~|^|_|<|>|?");break;
          case EXTRA:for(String spec:MyanmarLayout.EXTRA)row(spec);row("၁|၂|၃|၄|၅|၆|၇|၈|၉|၀|<DEL>");break;
          case EMOJI:emojiPanel();break;
        }
        row(mode==Mode.EMOJI?"<NUM>|<LANG>|<SPACE>|<DEL>|<ENTER>":(mode==Mode.SYM&&lastLanguage==Mode.MY)?"<NUM>|<LANG>|<SPACE>|<SYM>|<MORE>|<ENTER>":(mode==Mode.NUM||mode==Mode.SYM||mode==Mode.EXTRA)?"<NUM>|<LANG>|<SPACE>|<SYM>|<ENTER>":"<NUM>|<LANG>|<SPACE>|.|<ENTER>");updateCandidates();updateMic();return wrap(keyboard);
    }
    private void addVoicePreview(){
        voicePreview=new TextView(this);
        voicePreview.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        voicePreview.setPadding(dp(9),dp(4),dp(9),dp(4));
        voicePreview.setTextColor(themeInk);voicePreview.setTextSize(17);
        voicePreview.setMaxLines(2);voicePreview.setEllipsize(android.text.TextUtils.TruncateAt.START);
        voicePreview.setBackground(shape(themeAction,palette.radius));
        voicePreview.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        voicePreview.setVisibility(View.GONE);
        keyboard.addView(voicePreview,new LinearLayout.LayoutParams(-1,dp(55)));
        displayVoicePreview();
    }
    private void displayVoicePreview(){
        if(voicePreview==null)return;
        voicePreview.setVisibility(voiceSession==null?View.GONE:View.VISIBLE);
        if(voiceSession==null){voicePreview.setText("");return;}
        String message=voiceSession.transcript.preview();
        if(message.isEmpty())message=voiceProcessing?"Processing speech…":"Listening…";
        if(myFont!=null&&message.matches("(?s).*[\\u1000-\\u109f].*"))voicePreview.setTypeface(myFont);
        else voicePreview.setTypeface(Typeface.DEFAULT);
        voicePreview.setText(message);
    }
    private void addMic(LinearLayout tools){
        micKey=new IconKey(this,false,themeAccent);style(micKey,"",true,16);micKey.setContentDescription("Voice typing");micKey.setEnabled(!secureTools());micKey.setOnClickListener(v->startOrFinishVoice());add(tools,micKey,1,toolHeight());
    }
    private void myanmarToolbar(){
        LinearLayout strip=rowContainer();Button arrow=make(myToolbarOpen?"‹":"›",true,29);arrow.setContentDescription(myToolbarOpen?"Hide keyboard tools":"Show keyboard tools");arrow.setOnClickListener(v->{myToolbarOpen=!myToolbarOpen;refresh();});arrow.setOnLongClickListener(v->{openPanel(Panel.MENU);return true;});strip.addView(arrow,new LinearLayout.LayoutParams(dp(42),dp(40)));
        candidateRow=rowContainer();LinearLayout.LayoutParams center=new LinearLayout.LayoutParams(0,dp(43),1);
        if(myToolbarOpen){LinearLayout tools=rowContainer();toolIcon(tools,"calculator","Calculator",()->openPanel(Panel.CALCULATOR));toolIcon(tools,"chat","Quick phrases",()->openPanel(Panel.PHRASES));if(mode==Mode.MY)addMic(tools);else toolIcon(tools,"palette","Theme gallery",()->openPage("themes",false));toolIcon(tools,"clipboard","Clipboard",()->openPanel(Panel.CLIPBOARD));toolIcon(tools,"translate","Live Translate",()->startLiveTranslation());toolIcon(tools,"grid","Keyboard menu",()->openPanel(Panel.MENU));strip.addView(tools,center);}
        else{strip.addView(candidateRow,center);}
        if(mode==Mode.EN){micKey=new IconKey(this,false,themeAccent);style(micKey,"",true,16);micKey.setContentDescription("Voice typing");micKey.setEnabled(!secureTools());micKey.setOnClickListener(v->startOrFinishVoice());strip.addView(micKey,new LinearLayout.LayoutParams(dp(43),dp(40)));}
        else{Button emoji=make("☺",true,22);emoji.setContentDescription("Emoji");emoji.setOnClickListener(v->changeMode(Mode.EMOJI));strip.addView(emoji,new LinearLayout.LayoutParams(dp(39),dp(40)));}
        keyboard.addView(strip,new LinearLayout.LayoutParams(-1,dp(43)));
    }
    private void toolIcon(LinearLayout row,String icon,String desc,Runnable action){UiIcon v=new UiIcon(this,icon,themeInk);v.setContentDescription(desc);v.setBackground(shape(themeKey,palette.radius));v.setOnClickListener(w->action.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(38),1);lp.setMargins(dp(1),dp(1),dp(1),dp(1));row.addView(v,lp);}
    private void toolbar(LinearLayout row,String text,String desc,Runnable action){Button b=make(text,true,15);b.setContentDescription(desc);b.setOnClickListener(v->action.run());if("Language".equals(desc))b.setOnLongClickListener(v->{((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();return true;});add(row,b,1,toolHeight());}
    private String label(String k){switch(k){case "<LANG>":return "";case "<NUM>":return mode==Mode.MY?"၁၂၃":mode==Mode.EN?"123":"ABC";case "<MORE>":return "မြန်မာ";case "<SYM>":return mode==Mode.SYM?"123":"#+=";case "<SHIFT>":return shift?"⬆":"⇧";case "<DEL>":return "⌫";case "<ENTER>":return "↵";case "<SPACE>":return mode==Mode.MY?"space":"";case "္":return "ဆင့် ္";default:return k.length()==1&&"ျြွှေါာိီဲုူံ့်း".contains(k)?"◌"+k:k;}}
    private void feedback(View v){if(prefs().getBoolean("keyHaptic",false))v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);if(prefs().getBoolean("keySound",false)){android.media.AudioManager m=(android.media.AudioManager)getSystemService(AUDIO_SERVICE);if(m!=null)m.playSoundEffect(android.media.AudioManager.FX_KEY_CLICK,0.5f);}}
    private void row(String spec){
        LinearLayout r=rowContainer();
        if(mode==Mode.EN&&(spec.startsWith("a|s|")||spec.startsWith("A|S|")))r.setPadding(dp(13),0,dp(13),0);
        for(String k:spec.split("\\|",-1)){
            boolean action=k.startsWith("<")&&k.endsWith(">");
            int size=action?(k.equals("<SHIFT>")||k.equals("<ENTER>")||k.equals("<DEL>")?24:17):mode==Mode.EMOJI?24:22;
            Button b;if(k.equals("<LANG>"))b=style(new IconKey(this,true,themeInk),"",true,17);else if(k.equals("<SPACE>")&&(customLogo!=null||!palette.fanCode().isEmpty()))b=style(new SpaceKey(this,palette,customLogo),"",false,12);
            else if(mode==Mode.MY&&!action&&k.matches("(?s).*[\\u1000-\\u109f].*"))b=style(new GlyphKey(this,label(k),myFont,themeInk,fontSize(),!shift&&prefs().getBoolean("keyHints",false)?MyanmarLayout.hint(k):""),"",false,fontSize());
            else b=make(label(k),action,size);
            if(k.equals("<ENTER>")){b.setBackground(shape(palette.enter,palette.radius));b.setTextColor(palette.enterInk);}
            b.setContentDescription(k.equals("<SPACE>")?"Space":k.equals("<DEL>")?"Delete":k.equals("<LANG>")?"Switch Myanmar and English":k.equals("<NUM>")?"Numbers or letters":k.equals("<SYM>")?"Symbols and numbers":k.equals("<ENTER>")?"Enter":k.equals("<SHIFT>")?"Shift":k);
            b.setOnClickListener(v->{feedback(v);key(k,false);});
            if(mode==Mode.MY&&TypingEngine.isConsonant(k))b.setOnLongClickListener(v->{feedback(v);key(k,true);return true;});
            if(k.equals("<DEL>"))attachRepeat(b);
            if(k.equals("<LANG>"))b.setOnLongClickListener(v->{closeLiveTranslation(true);finishRoman();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();return true;});
            float weight=k.equals("<SPACE>")?4.5f:k.equals("<ENTER>")?1.45f:k.equals("<NUM>")?1.3f:k.equals("္")?1.4f:1;
            add(r,b,weight,letterHeight());if(keyboard instanceof GlideLayout&&!action&&((mode==Mode.EN&&k.matches("[A-Za-z]"))||(mode==Mode.MY&&!k.equals("၊")&&!k.equals("။"))))((GlideLayout)keyboard).register(b,k);
        }
        keyboard.addView(r);
    }
    private void toggleLanguage(){changeMode(lastLanguage==Mode.MY?Mode.EN:Mode.MY);}
    private void changeMode(Mode m){stopVoice();clearUndo();panel=Panel.NONE;clearGlide();finishRoman();pendingE=false;shift=false;mode=m;if(m==Mode.MY||m==Mode.EN)lastLanguage=m;refresh();}
    private String before(){if(privateField)return "";InputConnection c=connection();if(c==null)return "";try{CharSequence t=c.getTextBeforeCursor(48,0);return t==null?"":t.toString();}catch(RuntimeException e){return "";}}
    private RomanInput.Editor romanEditor(){
        final InputConnection c=connection();if(c==null)return null;
        return new RomanInput.Editor(){
            public boolean compose(String t){return c.setComposingText(t,1);}
            public boolean commit(String t){return c.commitText(t,1);}
            public void finish(){c.finishComposingText();}
            public String before(){return KeyboardService.this.before();}
            public boolean delete(int len){return c.deleteSurroundingText(len,0);}
        };
    }
    private void finishRoman(){finishMyanmarSwipe();clearGlide();try{roman.finish(romanEditor());}catch(RuntimeException e){roman.clear();}}
    private void clearGlide(){glideToken="";glideChoices=new String[0];}
    private void clearMyanmarSwipe(){mySwipeComposing=false;mySwipeChoices=new String[0];}
    private void finishMyanmarSwipe(){if(mySwipeComposing){InputConnection c=connection();clearMyanmarSwipe();if(c!=null)try{c.finishComposingText();}catch(RuntimeException ignored){}}}
    private void onSwipe(java.util.List<String> path){if(liveTranslation!=null)return;stopVoice();clearUndo();
        if(mode==Mode.MY)myanmarSwipe(path);else if(mode==Mode.EN)glideWord(android.text.TextUtils.join("",path));
    }
    private void myanmarSwipe(java.util.List<String> path){
        if(mode!=Mode.MY||privateField||!romanAllowed)return;String[] choices=MyanmarGlideMatcher.rank(path);if(choices.length==0)return;
        InputConnection c=connection();if(c==null)return;finishRoman();pendingE=false;
        try{mySwipeComposing=c.setComposingText(choices[0],1);if(mySwipeComposing)mySwipeChoices=choices;else c.commitText(choices[0],1);myToolbarOpen=false;refresh();}
        catch(RuntimeException e){clearMyanmarSwipe();say("Swipe input unavailable in this field.");}
    }
    private void chooseMyanmarSwipe(String word){
        InputConnection c=connection();if(c==null||!mySwipeComposing)return;clearMyanmarSwipe();try{c.commitText(word,1);c.finishComposingText();}catch(RuntimeException ignored){}updateCandidates();
    }
    private void glideWord(String path){
        if(mode!=Mode.EN||privateField||!romanAllowed)return;String[] choices=GlideMatcher.rank(path);if(choices.length==0)return;
        InputConnection c=connection();RomanInput.Editor e=romanEditor();if(c==null||e==null)return;
        boolean hasPrevious=!roman.token().isEmpty();finishRoman();if(hasPrevious)c.commitText(" ",1);
        String first=choices[0];if(shift){first=first.substring(0,1).toUpperCase(java.util.Locale.ROOT)+first.substring(1);shift=false;choices[0]=first;}
        roman.letter(e,first,true);glideToken=roman.token();glideChoices=choices;myToolbarOpen=false;refresh();
    }
    private void romanLetter(String letter){clearGlide();RomanInput.Editor e=romanEditor();if(e!=null)roman.letter(e,letter,romanAllowed);}
    private boolean replaceRoman(String word,boolean space){RomanInput.Editor e=romanEditor();InputConnection ic=connection();if(e==null||ic==null||!romanAllowed)return false;ic.beginBatchEdit();try{return roman.replace(e,word,space);}finally{ic.endBatchEdit();}}
    private void key(String k,boolean held){if(liveTranslation!=null){liveKey(k,held);return;}stopVoice();InputConnection c=connection();if(c==null)return;if(!k.equals("<DEL>"))clearUndo();try{
        switch(k){
            case "<LANG>":toggleLanguage();return;
            case "<NUM>":changeMode(mode==Mode.MY||mode==Mode.EN?Mode.NUM:lastLanguage);return;
            case "<SYM>":changeMode(mode==Mode.SYM?Mode.NUM:Mode.SYM);return;
            case "<MORE>":changeMode(Mode.EXTRA);return;
            case "<SHIFT>":finishMyanmarSwipe();shift=!shift;refresh();return;
            case "<DEL>":delete();break;
            case "<SPACE>":
                if(mode==Mode.MY&&romanAllowed&&!pendingE&&!mySwipeComposing&&myanmarSpelling!=null&&prefs().getBoolean("myanmarAutoCorrect",true)){
                    String beforeMy=before(),rawMy=MyanmarSpelling.tail(beforeMy),corrected=myanmarSpelling.autoCorrect(beforeMy);
                    if(corrected!=null&&replaceMySuffix(rawMy,corrected+" ")){undoOriginal=rawMy;undoReplacement=corrected;break;}
                }
                String raw=roman.token();String auto=prefs().getBoolean("autoExpand",true)?TypingEngine.autoSpace(raw):null;
                if(mode==Mode.EN&&romanAllowed&&auto==null&&englishSpelling!=null&&prefs().getBoolean("englishAutoCorrect",true))auto=englishSpelling.autoCorrect(raw);
                if(auto!=null&&replaceRoman(auto,true)){if(!raw.equals(auto)){undoOriginal=raw;undoReplacement=auto;}break;}finishRoman();pendingE=false;c.commitText(" ",1);break;
            case "<ENTER>":finishRoman();pendingE=false;EditorInfo info=getCurrentInputEditorInfo();int action=info==null?EditorInfo.IME_ACTION_NONE:info.imeOptions&EditorInfo.IME_MASK_ACTION;if(action!=EditorInfo.IME_ACTION_NONE&&action!=EditorInfo.IME_ACTION_UNSPECIFIED&&info!=null&&(info.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)==0)c.performEditorAction(action);else c.commitText("\n",1);break;
            default:
                if(mode==Mode.EN&&k.matches("[A-Za-z]")){romanLetter(k);if(shift||myToolbarOpen){shift=false;myToolbarOpen=false;refresh();return;}}
                else if(mode==Mode.MY){finishRoman();TypingEngine.Edit e=TypingEngine.myanmar(before(),k,pendingE,held);pendingE=e.pending;if(e.remove>0){CharSequence selection=c.getSelectedText(0);if(selection!=null&&selection.length()>0){c.commitText(k,1);}else{c.beginBatchEdit();try{if(c.deleteSurroundingText(e.remove,0))c.commitText(e.insert,1);else c.commitText(k,1);}finally{c.endBatchEdit();}}}else if(!e.insert.isEmpty())c.commitText(e.insert,1);if(myToolbarOpen){myToolbarOpen=false;refresh();return;}}
                else{finishRoman();pendingE=false;c.commitText(k,1);}break;
        }
        }catch(RuntimeException e){say("Input unavailable in this field. Try again.");roman.clear();pendingE=false;}updateCandidates();}
    private void delete(){
        clearGlide();finishMyanmarSwipe();InputConnection c=connection();if(c==null)return;
        if(undoCorrection(c))return;
        if(pendingE){pendingE=false;return;}
        RomanInput.Editor editor=romanEditor();
        if(editor!=null&&roman.deleteComposing(editor))return;
        roman.afterDirectDelete();
        CharSequence selected=c.getSelectedText(0);if(selected!=null&&selected.length()>0){c.commitText("",1);roman.clear();return;}if(!c.deleteSurroundingTextInCodePoints(1,0))c.deleteSurroundingText(1,0);
    }
    private final Runnable deleteTick=new Runnable(){public void run(){if(repeatDelete==null||!visible)return;repeating=true;key("<DEL>",false);handler.postDelayed(this,80);}};
    private void stopRepeat(){handler.removeCallbacks(deleteTick);repeatDelete=null;repeating=false;}
    private void attachRepeat(Button b){b.setOnTouchListener((v,e)->{if(e.getActionMasked()==MotionEvent.ACTION_DOWN){stopRepeat();repeatDelete=b;handler.postDelayed(deleteTick,430);}else if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){boolean didRepeat=repeating;stopRepeat();if(didRepeat){v.setPressed(false);return true;}}return false;});}
    private void hint(String s){TextView t=new TextView(this);t.setText(s);t.setTextColor(themeAccent);t.setTextSize(15);if(myFont!=null)t.setTypeface(myFont);t.setGravity(Gravity.CENTER);candidateRow.addView(t,new LinearLayout.LayoutParams(-1,-1));}
    private void candidate(String label,Runnable click){Button b=make(label,true,mode==Mode.MY?16:17);b.setMaxLines(1);b.setEllipsize(android.text.TextUtils.TruncateAt.END);b.setTextColor(themeInk);b.setOnClickListener(v->{stopVoice();clearUndo();click.run();});add(candidateRow,b,1,candidateHeight()-3);}
    private void updateCandidates(){
        if(liveTranslation!=null||candidateRow==null||mode==Mode.EMOJI||panel!=Panel.NONE)return;candidateRow.removeAllViews();
        if(privateField||!prefs().getBoolean("suggestions",true)){hint("");return;}
        if((mode==Mode.MY||mode==Mode.EN)&&myToolbarOpen)return;
        if(mode==Mode.MY){
            if(mySwipeComposing){for(String w:mySwipeChoices)candidate(w,()->chooseMyanmarSwipe(w));return;}
            if(pendingE){hint("ေ → ဗျည်းရွေးပါ");return;}
            String context=before();
            if(myanmarSpelling!=null&&romanAllowed){
                String[] em=prefs().getBoolean("myanmarEmoji",true)?MyanmarSpelling.emoji(context):new String[0];
                int wordLimit=em.length>0?2:3;
                java.util.List<MyanmarSpelling.Choice> choices=myanmarSpelling.complete(context,wordLimit);
                for(MyanmarSpelling.Choice c:choices)candidate(c.label,()->{if(c.correction)replaceMySuffix(c.expected,c.insert+" ");else{
                    InputConnection ic=connection();if(ic!=null&&before().endsWith(c.expected)){CharSequence selected=ic.getSelectedText(0);if(selected==null||selected.length()==0)ic.commitText(c.insert+" ",1);}}
                    updateCandidates();});
                if(em.length>0)candidate(em[0],()->{InputConnection ic=connection();if(ic!=null){ic.commitText(" "+em[0]+" ",1);updateCandidates();}});
                if(candidateRow.getChildCount()>0)return;
            }
            if(romanAllowed)for(MyanmarLexicon.Choice c:MyanmarLexicon.complete(context)){candidate(c.label,()->{InputConnection ic=connection();if(ic!=null){ic.commitText(c.append+" ",1);updateCandidates();}});}return;
        }
        if(mode==Mode.EN&&romanAllowed){
            if(!glideToken.isEmpty()&&glideToken.equals(roman.token())){for(String w:glideChoices)candidate(w,()->{replaceRoman(w,true);clearGlide();updateCandidates();});return;}
            String raw=roman.token();
            if(!raw.isEmpty()){
                candidate(raw,()->{replaceRoman(raw,true);updateCandidates();});
                java.util.List<String> english=englishSpelling==null?java.util.Collections.emptyList():englishSpelling.suggestions(raw,4);
                String[] emoji=prefs().getBoolean("englishEmoji",true)?EnglishSpelling.emoji(raw,english):new String[0];
                java.util.LinkedHashSet<String> choices=new java.util.LinkedHashSet<>();
                String lower=raw.toLowerCase(java.util.Locale.ROOT);
                boolean exactAlias=Dictionary.aliases().contains(lower);
                String[] aliases=exactAlias?Dictionary.candidates(raw):new String[0];
                // Preserve the user's explicit Myanmar/Pali aliases while prioritizing English completions.
                if(exactAlias&&!EnglishWordKnown(raw))for(String a:aliases)if(!a.equalsIgnoreCase(raw))choices.add(a);
                for(String w:english)if(!w.equals(raw))choices.add(w);
                java.util.ArrayList<String> shown=new java.util.ArrayList<>(choices);
                if(exactAlias&&emoji.length==0&&EnglishWordKnown(raw)){
                    for(String a:aliases)if(!a.equalsIgnoreCase(raw)){if(shown.size()>1)shown.set(1,a);else if(!shown.contains(a))shown.add(a);break;}
                }
                int limit=emoji.length>0?1:2;
                for(int i=0;i<Math.min(limit,shown.size());i++){String w=shown.get(i);candidate(w,()->{replaceRoman(w,true);updateCandidates();});}
                for(String em:emoji)candidate(em,()->{InputConnection ic=connection();if(ic!=null){String word=english.isEmpty()?raw:english.get(0);if(EnglishWordKnown(raw))word=raw;replaceRoman(word,true);ic.commitText(em+" ",1);updateCandidates();}});
                return;
            }
            String prev=before();java.util.regex.Matcher m=java.util.regex.Pattern.compile("([A-Za-z]+)\\s+$").matcher(prev);
            if(m.find()){for(String w:EnglishSpelling.next(m.group(1)))candidate(w,()->{InputConnection ic=connection();if(ic!=null){ic.commitText(w+" ",1);updateCandidates();}});if(candidateRow.getChildCount()>0)return;}
            if(prev.isEmpty()&&!myToolbarOpen){myToolbarOpen=true;refresh();return;}
        }
        hint("");
    }
    private boolean replaceMySuffix(String expected,String output){
        if(expected==null||expected.isEmpty()||privateField||!romanAllowed)return false;
        InputConnection c=connection();if(c==null)return false;
        try{CharSequence selected=c.getSelectedText(0);if(selected!=null&&selected.length()>0)return false;if(!before().endsWith(expected))return false;
            c.beginBatchEdit();try{if(!c.deleteSurroundingText(expected.length(),0))return false;if(!c.commitText(output,1)){c.commitText(expected,1);return false;}return true;}finally{c.endBatchEdit();}
        }catch(RuntimeException ex){return false;}
    }
    private boolean EnglishWordKnown(String raw){return englishSpelling!=null&&englishSpelling.isKnown(raw);}
    private void clearUndo(){undoOriginal="";undoReplacement="";}
    private boolean undoCorrection(InputConnection c){
        if(undoOriginal.isEmpty()||privateField||!romanAllowed)return false;
        String original=undoOriginal, replacement=undoReplacement+" ";clearUndo();
        try{CharSequence selected=c.getSelectedText(0);if(selected!=null&&selected.length()>0)return false;if(!before().endsWith(replacement))return false;
            c.beginBatchEdit();try{if(!c.deleteSurroundingText(replacement.length(),0))return false;if(!c.commitText(original,1)){c.commitText(replacement,1);return false;}return true;}finally{c.endBatchEdit();}
        }catch(RuntimeException ex){return false;}
    }
    private void emojiPanel(){
        try{if(emojis==null)emojis=new EmojiCatalog(new java.io.InputStreamReader(getAssets().open("emoji-catalog.tsv"),java.nio.charset.StandardCharsets.UTF_8));}
        catch(java.io.IOException e){row("😀|😂|😍|🥰|😊|🙂|😎|😭|😅|🤔");row("👍|🙏|❤️|💚|💯|🎉|🔥|✨|⭐|👏");row("🙌|💪|🤝|🌸|🌈|☀️|🌙|🎂|🎁|<DEL>");return;}
        android.widget.HorizontalScrollView strip=new android.widget.HorizontalScrollView(this);strip.setHorizontalScrollBarEnabled(false);
        LinearLayout tabs=rowContainer();strip.addView(tabs,new android.widget.HorizontalScrollView.LayoutParams(-2,-1));candidateRow.addView(strip,new LinearLayout.LayoutParams(-1,-1));
        String[] icons={"😀","👋","🏻","🐶","🍎","🚗","⚽","💡","♥","🏳"};
        for(int i=-1;i<emojis.names.size();i++){final int index=i;String name=i<0?"တိုင်းရင်းသားအလံ · Ethnic flags":emojis.names.get(i);Button b=make(i<0?"အလံ":i<icons.length?icons[i]:name,true,i<0?13:19);b.setContentDescription(name);if(i==emojiGroup)b.setBackground(shape(palette.enter,palette.radius));b.setOnClickListener(v->{emojiGroup=index;emojiPage=0;refresh();});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(46),dp(38));lp.setMargins(dp(2),0,dp(2),0);tabs.addView(b,lp);}
        strip.post(()->strip.smoothScrollTo(dp(Math.max(0,emojiGroup-1)*50),0));
        if(emojiGroup==-1){flagPanel();return;}
        LinearLayout pager=rowContainer();Button prev=make("‹",true,18),next=make("›",true,18);
        prev.setContentDescription("Previous emoji page");next.setContentDescription("Next emoji page");prev.setEnabled(emojiPage>0);next.setEnabled(emojiPage+1<emojis.pages(emojiGroup));
        prev.setOnClickListener(v->{if(emojiPage>0){emojiPage--;refresh();}});next.setOnClickListener(v->{if(emojiPage+1<emojis.pages(emojiGroup)){emojiPage++;refresh();}});
        TextView count=new TextView(this);count.setGravity(Gravity.CENTER);count.setTextColor(themeInk);count.setTextSize(12);count.setText(emojis.names.get(emojiGroup)+" · "+(emojiPage+1)+"/"+emojis.pages(emojiGroup));
        pager.addView(prev,new LinearLayout.LayoutParams(dp(52),dp(32)));pager.addView(count,new LinearLayout.LayoutParams(0,dp(32),1));pager.addView(next,new LinearLayout.LayoutParams(dp(52),dp(32)));keyboard.addView(pager);
        java.util.List<String> list=emojis.page(emojiGroup,emojiPage);
        for(int i=0;i<30;i+=10){if(i<list.size())row(android.text.TextUtils.join("|",list.subList(i,Math.min(i+10,list.size()))));else keyboard.addView(new View(this),new LinearLayout.LayoutParams(-1,dp(letterHeight()+3)));}
    }
    private boolean localFlagEditor(){
        EditorInfo info=getCurrentInputEditorInfo();
        return !secureTools()&&info!=null&&EthnicFlags.localEditor(getPackageName(),info.packageName,info.privateImeOptions);
    }
    private void flagPanel(){
        LinearLayout controls=rowContainer();String[] labels={"Emoji · App only","Sticker · Insert","Sticker · Share"};
        for(int i=0;i<labels.length;i++){final int selection=i;Button b=make(labels[i],true,12);if(i==flagMode)b.setBackground(shape(palette.enter,palette.radius));b.setOnClickListener(v->{flagMode=selection;refresh();});add(controls,b,1,36);}
        keyboard.addView(controls);
        TextView help=new TextView(this);help.setTextSize(11);help.setTextColor(themeInk);help.setGravity(Gravity.CENTER);help.setText(flagMode==0?"Thakhin test only · not Unicode emoji":flagMode==1?"Compatible image editors only · no auto-send":"Choose an app to share the flag image");keyboard.addView(help,new LinearLayout.LayoutParams(-1,dp(23)));
        for(int r=0;r<2;r++){
            LinearLayout row=rowContainer();
            for(int j=0;j<4;j++){
                final int n=r*4+j;LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);card.setPadding(dp(3),dp(2),dp(3),dp(2));card.setBackground(shape(themeKey,palette.radius));
                ImageView image=new ImageView(this);image.setImageBitmap(FlagImages.bitmap(this,n));image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                card.addView(image,new LinearLayout.LayoutParams(-1,0,1));TextView label=new TextView(this);label.setText(EthnicFlags.MY[n]);if(myFont!=null)label.setTypeface(myFont);label.setTextColor(themeInk);label.setGravity(Gravity.CENTER);label.setTextSize(12);card.addView(label,new LinearLayout.LayoutParams(-1,dp(23)));
                card.setContentDescription(EthnicFlags.NAMES[n]+" "+EthnicFlags.MY[n]+" "+labels[flagMode]);card.setClickable(true);card.setOnClickListener(v->chooseFlag(n));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(Math.max(58,letterHeight()+10)),1);lp.setMargins(dp(2),dp(2),dp(2),dp(2));row.addView(card,lp);
            }keyboard.addView(row);
        }
    }
    private void chooseFlag(int n){
        if(secureTools()||liveTranslation!=null){say("Flag unavailable in this field.");return;}
        InputConnection c=connection();if(flagMode==0){
            if(!localFlagEditor()){say("Custom emoji works only in Thakhin typing test. Choose Sticker instead.");return;}
            if(c!=null&&c.commitText(EthnicFlags.character(n),1)){updateCandidates();return;}say("Could not insert flag.");return;
        }
        android.net.Uri uri=FlagStickerProvider.uri(this,n);String mime=EthnicFlags.mime(n);
        if(flagMode==1){
            EditorInfo info=getCurrentInputEditorInfo();boolean supports=false;
            if(info!=null&&info.contentMimeTypes!=null)for(String advertised:info.contentMimeTypes)if(advertised!=null&&android.content.ClipDescription.compareMimeTypes(mime,advertised))supports=true;
            if(supports&&c!=null)try{
                InputContentInfo content=new InputContentInfo(uri,new android.content.ClipDescription(EthnicFlags.NAMES[n]+" flag",new String[]{mime}),null);
                if(c.commitContent(content,InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,null))return;
            }catch(RuntimeException ignored){}
            say("This app did not accept image insertion. Choose Sticker · Share.");return;
        }
        try{
            Intent send=new Intent(Intent.ACTION_SEND);send.setType(mime);send.putExtra(Intent.EXTRA_STREAM,uri);send.setClipData(android.content.ClipData.newUri(getContentResolver(),EthnicFlags.NAMES[n]+" flag",uri));send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser=Intent.createChooser(send,"Share flag image");chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(chooser);
        }catch(RuntimeException ignored){say("No compatible image sharing app available.");}
    }
    private boolean secureTools(){EditorInfo e=getCurrentInputEditorInfo();return privateField||(e!=null&&(e.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0);}
    private void openPanel(Panel p){closeLiveTranslation(false);clearUndo();
        if(secureTools()&&(p==Panel.CLIPBOARD||p==Panel.PHRASES||p==Panel.CONVERTER||p==Panel.TRANSLATION)){say("Private field: text tools are disabled.");return;}
        finishRoman();pendingE=false;stopVoice();panel=p;converted="";
        if(p==Panel.CLIPBOARD)toolText=clipboardText();
        else if(p==Panel.CONVERTER||p==Panel.TRANSLATION||p==Panel.PHRASES)toolText=selectedText();
        else if(p!=Panel.CALCULATOR&&p!=Panel.CALC_SETTINGS)toolText="";
        refresh();
    }
    private void closePanel(){panel=Panel.NONE;toolText="";converted="";refresh();}
    private String selectedText(){if(secureTools())return "";try{InputConnection c=connection();CharSequence s=c==null?null:c.getSelectedText(0);return limitText(s);}catch(RuntimeException e){return "";}}
    private String limitText(CharSequence s){if(s==null)return "";int n=Math.min(4096,s.length());if(n>0&&Character.isHighSurrogate(s.charAt(n-1)))n--;return s.subSequence(0,n).toString();}
    private String clipboardText(){
        if(secureTools())return "";try{
            android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            android.content.ClipDescription desc=cm==null?null:cm.getPrimaryClipDescription();
            if(desc==null||!(desc.hasMimeType("text/plain")||desc.hasMimeType("text/html")))return "";
            if(android.os.Build.VERSION.SDK_INT>=24&&desc.getExtras()!=null&&desc.getExtras().getBoolean("android.content.extra.IS_SENSITIVE",false))return "";
            android.content.ClipData clip=cm.getPrimaryClip();return clip==null||clip.getItemCount()==0?"":limitText(clip.getItemAt(0).getText());
        }catch(RuntimeException e){return "";}
    }
    private java.util.List<String> saved(String key){java.util.ArrayList<String> out=new java.util.ArrayList<>();try{org.json.JSONArray a=new org.json.JSONArray(prefs().getString(key,"[]"));for(int i=0;i<a.length()&&i<30;i++)out.add(a.getString(i));}catch(org.json.JSONException ignored){}return out;}
    private void saveList(String key,java.util.List<String> values){org.json.JSONArray a=new org.json.JSONArray();for(int i=0;i<values.size()&&i<30;i++)a.put(values.get(i));prefs().edit().putString(key,a.toString()).apply();}
    private void saveItem(String key,String value){if(secureTools()||value.trim().isEmpty())return;java.util.List<String> list=saved(key);list.remove(value);list.add(0,value);saveList(key,list);refresh();}
    private void removeItem(String key,String value){java.util.List<String> list=saved(key);list.remove(value);saveList(key,list);refresh();}
    private void insertTool(String value){if(secureTools()&&panel!=Panel.CALCULATOR)return;if(value==null||value.isEmpty())return;InputConnection c=connection();if(c!=null){try{finishRoman();pendingE=false;c.commitText(value,1);}catch(RuntimeException e){say("Unable to insert text.");}}closePanel();}
    private TextView toolLabel(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(themeInk);t.setTextSize(size);t.setGravity(Gravity.CENTER);t.setPadding(dp(5),dp(2),dp(5),dp(2));if(myFont!=null&&s.matches("(?s).*[\\u1000-\\u109f].*"))t.setTypeface(myFont);return t;}
    private void panelButton(LinearLayout parent,String label,Runnable click){Button b=make(label,false,14);b.setOnClickListener(v->click.run());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(43));p.setMargins(dp(3),dp(2),dp(3),dp(2));parent.addView(b,p);}
    private void panelText(LinearLayout parent,String text,int size){TextView t=toolLabel(text,size);t.setMaxLines(4);t.setEllipsize(android.text.TextUtils.TruncateAt.END);parent.addView(t,new LinearLayout.LayoutParams(-1,-2));}
    private void item(LinearLayout parent,String value,String savedKey){LinearLayout r=rowContainer();Button b=make(value,false,15);b.setMaxLines(3);b.setEllipsize(android.text.TextUtils.TruncateAt.END);b.setOnClickListener(v->insertTool(value));add(r,b,1,65);if(savedKey!=null){Button del=make("×",true,20);del.setContentDescription("Remove saved item");del.setOnClickListener(v->removeItem(savedKey,value));r.addView(del,new LinearLayout.LayoutParams(dp(40),dp(65)));}parent.addView(r);}
    private View createToolPanel(){
        candidateRow=null;micKey=null;
        boolean dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        themeKey=dark?0xff202948:0xffffffff;themeAction=dark?0xff303969:0xffe7ebff;themeInk=dark?0xfff3f5ff:0xff14213d;themeAccent=dark?0xffbdc7ff:0xff080799;
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(4),dp(3),dp(4),dp(4));root.setBackground(shape(dark?0xff12182e:0xfff6f8ff,12));
        LinearLayout header=rowContainer();String title="";
        switch(panel){case MENU:title="မီနူး";break;case CLIPBOARD:title="ကလစ်ဘုတ်";break;case PHRASES:title="အမြန် စာစုများ";break;case CALCULATOR:title="ဂဏန်းတွက်စက်";break;case CALC_SETTINGS:title="ဂဏန်းတွက်စက် ဆက်တင်";break;case CONVERTER:title="ဇော်ဂျီ ⇄ ယူနီကုဒ်";break;case TRANSLATION:title="ဘာသာပြန်";break;case HAND:title="လက်တစ်ဖက်သုံး";break;case HEIGHT:title="ကီးဘုတ် အမြင့်";break;default:break;}
        ImageView logo=new ImageView(this);logo.setImageResource(getApplicationInfo().icon);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);header.addView(logo,new LinearLayout.LayoutParams(dp(32),dp(32)));TextView heading=toolLabel(title,18);heading.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);header.addView(heading,new LinearLayout.LayoutParams(0,dp(40),1));
        if(panel==Panel.CALCULATOR){Button cfg=make("⚙",true,20);cfg.setContentDescription("Calculator settings");cfg.setOnClickListener(v->{panel=Panel.CALC_SETTINGS;refresh();});header.addView(cfg,new LinearLayout.LayoutParams(dp(40),dp(40)));}
        Button back=make(panel==Panel.MENU?"×":"‹",true,23);back.setContentDescription(panel==Panel.MENU?"Close menu":"Back to menu");back.setOnClickListener(v->{if(panel==Panel.MENU)closePanel();else if(panel==Panel.CALC_SETTINGS){panel=Panel.CALCULATOR;refresh();}else openPanel(Panel.MENU);});header.addView(back,new LinearLayout.LayoutParams(dp(42),dp(40)));root.addView(header);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(true);LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
        int h=landscape()?174:Math.max(200,4*(ThemePalette.myKeyHeight(prefs().getInt("keyHeight",56),false)+3)); root.addView(scroll,new LinearLayout.LayoutParams(-1,dp(h)));
        switch(panel){
          case MENU:menuGrid(body);break;
          case CLIPBOARD:
            panelText(body,"ကူးထားသောစာကို နှိပ်၍ ထည့်ပါ။ သိမ်းရန်ကို နှိပ်မှသာ သီးသန့်သိမ်းထားမည်။",13);
            LinearLayout cr=rowContainer();Button reload=make("ပြန်ဖတ်ရန်",true,13),pin=make("သိမ်းရန်",false,13);reload.setOnClickListener(v->{toolText=clipboardText();refresh();});pin.setEnabled(!toolText.isEmpty());pin.setOnClickListener(v->saveItem("clips",toolText));add(cr,reload,1,40);add(cr,pin,1,40);body.addView(cr);
            if(!toolText.isEmpty())item(body,toolText,null);else panelText(body,"ကူးထားသောစာ မရှိသေးပါ။",15);
            panelText(body,"သိမ်းထားသော စာစုများ",14);for(String c:saved("clips"))item(body,c,"clips");break;
          case PHRASES:
            panelButton(body,"ရွေးထားသောစာကို စာစုအဖြစ် သိမ်းရန်",()->{String st=selectedText();if(st.isEmpty())say("Select text in the message first.");else saveItem("phrases",st);});
            panelButton(body,"ကူးထားသောစာကို စာစုအဖြစ် သိမ်းရန်",()->{String st=clipboardText();if(st.isEmpty())say("Copy a phrase first.");else saveItem("phrases",st);});
            for(String phrase:saved("phrases"))item(body,phrase,"phrases");for(String[] pair:ToolPhrases.PAIRS)item(body,lastLanguage==Mode.MY?pair[0]:pair[1],null);break;
          case CALCULATOR:calculator(body);break;
          case CALC_SETTINGS:
            panelButton(body,prefs().getBoolean("calcMyanmar",false)?"✓ မြန်မာ ဂဏန်း":"မြန်မာ ဂဏန်း",()->{prefs().edit().putBoolean("calcMyanmar",true).apply();refresh();});
            panelButton(body,!prefs().getBoolean("calcMyanmar",false)?"✓ အင်္ဂလိပ် ဂဏန်း":"အင်္ဂလိပ် ဂဏန်း",()->{prefs().edit().putBoolean("calcMyanmar",false).apply();refresh();});
            panelButton(body,"ဂဏန်းတွက်စက်သို့ ပြန်သွားရန်",()->{panel=Panel.CALCULATOR;refresh();});break;
          case CONVERTER:case TRANSLATION:conversion(body);break;
          case HAND:
            panelText(body,"ဘယ်ဘက်၊ ညာဘက် လက်တစ်ဖက်သုံး အရွယ်အစား",15);
            for(int i=0;i<3;i++){final int side=i;panelButton(body,new String[]{"ပုံမှန် အကျယ်","ဘယ်ဘက်","ညာဘက်"}[i],()->{prefs().edit().putInt("oneHand",side).putBoolean("floating",false).apply();closePanel();});}break;
          case HEIGHT:heightPanel(body);break;
          default:break;
        }
        return root;
    }
    private void menuGrid(LinearLayout body){
        String[] icons={"emoji","voice","clipboard","chat","calculator","convert","onehand","translate","palette","float","resize","settings"};
        String[] names={"အီမိုဂျီ","အသံဖြင့်\nစာရိုက်","ကလစ်ဘုတ်","အမြန်စာစု","ဂဏန်းတွက်","ဇော်ဂျီ ⇄\nယူနီကုဒ်","လက်တစ်ဖက်သုံး","ဘာသာပြန်","အပြင်အဆင်","ကီးဘုတ်အလွတ်","အမြင့်","ဆက်တင်များ"};
        Runnable[] actions={()->{closePanel();changeMode(Mode.EMOJI);},()->{if(secureTools()){say("Voice unavailable in this field.");return;}myToolbarOpen=true;closePanel();startOrFinishVoice();},()->openPanel(Panel.CLIPBOARD),()->openPanel(Panel.PHRASES),()->openPanel(Panel.CALCULATOR),()->openPanel(Panel.CONVERTER),()->openPanel(Panel.HAND),()->startLiveTranslation(),()->{closePanel();openPage("themes",false);},()->{prefs().edit().putBoolean("floating",!prefs().getBoolean("floating",false)).putInt("oneHand",0).apply();floatingX=-1;floatingY=-1;closePanel();},()->openPanel(Panel.HEIGHT),()->{closePanel();openSettings(false);}};
        int columns=(prefs().getInt("oneHand",0)!=0||prefs().getBoolean("floating",false))?3:5;
        for(int i=0;i<icons.length;i+=columns){LinearLayout row=rowContainer();row.setGravity(Gravity.TOP);for(int j=0;j<columns;j++){int n=i+j;LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER_HORIZONTAL);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(88),1);cp.setMargins(dp(1),dp(2),dp(1),dp(2));row.addView(cell,cp);if(n>=icons.length)continue;UiIcon icon=new UiIcon(this,icons[n],themeAccent);icon.setBackground(shape(themeAction,12));cell.addView(icon,new LinearLayout.LayoutParams(dp(48),dp(48)));TextView label=toolLabel(names[n],12);label.setMaxLines(2);label.setGravity(Gravity.CENTER);cell.addView(label,new LinearLayout.LayoutParams(-1,dp(38)));cell.setClickable(true);cell.setContentDescription(names[n].replace('\n',' '));cell.setOnClickListener(v->actions[n].run());}body.addView(row);}
    }
    private String calcDisplay(String s){if(!prefs().getBoolean("calcMyanmar",false))return s;StringBuilder b=new StringBuilder();for(char c:s.toCharArray())b.append(c>='0'&&c<='9'?(char)('၀'+c-'0'):c);return b.toString();}
    private void calculator(LinearLayout body){
        TextView result=toolLabel(calcText.isEmpty()?"0":calcDisplay(calcText),24);result.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);result.setMaxLines(1);body.addView(result,new LinearLayout.LayoutParams(-1,dp(40)));
        for(String spec:new String[]{"7|8|9|÷|⌫","4|5|6|×|AC","1|2|3|−|%","000|0|.|+|="}){LinearLayout r=rowContainer();for(String k:spec.split("\\|")){Button b=make(calcDisplay(k),k.equals("=")||k.equals("AC")||k.equals("⌫"),18);add(r,b,1,37);b.setOnClickListener(v->{try{if(k.equals("AC")){calcText="";calcDone=false;}else if(k.equals("⌫")){if(!calcText.isEmpty())calcText=calcText.substring(0,calcText.length()-1);calcDone=false;}else if(k.equals("=")){calcText=ToolMath.calculate(calcText);calcDone=true;}else{if(calcDone&&"0123456789.".contains(k.substring(0,1)))calcText="";calcDone=false;if(calcText.length()<116)calcText+=k;}result.setText(calcText.isEmpty()?"0":calcDisplay(calcText));}catch(RuntimeException e){say("တွက်ချက်မှု မမှန်ပါ။");}});}body.addView(r);}
        panelButton(body,"ရလဒ်ကို စာထဲ ထည့်ရန်",()->{try{insertTool(calcDisplay(ToolMath.calculate(calcText)));}catch(RuntimeException e){say("Enter a valid calculation first.");}});
    }
    private void conversion(LinearLayout body){
        boolean translating=panel==Panel.TRANSLATION;panelText(body,translating?"Offline မြန်မာ ⇄ English အခြေခံစာစု ၄၀။ အခြားစာသားအတွက် Google Translate သို့မဟုတ် ဘာသာပြန် App သုံးပါ။":"ပြောင်းလိုသော စာသားကို ရွေးပါ သို့မဟုတ် ကူးထားပါ။ ပြောင်းပြီးမှ ထည့်ရန် နှိပ်ပါ။",13);
        panelText(body,toolText.isEmpty()?"စာသား မရွေးထားပါ။":toolText,15);
        LinearLayout load=rowContainer();Button sel=make("ရွေးထားသောစာ",false,12),clip=make("ကူးထားသောစာ",false,12);sel.setOnClickListener(v->{toolText=selectedText();converted="";refresh();});clip.setOnClickListener(v->{toolText=clipboardText();converted="";refresh();});add(load,sel,1,39);add(load,clip,1,39);body.addView(load);
        if(translating){panelButton(body,"Live Translate · စာရိုက်ရင်း ဘာသာပြန်",()->startLiveTranslation());panelButton(body,"Offline ဘာသာပြန်ရန်",()->{converted=ToolPhrases.translate(toolText);if(converted==null)converted="";if(converted.isEmpty())say("Offline စာစုစာရင်းမှာ မတွေ့ပါ။ ဘာသာပြန် App သုံးပါ။");refresh();});
            panelText(body,"အောက်ပါခလုတ်ကို နှိပ်မှသာ အပေါ်က စာသားကို ရွေးထားသော App ထံ ပေးမည်။ App က အင်တာနက် အသုံးပြုနိုင်ပါသည်။",13);
            panelButton(body,"Google Translate ဖြင့် ဖွင့်ရန်",()->openTranslation(true));
            panelButton(body,"အခြား ဘာသာပြန် App ရွေးရန်",()->openTranslation(false));
        }else{panelButton(body,"ဇော်ဂျီ → ယူနီကုဒ်",()->{converted=ZawgyiConverter.convert(toolText,true);refresh();});panelButton(body,"ယူနီကုဒ် → ဇော်ဂျီ",()->{converted=ZawgyiConverter.convert(toolText,false);refresh();});}
        if(!converted.isEmpty()){panelText(body,converted,17);panelButton(body,"ပြောင်းထားသောစာကို ထည့်ရန်",()->insertTool(converted));}
    }
    private boolean liveValid(){
        return liveTranslation!=null&&visible&&!secureTools()&&romanAllowed
                &&translateEditorGeneration==speechEditorGeneration&&editorSelectionStart==editorSelectionEnd&&connection()!=null;
    }
    private void startLiveTranslation(){
        if(secureTools()||!romanAllowed){say("Live Translate is unavailable in this private or non-text field.");return;}
        if(editorSelectionStart!=editorSelectionEnd){say("Tap a single insertion point before opening Live Translate.");return;}
        stopVoice();finishRoman();clearUndo();pendingE=false;closeLiveTranslation(false);
        panel=Panel.NONE;toolText="";converted="";mode=lastLanguage;shift=false;
        liveTranslation=new LiveTranslation();liveTranslation.setTarget(prefs().getInt("lastTranslateTarget",2));translateEditorGeneration=speechEditorGeneration;
        refresh();
    }
    private void cancelTranslationJob(){
        if(translateDebounce!=null){handler.removeCallbacks(translateDebounce);translateDebounce=null;}
        if(translateFuture!=null){translateFuture.cancel(true);translateFuture=null;}
    }
    private void closeLiveTranslation(boolean repaint){
        if(liveTranslation==null)return;
        cancelTranslationJob();liveTranslation.close();liveTranslation=null;translateConsentVisible=false;
        translateSource=null;translatePreview=null;translateAccept=null;
        if(repaint)refresh();
    }
    private void liveKey(String k,boolean held){
        if(!liveValid()){closeLiveTranslation(true);return;}
        switch(k){
            case "<LANG>":toggleLanguage();return;
            case "<NUM>":changeMode(mode==Mode.MY||mode==Mode.EN?Mode.NUM:lastLanguage);return;
            case "<SYM>":changeMode(mode==Mode.SYM?Mode.NUM:Mode.SYM);return;
            case "<MORE>":changeMode(Mode.EXTRA);return;
            case "<SHIFT>":shift=!shift;refresh();return;
            case "<DEL>":liveTranslation.delete();break;
            case "<ENTER>":if(!liveTranslation.add("\n",false,false))say("Source limit reached.");break;
            case "<SPACE>":if(!liveTranslation.add(" ",false,false))say("Source limit reached.");break;
            default:
                if(!liveTranslation.add(k,mode==Mode.MY||mode==Mode.EXTRA,held))say("Source limit reached.");
                if(shift){shift=false;refresh();}
                break;
        }
        refreshLiveTranslation();
    }
    private void acceptLiveTranslation(){
        if(!liveValid()){closeLiveTranslation(true);return;}
        String result=liveTranslation.take();if(result.isEmpty())return;
        InputConnection target=connection();
        closeLiveTranslation(false);
        // Only this explicit checkmark writes anything to the host. Never submit or send.
        if(target!=null){try{if(!target.commitText(result,1))say("Could not insert translation.");}catch(RuntimeException e){say("Could not insert translation.");}}
        refresh();
    }
    private void addLiveTranslationUi(){
        if(liveTranslation==null)return;
        LinearLayout top=rowContainer();
        Button close=make("×",true,24);close.setContentDescription("Discard translation and close");close.setOnClickListener(v->closeLiveTranslation(true));add(top,close,.6f,35);
        Button target=make(LiveTranslation.LANG_NAMES[liveTranslation.target()]+" ▾",true,15);target.setContentDescription("Choose target language");target.setOnClickListener(v->{
            PopupMenu menu=new PopupMenu(this,target);
            int current=liveTranslation.target();
            menu.getMenu().add(0,current,0,"✓ "+LiveTranslation.menuName(current));
            for(int pinned:new int[]{3,2,1})if(pinned!=current)menu.getMenu().add(0,pinned,0,LiveTranslation.menuName(pinned));
            for(int i=0;i<LiveTranslation.LANG_NAMES.length;i++)if(i!=current&&i!=3&&i!=2&&i!=1)menu.getMenu().add(0,i,0,LiveTranslation.menuName(i));
            menu.setOnMenuItemClickListener(item->{if(!liveValid())return false;liveTranslation.setTarget(item.getItemId());prefs().edit().putInt("lastTranslateTarget",liveTranslation.target()).apply();target.setText(LiveTranslation.LANG_NAMES[liveTranslation.target()]+" ▾");refreshLiveTranslation();return true;});menu.show();
        });add(top,target,3,35);
        Button options=make("⋯",true,22);options.setContentDescription("Translation options");options.setOnClickListener(v->translationOptions(options));add(top,options,.8f,35);
        translateAccept=make("✓",true,23);translateAccept.setContentDescription("Insert translated preview");translateAccept.setOnClickListener(v->acceptLiveTranslation());add(top,translateAccept,.7f,35);keyboard.addView(top);
        translateSource=toolLabel("",17);translateSource.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);translateSource.setMaxLines(2);translateSource.setEllipsize(android.text.TextUtils.TruncateAt.END);translateSource.setBackground(shape(themeKey,palette.radius));
        keyboard.addView(translateSource,new LinearLayout.LayoutParams(-1,dp(landscape()?28:37)));
        translatePreview=toolLabel("",15);translatePreview.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);translatePreview.setMaxLines(3);translatePreview.setEllipsize(android.text.TextUtils.TruncateAt.END);translatePreview.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        translatePreview.setBackground(shape(themeAction,palette.radius));keyboard.addView(translatePreview,new LinearLayout.LayoutParams(-1,dp(landscape()?40:53)));
        if(translateConsentVisible){
            TextView disclosure=toolLabel("Google Cloud ကို ကိုယ်တိုင်ခွင့်ပြုမှသာ မူရင်းစာသားကို Google (translation.googleapis.com) ထံ ယခုတစ်ကြိမ် ပို့ပါမည်။ ကိုယ်ပိုင် account မှ ငွေကောက်ခံနိုင်ပါသည်။ Offline စာစုများ အခမဲ့ပါ။",13);
            disclosure.setMaxLines(5);keyboard.addView(disclosure,new LinearLayout.LayoutParams(-1,-2));
            LinearLayout consent=rowContainer();Button yes=make("ခွင့်ပြု · Google",true,14),no=make("မလုပ်ပါ · Offline",true,14);
            yes.setOnClickListener(v->{if(liveValid()&&CloudTranslation.hasKey()){translateConsentVisible=false;liveTranslation.setCloud(true);refresh();refreshLiveTranslation();}});
            no.setOnClickListener(v->{translateConsentVisible=false;refresh();});add(consent,yes,1,35);add(consent,no,1,35);keyboard.addView(consent);
        }
        renderLivePreview();
    }
    private void translationOptions(View anchor){
        if(!liveValid())return;
        PopupMenu menu=new PopupMenu(this,anchor);
        menu.getMenu().add(0,1,0,"မူရင်းစာသား ရှင်းရန်");
        menu.getMenu().add(0,2,0,liveTranslation.isCloud()?"Google Cloud ပိတ်ရန်":"Google Cloud ဖွင့်ရန် (ရွေးချယ်နိုင်)");
        menu.getMenu().add(0,3,0,"Google Cloud Key ထည့်ရန်");
        menu.getMenu().add(0,4,0,"Google Translate ဖြင့် ဖွင့်ရန်");
        menu.getMenu().add(0,5,0,"မူရင်းစာကို ဘာသာပြန် App သို့ ပေးရန်");
        menu.getMenu().add(0,6,0,"ရွေးထားသော / ကူးထားသောစာ ဘာသာပြန်ရန်");
        menu.setOnMenuItemClickListener(item->{
            if(!liveValid())return false;
            switch(item.getItemId()){
                case 1:liveTranslation.clear();refreshLiveTranslation();return true;
                case 2:if(liveTranslation.isCloud()){liveTranslation.setCloud(false);refreshLiveTranslation();}
                    else if(!CloudTranslation.hasKey())say("No key configured. Offline common phrases are free; cloud requires your own key and billing setup.");
                    else confirmCloudTranslation(anchor);return true;
                case 3:openPage("translation-key",false);return true;
                case 4:openTranslationValue(liveTranslation.source(),true);return true;
                case 5:openTranslationValue(liveTranslation.source(),false);return true;
                case 6:openPanel(Panel.TRANSLATION);return true;
                default:return false;
            }
        });menu.show();
    }
    private void confirmCloudTranslation(View anchor){translateConsentVisible=true;refresh();}
    private void renderLivePreview(){
        if(liveTranslation==null||translateSource==null||translatePreview==null||translateAccept==null)return;
        String source=liveTranslation.sourceDisplay(),output=liveTranslation.preview();
        String sourceLabel=source.isEmpty()?"မူရင်းစာသား · ဒီမှာ ရိုက်ပါ":"မူရင်း: "+source;
        String originalStatus=liveTranslation.status();
        String status;
        if(originalStatus.isEmpty()||originalStatus.equals("Type a phrase"))status="အခမဲ့ offline · စာစု ရိုက်ပါ";
        else if(originalStatus.equals("Continue typing"))status="ဆက်ရိုက်ပါ";
        else if(originalStatus.equals("Offline phrase · preview"))status="Offline ဘာသာပြန်စာ";
        else if(originalStatus.equals("No exact offline phrase"))status="Offline စာစုတွင် မတွေ့ပါ";
        else if(originalStatus.equals("Google Cloud · preview"))status="Google Cloud ဘာသာပြန်စာ";
        else if(originalStatus.startsWith("Waiting")||originalStatus.equals("Google translation…"))status="Google ဘာသာပြန်နေသည်…";
        else status=originalStatus;
        translateSource.setText(sourceLabel);translatePreview.setText(output.isEmpty()?status:status+" • "+output);
        // Use system fallback fonts for multilingual text.
        translateSource.setTypeface(Typeface.DEFAULT);translatePreview.setTypeface(Typeface.DEFAULT);
        translateAccept.setEnabled(!output.isEmpty());translateAccept.setAlpha(output.isEmpty()?.5f:1f);
    }
    private void refreshLiveTranslation(){
        cancelTranslationJob();renderLivePreview();
        if(!liveValid())return;
        final LiveTranslation session=liveTranslation;final long revision=session.revision();
        if(!session.maySend(revision)){if(session.isCloud()&&!session.source().trim().isEmpty()&&session.preview().isEmpty()&&session.status().startsWith("Waiting")){session.cloudResult(revision,null,"Offline phrase unavailable · cloud session limit reached");renderLivePreview();}return;}
        final String source=session.source(),target=LiveTranslation.LANG_CODES[session.target()];
        translateDebounce=()->{
            if(!liveValid()||liveTranslation!=session||!session.current(revision))return;
            final String key=CloudTranslation.key();if(key.isEmpty()){session.cloudResult(revision,null,"Google key not configured");renderLivePreview();return;}
            session.cloudPending(revision);renderLivePreview();
            translateFuture=translateWorker.submit(()->{
                if(Thread.currentThread().isInterrupted()||!session.reserve(revision))return;
                CloudTranslation.Result result=CloudTranslation.translate(getApplicationContext(),source,target,key);
                handler.post(()->{
                    if(liveValid()&&liveTranslation==session&&session.current(revision)){session.cloudResult(revision,result.text,result.error);renderLivePreview();}
                });
            });
        };handler.postDelayed(translateDebounce,850);
    }
    private Intent processTranslation(String value){
        Intent i=new Intent(Intent.ACTION_PROCESS_TEXT);i.setType("text/plain");
        i.putExtra(Intent.EXTRA_PROCESS_TEXT,value);i.putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY,true);
        return i;
    }
    private Intent sendTranslation(String value){
        return new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,value);
    }
    private boolean launchTranslation(Intent i){
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try{startActivity(i);return true;}catch(RuntimeException e){return false;}
    }
    private void openTranslation(boolean google){
        if(secureTools()||panel!=Panel.TRANSLATION)return;
        openTranslationValue(toolText,google);
    }
    private void openTranslationValue(final String value,boolean google){
        if(secureTools())return;
        if(value.trim().isEmpty()){say("ဘာသာပြန်လိုတဲ့စာကို ရွေးပါ သို့မဟုတ် ကူးထားပါ။");return;}
        if(google){
            final String pkg="com.google.android.apps.translate";
            if(launchTranslation(processTranslation(value).setPackage(pkg)))return;
            if(launchTranslation(sendTranslation(value).setPackage(pkg)))return;
            say("Google Translate မရှိပါ။ အခြား ဘာသာပြန် App ရွေးပါ။");return;
        }
        // A system chooser allows an explicit user selection; no request is sent by Thakhin.
        Intent i=processTranslation(value);
        try{
            if(!getPackageManager().queryIntentActivities(i,PackageManager.MATCH_DEFAULT_ONLY).isEmpty()
                    &&launchTranslation(Intent.createChooser(i,"ဘာသာပြန် App ရွေးပါ")))return;
        }catch(RuntimeException ignored){}
        if(!launchTranslation(Intent.createChooser(sendTranslation(value),"စာသားအတွက် ဘာသာပြန် App ရွေးပါ")))
            say("Install a compatible translation app first.");
    }
    private void heightPanel(LinearLayout body){int value=ThemePalette.keyHeight(prefs().getInt("keyHeight",56),false);TextView ht=toolLabel("ခလုတ်အမြင့် "+value+" dp",17);body.addView(ht);SeekBar bar=new SeekBar(this);bar.setMax(16);bar.setProgress(value-48);bar.setContentDescription("Keyboard height");body.addView(bar);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int n,boolean user){ht.setText("ခလုတ်အမြင့် "+(48+n)+" dp");if(user)prefs().edit().putInt("keyHeight",48+n).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});panelButton(body,"အသုံးပြုရန်",()->closePanel());panelButton(body,"ပုံမှန်အရွယ် ပြန်ထားရန်",()->{prefs().edit().putInt("keyHeight",56).apply();closePanel();});}
    private View wrap(View view){
        int side=prefs().getInt("oneHand",0);boolean floatMode=prefs().getBoolean("floating",false)&&!landscape();
        if(!floatMode&&side==0)return view;
        int width=getResources().getDisplayMetrics().widthPixels;
        if(!floatMode){LinearLayout row=rowContainer();row.setGravity(Gravity.BOTTOM);Button move=make(side==1?"›":"‹",true,22);move.setContentDescription("Move or expand keyboard");move.setOnClickListener(v->{prefs().edit().putInt("oneHand",side==1?2:1).apply();refresh();});move.setOnLongClickListener(v->{prefs().edit().putInt("oneHand",0).apply();refresh();return true;});if(side==2)row.addView(move,new LinearLayout.LayoutParams(0,dp(70),1));row.addView(view,new LinearLayout.LayoutParams((int)(width*.82f),-2));if(side==1)row.addView(move,new LinearLayout.LayoutParams(0,dp(70),1));return row;}
        final int h=Math.max(dp(330),(int)(getResources().getDisplayMetrics().heightPixels*.62f));floatingRoot=new FrameLayout(this){@Override protected void onMeasure(int w,int heightSpec){int limit=View.MeasureSpec.getSize(heightSpec);super.onMeasure(w,View.MeasureSpec.makeMeasureSpec(limit>0?Math.min(h,limit):h,View.MeasureSpec.EXACTLY));}};floatingRoot.setLayoutParams(new ViewGroup.LayoutParams(-1,h));
        floatingCard=new LinearLayout(this);floatingCard.setOrientation(LinearLayout.VERTICAL);floatingCard.setBackground(shape(palette.bg,14));LinearLayout handle=rowContainer();TextView drag=toolLabel("⠿",22);handle.addView(drag,new LinearLayout.LayoutParams(0,dp(28),1));Button dock=make("⊡",true,18);dock.setContentDescription("Dock keyboard");dock.setOnClickListener(v->{prefs().edit().putBoolean("floating",false).apply();refresh();});handle.addView(dock,new LinearLayout.LayoutParams(dp(42),dp(28)));floatingCard.addView(handle);floatingCard.addView(view,new LinearLayout.LayoutParams(-1,-2));
        int w=(int)(width*.82f);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(w,-2,Gravity.TOP|Gravity.LEFT);lp.leftMargin=floatingX<0?(width-w)/2:Math.max(0,Math.min(width-w,floatingX));lp.topMargin=floatingY<0?dp(20):floatingY;floatingRoot.addView(floatingCard,lp);
        FrameLayout fr=floatingRoot;LinearLayout card=floatingCard;fr.post(()->{FrameLayout.LayoutParams q=(FrameLayout.LayoutParams)card.getLayoutParams();q.topMargin=Math.max(0,Math.min(Math.max(0,fr.getHeight()-card.getHeight()),floatingY<0?fr.getHeight()-card.getHeight()-dp(12):floatingY));card.setLayoutParams(q);});
        drag.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;public boolean onTouch(View v,MotionEvent e){FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)card.getLayoutParams();if(e.getActionMasked()==MotionEvent.ACTION_DOWN){x=e.getRawX();y=e.getRawY();left=p.leftMargin;top=p.topMargin;return true;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){floatingX=p.leftMargin=Math.max(0,Math.min(fr.getWidth()-card.getWidth(),left+(int)(e.getRawX()-x)));floatingY=p.topMargin=Math.max(0,Math.min(fr.getHeight()-card.getHeight(),top+(int)(e.getRawY()-y)));card.setLayoutParams(p);fr.requestLayout();return true;}return true;}});
        return floatingRoot;
    }
    @Override public void onComputeInsets(Insets out){super.onComputeInsets(out);if(floatingRoot!=null&&floatingCard!=null){int[] location=new int[2];floatingCard.getLocationInWindow(location);View decor=getWindow().getWindow().getDecorView();out.contentTopInsets=decor.getHeight();out.visibleTopInsets=decor.getHeight();out.touchableInsets=Insets.TOUCHABLE_INSETS_REGION;out.touchableRegion.set(location[0],location[1],location[0]+floatingCard.getWidth(),location[1]+floatingCard.getHeight());}}
    private void openSettings(boolean microphone){openPage("settings",microphone);}
    private void openPage(String page,boolean microphone){stopVoice();closeLiveTranslation(false);Intent intent=new Intent(this,MainActivity.class);intent.putExtra("page",page);intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);intent.putExtra("request_mic",microphone);try{startActivity(intent);}catch(RuntimeException ex){say("Open Thakhin Keyboard setup from the launcher.");}}
    private void updateMic(){if(micKey!=null){micKey.setVoiceState(voiceSession!=null?(voiceProcessing?2:1):0);micKey.setEnabled(!secureTools());micKey.setContentDescription(voiceSession==null?"Voice typing":voiceProcessing?"Processing speech":"Finish voice typing");}displayVoicePreview();}
    private void startOrFinishVoice(){
        if(secureTools()){say("Voice is disabled for private fields.");return;}
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){openSettings(true);return;}
        if(voiceSession!=null&&recognizer!=null){voiceSession.requestFinish();return;}
        if(!SpeechRecognizer.isRecognitionAvailable(this)){say("Install an Android speech recognition service first.");return;}
        InputConnection current=connection();if(current==null||!visible)return;finishRoman();pendingE=false;clearUndo();
        try{
            recognizer=SpeechRecognizer.createSpeechRecognizer(this);
            VoiceSession session=new VoiceSession();voiceSession=session;voiceProcessing=false;
            recognizer.setRecognitionListener(session);
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,lastLanguage==Mode.EN?"en-US":"my-MM");
            i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,prefs().getBoolean("offlineVoice",false));
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);
            recognizer.startListening(i);updateMic();
        }catch(RuntimeException e){stopVoice();say("Speech service unavailable. Check Android voice settings.");}
    }
    private void stopVoice(){
        SpeechRecognizer old=recognizer;
        VoiceSession session=voiceSession;
        recognizer=null;voiceSession=null;voiceProcessing=false;
        if(session!=null){session.transcript.cancel();handler.removeCallbacks(session.finalDeadline);}
        if(old!=null){try{old.cancel();}catch(RuntimeException ignored){}try{old.destroy();}catch(RuntimeException ignored){}}
        updateMic();
    }
    private final class VoiceSession implements RecognitionListener{
        final String editorPackage;final int fieldId;final long generation;
        final DictationTranscript transcript=new DictationTranscript();
        final Runnable finalDeadline=()->{if(valid()){stopVoice();say("Speech service did not return a final result. Try again.");}};
        VoiceSession(){EditorInfo info=getCurrentInputEditorInfo();editorPackage=info==null?"":info.packageName;fieldId=info==null?0:info.fieldId;generation=speechEditorGeneration;}
        boolean valid(){EditorInfo info=getCurrentInputEditorInfo();return voiceSession==this&&!secureTools()&&visible&&generation==speechEditorGeneration&&info!=null&&java.util.Objects.equals(editorPackage,info.packageName)&&fieldId==info.fieldId;}
        private ArrayList<String> results(Bundle b){return b==null?null:b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);}
        private void processing(){if(!valid())return;voiceProcessing=true;updateMic();handler.removeCallbacks(finalDeadline);handler.postDelayed(finalDeadline,12000);}
        void requestFinish(){if(!valid()||voiceProcessing||recognizer==null)return;processing();try{recognizer.stopListening();}catch(RuntimeException e){stopVoice();say("Speech service unavailable.");}}
        @Override public void onReadyForSpeech(Bundle params){if(valid())updateMic();}
        @Override public void onBeginningOfSpeech(){}
        @Override public void onRmsChanged(float rmsdB){}
        @Override public void onBufferReceived(byte[] buffer){}
        // Android's endpointer calls onResults after speech ends; no additional user tap is required.
        @Override public void onEndOfSpeech(){processing();}
        @Override public void onPartialResults(Bundle partialResults){if(valid()){transcript.update(results(partialResults));displayVoicePreview();}}
        @Override public void onEvent(int type,Bundle params){}
        @Override public void onResults(Bundle bundle){
            if(!valid())return;
            String text=transcript.finish(results(bundle));InputConnection target=connection();
            // Clear the voice session before committing. A selection callback cannot cause duplicate writes.
            stopVoice();
            if(!text.isEmpty()&&target!=null){try{if(!target.commitText(text,1))say("Unable to insert speech result.");}catch(RuntimeException e){say("Unable to insert speech result.");}}
            else say("No speech recognized.");
            updateCandidates();
        }
        @Override public void onError(int code){if(!valid())return;stopVoice();if(code==SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)say("Microphone permission required.");else if(code==SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED||code==SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE)say("Speech language model unavailable. Check the installed provider.");else if(code==SpeechRecognizer.ERROR_NETWORK||code==SpeechRecognizer.ERROR_NETWORK_TIMEOUT)say("Speech network error. Check the offline speech model or internet.");else if(code==SpeechRecognizer.ERROR_RECOGNIZER_BUSY)say("Speech service busy. Try again.");else say("No speech result. Check your speech service.");}
    }
}
