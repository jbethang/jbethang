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
    private enum Mode {MY,EN,NUM,SYM,EMOJI}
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
    @Override public void onCreate(){super.onCreate();try{myFont=Typeface.createFromAsset(getAssets(),"NotoSansMyanmar-Regular.ttf");}catch(Exception ignored){}}
    @Override public boolean onEvaluateFullscreenMode(){return false;}
    @Override public void onStartInput(EditorInfo info,boolean restarting){
        super.onStartInput(info,restarting);
        if(!restarting){stopVoice();roman.clear();pendingE=false;}
        privateField=false;romanAllowed=false;
        if(info!=null){int type=info.inputType,cls=type&InputType.TYPE_MASK_CLASS,var=type&InputType.TYPE_MASK_VARIATION;
            privateField=(cls==InputType.TYPE_CLASS_TEXT&&(var==InputType.TYPE_TEXT_VARIATION_PASSWORD||var==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||var==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))||(cls==InputType.TYPE_CLASS_NUMBER&&var==InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            boolean plain=cls==InputType.TYPE_CLASS_TEXT&&!privateField&&var!=InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS&&var!=InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS&&var!=InputType.TYPE_TEXT_VARIATION_URI;
            romanAllowed=plain;
            if(cls==InputType.TYPE_CLASS_NUMBER||cls==InputType.TYPE_CLASS_PHONE||cls==InputType.TYPE_CLASS_DATETIME){mode=Mode.NUM;}
            else if(privateField||!plain){mode=Mode.EN;}else if(mode==Mode.NUM||mode==Mode.SYM||mode==Mode.EMOJI)mode=lastLanguage;
        }
        if(privateField){stopVoice();roman.clear();pendingE=false;}
    }
    @Override public void onStartInputView(EditorInfo info,boolean restarting){super.onStartInputView(info,restarting);visible=true;refresh();}
    @Override public void onFinishInputView(boolean finishingInput){visible=false;stopRepeat();stopVoice();finishRoman();pendingE=false;super.onFinishInputView(finishingInput);}
    @Override public void onFinishInput(){stopVoice();roman.clear();pendingE=false;super.onFinishInput();}
    @Override public void onDestroy(){visible=false;stopVoice();stopRepeat();handler.removeCallbacksAndMessages(null);super.onDestroy();}
    @Override public void onUpdateSelection(int oldStart,int oldEnd,int newStart,int newEnd,int candStart,int candEnd){
        super.onUpdateSelection(oldStart,oldEnd,newStart,newEnd,candStart,candEnd);
        if(!visible||privateField)return;
        if(romanAllowed){RomanInput.Editor editor=romanEditor();if(editor!=null)roman.syncSelection(editor,newStart,newEnd,candEnd);}
        if(newStart!=newEnd)pendingE=false;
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
    private int letterHeight(){return ThemePalette.keyboardRowHeight(prefs().getInt("keyHeight",56),getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE,mode==Mode.MY?6:4);}
    private View createKeyboard(){
        readTheme();keyboard=new LinearLayout(this);keyboard.setOrientation(LinearLayout.VERTICAL);keyboard.setPadding(dp(3),dp(2),dp(3),dp(4));keyboard.setBackground(new ThemeArt.Backdrop(palette));micKey=null;
        LinearLayout tools=rowContainer();
        toolbar(tools,"☺","Emoji",()->changeMode(mode==Mode.EMOJI?lastLanguage:Mode.EMOJI));
        toolbar(tools,"◈","Theme gallery",()->openPage("themes",false));
        toolbar(tools,"⚙","Keyboard settings",()->openSettings(false));
        micKey=new IconKey(this,false,themeAccent);style(micKey,"",true,16);micKey.setContentDescription("Voice typing");micKey.setEnabled(!privateField);micKey.setOnClickListener(v->startOrFinishVoice());add(tools,micKey,1,36);
        keyboard.addView(tools);candidateRow=rowContainer();keyboard.addView(candidateRow,new LinearLayout.LayoutParams(-1,dp(43)));
        switch(mode){
          case MY:
            if(!shift){row("ဇ|ဗ|ဂ|ဒ|ဓ|ရ|ဝ|ွ|ှ|ဲ|ံ");row("ဆ|တ|န|မ|အ|ပ|က|င|သ|စ|ဟ");row("ေ|ျ|ိ|ီ|်|ါ|့|ြ|ု|ူ|း");row("<SHIFT>|ဖ|ထ|ခ|လ|ဘ|ည|ာ|ယ|ဥ|<DEL>");row("ဏ|္|ဍ|ဋ|ဠ|တ္တ|မ္မ|၊|။");}
            else{row("ဳ|ဴ|ဵ|ဨ|ၐ|ၑ|ၒ|ၓ|ဢ");row("ဋ|ဌ|ဍ|ဎ|ၔ|ၕ|ၖ|ၗ|ၘ|ၙ");row("ဈ|ဃ|ဿ|ဣ|ဤ|ဥ|ဦ|ဧ|ဩ|ဪ");row("<SHIFT>|ဠ|ဉ|ဏ|၌|၍|၏|၎င်း|င်္|<DEL>");row("္|တ္တ|မ္မ|က္က|၊|။");}break;
          case EN:row(shift?"Q|W|E|R|T|Y|U|I|O|P":"q|w|e|r|t|y|u|i|o|p");row(shift?"A|S|D|F|G|H|J|K|L":"a|s|d|f|g|h|j|k|l");row(shift?"<SHIFT>|Z|X|C|V|B|N|M|<DEL>":"<SHIFT>|z|x|c|v|b|n|m|<DEL>");break;
          case NUM:if(lastLanguage==Mode.MY){row("၁|၂|၃|၄|၅|၆|၇|၈|၉|၀");row("1|2|3|4|5|6|7|8|9|0");}else{row("1|2|3|4|5|6|7|8|9|0");row("၁|၂|၃|၄|၅|၆|၇|၈|၉|၀");}row("@|#|$|%|&|*|+|-|=|<DEL>");row("(|)|[|]|/|?|!|:|;|,");break;
          case SYM:row("€|£|¥|₹|₩|¢|©|®|™|•");row("@|#|$|%|&|*|+|-|=|<DEL>");row("✓|★|♥|…|~|^|_|<|>|?");break;
          case EMOJI:row("😀|😂|😍|🥰|😊|🙂|😎|😭|😅|🤔");row("👍|🙏|❤️|💚|💯|🎉|🔥|✨|⭐|👏");row("🙌|💪|🤝|🌸|🌈|☀️|🌙|🎂|🎁|<DEL>");break;
        }
        row((mode==Mode.NUM||mode==Mode.SYM)?"<NUM>|<LANG>|<SPACE>|<SYM>|<ENTER>":"<NUM>|<LANG>|<SPACE>|.|<ENTER>");updateCandidates();updateMic();return keyboard;
    }
    private void toolbar(LinearLayout row,String text,String desc,Runnable action){Button b=make(text,true,15);b.setContentDescription(desc);b.setOnClickListener(v->action.run());if("Language".equals(desc))b.setOnLongClickListener(v->{((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();return true;});add(row,b,1,36);}
    private String label(String k){switch(k){case "<LANG>":return "";case "<NUM>":return mode==Mode.MY||mode==Mode.EN?"123":"ABC";case "<SYM>":return mode==Mode.SYM?"123":"#+=";case "<SHIFT>":return shift?"⬆":"⇧";case "<DEL>":return "⌫";case "<ENTER>":return "↵";case "<SPACE>":return "";case "္":return "ဆင့် ္";default:return k.length()==1&&"ျြွှေါာိီဲုူံ့်း".contains(k)?"◌"+k:k;}}
    private void feedback(View v){if(prefs().getBoolean("keyHaptic",false))v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);if(prefs().getBoolean("keySound",false)){android.media.AudioManager m=(android.media.AudioManager)getSystemService(AUDIO_SERVICE);if(m!=null)m.playSoundEffect(android.media.AudioManager.FX_KEY_CLICK,0.5f);}}
    private void row(String spec){
        LinearLayout r=rowContainer();
        if(mode==Mode.EN&&(spec.startsWith("a|s|")||spec.startsWith("A|S|")))r.setPadding(dp(13),0,dp(13),0);
        for(String k:spec.split("\\|",-1)){
            boolean action=k.startsWith("<")&&k.endsWith(">");
            int size=action?17:mode==Mode.EMOJI?24:22;if(k.equals("္"))size=14;if(k.equals("တ္တ")||k.equals("မ္မ"))size=19;
            Button b;if(k.equals("<LANG>"))b=style(new IconKey(this,true,themeInk),"",true,17);else if(k.equals("<SPACE>")&&!palette.fanCode().isEmpty())b=style(new SpaceKey(this,palette),"",false,12);else b=make(label(k),action,size);
            if(mode==Mode.MY){b.setIncludeFontPadding(false);b.setMaxLines(1);b.setAutoSizeTextTypeUniformWithConfiguration(12,Math.min(size,19),1,android.util.TypedValue.COMPLEX_UNIT_SP);}
            if(k.equals("<ENTER>")){b.setBackground(shape(palette.enter,palette.radius));b.setTextColor(palette.enterInk);}
            b.setContentDescription(k.equals("<SPACE>")?"Space":k.equals("<DEL>")?"Delete":k.equals("<LANG>")?"Switch Myanmar and English":k.equals("<NUM>")?"Numbers or letters":k.equals("<SYM>")?"Symbols and numbers":k.equals("<ENTER>")?"Enter":k.equals("<SHIFT>")?"Shift":k);
            b.setOnClickListener(v->{feedback(v);key(k,false);});
            if(mode==Mode.MY&&TypingEngine.isConsonant(k))b.setOnLongClickListener(v->{feedback(v);key(k,true);return true;});
            if(k.equals("<DEL>"))attachRepeat(b);
            if(k.equals("<LANG>"))b.setOnLongClickListener(v->{finishRoman();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();return true;});
            float weight=k.equals("<SPACE>")?4.5f:k.equals("<ENTER>")?1.45f:k.equals("<NUM>")?1.3f:k.equals("္")?1.4f:1;
            add(r,b,weight,letterHeight());
        }
        keyboard.addView(r);
    }
    private void toggleLanguage(){changeMode(lastLanguage==Mode.MY?Mode.EN:Mode.MY);}
    private void changeMode(Mode m){finishRoman();pendingE=false;shift=false;mode=m;if(m==Mode.MY||m==Mode.EN)lastLanguage=m;refresh();}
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
    private void finishRoman(){try{roman.finish(romanEditor());}catch(RuntimeException e){roman.clear();}}
    private void romanLetter(String letter){RomanInput.Editor e=romanEditor();if(e!=null)roman.letter(e,letter,romanAllowed);}
    private boolean replaceRoman(String word,boolean space){RomanInput.Editor e=romanEditor();InputConnection ic=connection();if(e==null||ic==null||!romanAllowed)return false;ic.beginBatchEdit();try{return roman.replace(e,word,space);}finally{ic.endBatchEdit();}}
    private void key(String k,boolean held){InputConnection c=connection();if(c==null)return;try{
        switch(k){
            case "<LANG>":toggleLanguage();return;
            case "<NUM>":changeMode(mode==Mode.MY||mode==Mode.EN?Mode.NUM:lastLanguage);return;
            case "<SYM>":changeMode(mode==Mode.SYM?Mode.NUM:Mode.SYM);return;
            case "<SHIFT>":shift=!shift;refresh();return;
            case "<DEL>":delete();break;
            case "<SPACE>":String auto=TypingEngine.autoSpace(roman.token());if(auto!=null&&replaceRoman(auto,true))break;finishRoman();pendingE=false;c.commitText(" ",1);break;
            case "<ENTER>":finishRoman();pendingE=false;EditorInfo info=getCurrentInputEditorInfo();int action=info==null?EditorInfo.IME_ACTION_NONE:info.imeOptions&EditorInfo.IME_MASK_ACTION;if(action!=EditorInfo.IME_ACTION_NONE&&action!=EditorInfo.IME_ACTION_UNSPECIFIED&&info!=null&&(info.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)==0)c.performEditorAction(action);else c.commitText("\n",1);break;
            default:
                if(mode==Mode.EN&&k.matches("[A-Za-z]")){romanLetter(k);if(shift){shift=false;refresh();return;}}
                else if(mode==Mode.MY){finishRoman();TypingEngine.Edit e=TypingEngine.myanmar(before(),k,pendingE,held);pendingE=e.pending;if(e.remove>0){CharSequence selection=c.getSelectedText(0);if(selection!=null&&selection.length()>0){c.commitText(k,1);}else{c.beginBatchEdit();try{if(c.deleteSurroundingText(e.remove,0))c.commitText(e.insert,1);else c.commitText(k,1);}finally{c.endBatchEdit();}}}else if(!e.insert.isEmpty())c.commitText(e.insert,1);}
                else{finishRoman();pendingE=false;c.commitText(k,1);}break;
        }
        }catch(RuntimeException e){say("Input unavailable in this field. Try again.");roman.clear();pendingE=false;}updateCandidates();}
    private void delete(){
        InputConnection c=connection();if(c==null)return;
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
    private void candidate(String label,Runnable click){Button b=make(label,true,15);b.setTextColor(themeInk);b.setOnClickListener(v->click.run());add(candidateRow,b,1,41);}
    private void updateCandidates(){
        if(candidateRow==null)return;candidateRow.removeAllViews();
        if(privateField){hint("");return;}
        if(mode==Mode.MY){if(pendingE){hint("ေ → ဗျည်းရွေးပါ");return;}for(TypingEngine.Completion c:TypingEngine.myanmarCompletions(before())){candidate(c.label,()->{InputConnection ic=connection();if(ic!=null){ic.commitText(c.append+" ",1);updateCandidates();}});}return;}
        if(mode==Mode.EN&&romanAllowed){String[] words=Dictionary.candidates(roman.token());if(words.length>0){for(String w:words)candidate(w,()->{replaceRoman(w,true);updateCandidates();});return;}if(!roman.token().isEmpty()){hint(roman.token());return;}}
        hint("");
    }
    private void openSettings(boolean microphone){openPage("settings",microphone);}
    private void openPage(String page,boolean microphone){Intent intent=new Intent(this,MainActivity.class);intent.putExtra("page",page);intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);intent.putExtra("request_mic",microphone);try{startActivity(intent);}catch(RuntimeException ex){say("Open Thakhin Keyboard setup from the launcher.");}}
    private void updateMic(){if(micKey!=null){micKey.setVoiceState(voiceSession!=null?(voiceProcessing?2:1):0);micKey.setEnabled(!privateField);}}
    private void startOrFinishVoice(){
        if(privateField){say("Voice is disabled for password fields.");return;}
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){openSettings(true);return;}
        if(voiceSession!=null&&recognizer!=null){if(!voiceProcessing){voiceProcessing=true;updateMic();try{recognizer.stopListening();}catch(RuntimeException e){stopVoice();say("Speech service unavailable.");}}return;}
        if(!SpeechRecognizer.isRecognitionAvailable(this)){say("Install an Android speech recognition service first.");return;}
        InputConnection current=connection();if(current==null)return;finishRoman();pendingE=false;
        try{recognizer=SpeechRecognizer.createSpeechRecognizer(this);VoiceSession session=new VoiceSession(current);voiceSession=session;voiceProcessing=false;recognizer.setRecognitionListener(session);Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,lastLanguage==Mode.EN?"en-US":"my-MM");i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,prefs().getBoolean("offlineVoice",false));i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);recognizer.startListening(i);updateMic();}catch(RuntimeException e){stopVoice();say("Speech service unavailable. Check Android voice settings.");}
    }
    private void stopVoice(){SpeechRecognizer old=recognizer;recognizer=null;voiceSession=null;voiceProcessing=false;if(old!=null){try{old.cancel();}catch(RuntimeException ignored){}try{old.destroy();}catch(RuntimeException ignored){}}updateMic();}
    private final class VoiceSession implements RecognitionListener{
        final String editorPackage;final int fieldId;VoiceSession(InputConnection c){EditorInfo info=getCurrentInputEditorInfo();editorPackage=info==null?"":info.packageName;fieldId=info==null?0:info.fieldId;}
        boolean valid(){EditorInfo info=getCurrentInputEditorInfo();return voiceSession==this&&!privateField&&visible&&info!=null&&java.util.Objects.equals(editorPackage,info.packageName)&&fieldId==info.fieldId;}
        @Override public void onReadyForSpeech(Bundle params){if(valid())say("Listening…");}
        @Override public void onBeginningOfSpeech(){}
        @Override public void onRmsChanged(float rmsdB){}
        @Override public void onBufferReceived(byte[] buffer){}
        @Override public void onEndOfSpeech(){if(valid()){voiceProcessing=true;updateMic();}}
        @Override public void onPartialResults(Bundle partialResults){}
        @Override public void onEvent(int type,Bundle params){}
        @Override public void onResults(Bundle results){if(!valid())return;ArrayList<String> texts=results==null?null:results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);InputConnection target=connection();if(texts!=null&&!texts.isEmpty()&&target!=null){try{target.commitText(texts.get(0)+" ",1);}catch(RuntimeException ignored){}}else if(texts==null||texts.isEmpty())say("No speech recognized.");stopVoice();updateCandidates();}
        @Override public void onError(int code){if(!valid())return;stopVoice();if(code==SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)say("Microphone permission required.");else if(code==SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED||code==SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE)say("Burmese speech model unavailable. Check the installed provider.");else if(code==SpeechRecognizer.ERROR_NETWORK||code==SpeechRecognizer.ERROR_NETWORK_TIMEOUT)say("Speech network error. Check the offline speech model or internet.");else if(code==SpeechRecognizer.ERROR_RECOGNIZER_BUSY)say("Speech service busy. Try again.");else say("No speech result. Check your speech service.");}
    }
}
