package org.thakhin.keyboard;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;

public final class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout root,content,nav;
    private ScrollView scroll;
    private int page=0,screenBg,surface,ink,muted,accent,accentWash,outline;
    private TextView status;private int logoTheme=0;
    private Typeface myFont;
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private boolean systemDark(){return (getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;}
    private void colors(){String mode=prefs.getString("appMode","system");boolean dark="dark".equals(mode)||("system".equals(mode)&&systemDark());screenBg=dark?0xff12182e:0xfff6f8ff;surface=dark?0xff202948:0xffffffff;ink=dark?0xfff3f5ff:0xff14213d;muted=dark?0xffc4cce8:0xff586580;accent=dark?0xffbdc7ff:0xff080799;accentWash=dark?0xff303969:0xffe7ebff;outline=dark?0xff39466a:0xffdce2f4;}
    private GradientDrawable rounded(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String label,int sp,int color,boolean bold){TextView t=new TextView(this);t.setText(label);t.setTextSize(sp);t.setTextColor(color);t.setLineSpacing(dp(2),1.0f);if(myFont!=null&&label.matches("(?s).*[\\u1000-\\u109f].*"))t.setTypeface(Typeface.create(myFont,bold?Typeface.BOLD:Typeface.NORMAL));else t.setTypeface(Typeface.DEFAULT,bold?Typeface.BOLD:Typeface.NORMAL);return t;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void space(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private void heading(String title,String sub){TextView t=text(title,32,ink,true);content.addView(t);space(content,6);content.addView(text(sub,16,muted,false));space(content,17);}
    private void section(String name){space(content,14);content.addView(text(name,18,ink,true));space(content,8);}
    private void addCard(LinearLayout card){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);content.addView(card,p);}
    private LinearLayout settingsCard(){LinearLayout c=vertical();c.setBackground(rounded(surface,22,outline));c.setPadding(dp(14),dp(3),dp(14),dp(3));return c;}
    private LinearLayout card(){LinearLayout c=vertical();c.setPadding(dp(14),dp(13),dp(14),dp(13));c.setBackground(rounded(surface,20,outline));return c;}
    private Button actionButton(String label,boolean primary,Runnable action){Button b=new Button(this);b.setText(label);b.setTextSize(14);b.setAllCaps(false);b.setTextColor(primary?0xffffffff:accent);b.setBackground(rounded(primary?0xff080799:accentWash,14,0));b.setMinHeight(dp(48));b.setPadding(dp(10),dp(4),dp(10),dp(4));if(myFont!=null&&label.matches("(?s).*[\\u1000-\\u109f].*"))b.setTypeface(myFont);b.setOnClickListener(v->action.run());return b;}
    private String iconType(String symbol){switch(symbol){case "◈":return "palette";case "⌨":return "keyboard";case "●":case "▅":return "voice";case "⇄":return "globe";case "?":return "book";case "ⓘ":return "info";default:return symbol;}}
    private void tile(LinearLayout parent,String symbol,String title,String desc,Runnable action){
        if(parent.getChildCount()>0){View divider=new View(this);divider.setBackgroundColor(outline);LinearLayout.LayoutParams sep=new LinearLayout.LayoutParams(-1,dp(1));sep.leftMargin=dp(58);parent.addView(divider,sep);}
        LinearLayout row=horizontal();row.setPadding(0,dp(13),0,dp(13));row.setMinimumHeight(dp(78));
        UiIcon icon=new UiIcon(this,iconType(symbol),accent);icon.setBackground(rounded(accentWash,14,0));row.addView(icon,new LinearLayout.LayoutParams(dp(46),dp(46)));
        LinearLayout word=vertical();word.setPadding(dp(13),0,dp(7),0);word.addView(text(title,18,ink,true));space(word,4);word.addView(text(desc,14,muted,false));row.addView(word,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=text("›",25,muted,false);arrow.setGravity(Gravity.CENTER);row.addView(arrow,new LinearLayout.LayoutParams(dp(21),-2));row.setOnClickListener(v->action.run());row.setContentDescription(title+" "+desc);parent.addView(row);
    }
    private void enable(){startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));}
    private void choose(){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();}
    private void requestMic(){if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},7);else Toast.makeText(this,"Microphone permission granted",Toast.LENGTH_SHORT).show();}
    private String statusString(){InputMethodManager m=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);boolean enabled=false;for(InputMethodInfo i:m.getEnabledInputMethodList())if(getPackageName().equals(i.getPackageName()))enabled=true;String current=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);boolean selected=current!=null&&current.startsWith(getPackageName()+"/");return (enabled?"✓ ဖွင့်ထားပြီး · Enabled":"• Enable required")+"\n"+(selected?"✓ ရွေးထားပြီး · Selected":"• Select Thakhin Keyboard");}
    private String micStatus(){return checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED?"✓ မိုက်ခရိုဖုန်း ခွင့်ပြုပြီး":"မိုက်ခရိုဖုန်း ခွင့်ပြုရန် (ရွေးချယ်နိုင်)";}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);prefs=getSharedPreferences("appearance",MODE_PRIVATE);try{myFont=Typeface.createFromAsset(getAssets(),"NotoSansMyanmar-Regular.ttf");}catch(Exception ignored){}
        String target=getIntent().getStringExtra("page");page="themes".equals(target)?1:"settings".equals(target)?2:0;if(b!=null){page=b.getInt("page",page);logoTheme=b.getInt("logoTheme",0);}render(0);
        if(getIntent().getBooleanExtra("request_mic",false))requestMic();
        if("translation-key".equals(target))translationKeySettings();
    }
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("page",page);b.putInt("logoTheme",logoTheme);}
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);String target=intent.getStringExtra("page");if("themes".equals(target))show(1);if("settings".equals(target))show(2);if(intent.getBooleanExtra("request_mic",false))requestMic();if("translation-key".equals(target)){show(2);translationKeySettings();}}
    @Override public void onResume(){super.onResume();if(status!=null)status.setText(statusString());}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] grants){super.onRequestPermissionsResult(r,p,grants);if(page==2)render(scroll==null?0:scroll.getScrollY());else if(status!=null)status.setText(statusString());}
    private void show(int n){page=n;render(0);}
    private void render(int oldY){colors();getWindow().setStatusBarColor(screenBg);getWindow().setNavigationBarColor(screenBg);getWindow().getDecorView().setSystemUiVisibility(screenBg==0xfff6f8ff?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
        root=vertical();root.setBackgroundColor(screenBg);root.setFocusableInTouchMode(true);scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setClipToPadding(false);
        content=vertical();content.setPadding(dp(18),dp(20),dp(18),dp(18));scroll.addView(content,new ScrollView.LayoutParams(-1,-2));root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        status=null;if(page==0)home();else if(page==1)themes();else settings();
        nav=horizontal();nav.setPadding(dp(6),dp(5),dp(6),dp(5));nav.setBackground(rounded(surface,30,outline));LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,dp(66));np.setMargins(dp(14),dp(6),dp(14),dp(10));root.addView(nav,np);
        String[] names={"ပင်မ","အပြင်အဆင်များ","ဆက်တင်များ"};String[] desc={"Home","Themes","Settings"};String[] icons={"home","palette","settings"};
        for(int i=0;i<3;i++){final int which=i;LinearLayout button=vertical();button.setGravity(Gravity.CENTER);int tint=page==i?accent:muted;button.setBackground(rounded(page==i?accentWash:surface,24,0));UiIcon icon=new UiIcon(this,icons[i],tint);button.addView(icon,new LinearLayout.LayoutParams(dp(38),dp(30)));TextView label=text(names[i],13,tint,page==i);label.setGravity(Gravity.CENTER);button.addView(label);button.setContentDescription(desc[i]);button.setClickable(true);button.setOnClickListener(v->show(which));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-1,1);bp.setMargins(dp(2),0,dp(2),0);nav.addView(button,bp);}
        setContentView(root);root.requestFocus();if(oldY>0)scroll.post(()->scroll.scrollTo(0,oldY));
    }
    private void openTranslate(String action){Intent i=new Intent(this,TranslateActivity.class);if(action!=null)i.putExtra("action",action);startActivity(i);}
    private void home(){
        content.addView(text("သခင်များ သုံးခွင့်ရှိ\nတောသားများသုံး ခွင့်မရှိ",14,accent,true));space(content,7);
        LinearLayout intro=horizontal();LinearLayout title=vertical();title.addView(text("Thakhin Keyboard",32,ink,true));space(title,4);title.addView(text("မြန်မာ၊ English နှင့် ပါဠိ · 1.3.3",15,muted,false));intro.addView(title,new LinearLayout.LayoutParams(0,-2,1));ImageView logo=new ImageView(this);logo.setImageResource(getApplicationInfo().icon);intro.addView(logo,new LinearLayout.LayoutParams(dp(64),dp(64)));content.addView(intro);space(content,20);
        LinearLayout setup=vertical();setup.setPadding(dp(20),dp(19),dp(20),dp(20));GradientDrawable gradient=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff1715ab,0xff08075d});gradient.setCornerRadius(dp(26));setup.setBackground(gradient);
        TextView badge=text("THAKHIN · CLASSIC",12,0xffffffff,true);badge.setPadding(dp(11),dp(6),dp(11),dp(6));badge.setBackground(rounded(0x33ffffff,24,0));setup.addView(badge,new LinearLayout.LayoutParams(-2,-2));space(setup,10);setup.addView(text("ကီးဘုတ် စတင်အသုံးပြုရန်",25,0xffffffff,true));space(setup,8);status=text(statusString(),15,0xffffffff,true);setup.addView(status);space(setup,9);setup.addView(text("Android Settings ထဲမှာ ကီးဘုတ်ဖွင့်ပြီး Thakhin Keyboard ကို ရွေးပါ။",15,0xffe9edff,false));space(setup,13);
        Button b=actionButton("၁။ ကီးဘုတ် ဖွင့်ရန်",false,()->enable());b.setBackground(rounded(0xffffffff,14,0));setup.addView(b,new LinearLayout.LayoutParams(-1,dp(52)));space(setup,8);Button choose=actionButton("၂။ ကီးဘုတ် ရွေးရန်",false,()->choose());choose.setBackground(rounded(0x33ffffff,14,0));choose.setTextColor(0xffffffff);setup.addView(choose,new LinearLayout.LayoutParams(-1,dp(50)));addCard(setup);
        section("ဘာသာပြန် · Translate");LinearLayout translate=card();
        translate.addView(text("စာသား၊ ကင်မရာ၊ ဓာတ်ပုံ၊ အသံ",18,ink,true));
        translate.addView(text("အခမဲ့ offline စာစုများ · ဓာတ်ပုံမှစာကို သီးခြား ဘာသာပြန် App ဖြင့် ဖတ်နိုင်ပါသည်။",14,muted,false));space(translate,8);
        translate.addView(actionButton("ဘာသာပြန် ဖွင့်ရန်",true,()->openTranslate(null)));space(translate,6);
        LinearLayout shortcuts=horizontal();String[] acts={"camera","photos","voice"},labels={"📷 ကင်မရာ","🖼 ဓာတ်ပုံ","အသံ"};
        for(int i=0;i<acts.length;i++){final String action=acts[i];Button btn=actionButton(labels[i],false,()->openTranslate(action));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(0,dp(46),1);pp.setMargins(dp(2),0,dp(2),0);shortcuts.addView(btn,pp);}translate.addView(shortcuts);addCard(translate);
        section("စာရိုက်စမ်းရန်");LinearLayout test=card();test.addView(text("မြန်မာ၊ English၊ Emoji နှင့် ပွတ်ဆွဲစာရိုက်ခြင်း",16,ink,true));space(test,8);EditText edit=new EditText(this);edit.setHint("ဒီနေရာမှာ စာရိုက်စမ်းပါ…");edit.setTextSize(18);edit.setTextColor(ink);edit.setHintTextColor(muted);edit.setMinLines(3);edit.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);FlagImages.attach(edit);edit.setPadding(dp(12),dp(10),dp(12),dp(10));edit.setBackground(rounded(screenBg,15,outline));test.addView(edit,new LinearLayout.LayoutParams(-1,-2));test.addView(text("တိုင်းရင်းသားအလံ Emoji ကို ဤနေရာတွင် စာလုံးတစ်လုံးအဖြစ် စမ်းနိုင်သည်။ အခြား app များတွင် အလံအရောင်နှင့် အမည်ကို စာသားအဖြစ်သာ ထည့်ပါမည်။",13,muted,false));addCard(test);
        section("အမြန်လုပ်ဆောင်ချက်များ");LinearLayout quick=settingsCard();tile(quick,"book","စာရိုက်နည်း လမ်းညွှန်","သဝေထိုး၊ ပါဠိဆင့်၊ မြန်မာဂဏန်း",()->guide());tile(quick,"palette","အပြင်အဆင်များ","အခမဲ့ theme ၃၀ မျိုး",()->show(1));tile(quick,"voice","အသံဖြင့် စာရိုက်ခြင်း",micStatus(),()->voiceSettings());tile(quick,"globe","ကီးဘုတ် ပြောင်းရန်","Thakhin Keyboard ရွေးပါ",()->choose());addCard(quick);
        TextView privacy=text("စာရိုက်မှု၊ Emoji နှင့် ကိုယ်ပိုင် logo ပုံများကို စက်ထဲမှာပဲ အသုံးပြုပါတယ်။ အသံရိုက်ခြင်းက Android speech service ကိုသုံးပြီး Google Cloud ဘာသာပြန်ခြင်းကို ကိုယ်တိုင်ခွင့်ပြုမှသာ သုံးပါမည်။",14,accent,false);privacy.setPadding(dp(14),dp(12),dp(14),dp(12));privacy.setBackground(rounded(accentWash,16,0));content.addView(privacy);
    }
    private void guide(){new AlertDialog.Builder(this).setTitle("စာရိုက်နည်း").setMessage("🌐 — မြန်မာ / English\n123 — မြန်မာဂဏန်း ၁၂၃၄၅၆၇၈၉၀ နှင့် English digits\n\nေ + န = နေ\nတ နှိပ်ပြီး တ ကိုဖိထား = တ္တ\nက → Shift → ဏ → ္ → ဍ → Shift → ာ = ကဏ္ဍာ\nေ → မ → တ → တ ကိုဖိထား → ာ = မေတ္တာ\nေ → စ → တ → န → ာ = စေတနာ\n\nme → မေတ္တာ / mean / နေကောင်းလား\nမြန်မာအကြံပြုတန်းဘေး › ကိုနှိပ်၍ voice နှင့် theme ခလုတ်များ ဖွင့်ပါ။").setPositiveButton("ပိတ်ရန်",null).show();}
    private String themeGroupLabel(String group){switch(group){case "Everyday":return "နေ့စဉ်သုံး · Everyday";case "Heritage":return "ရိုးရာ · Heritage";case "Cosmos":return "စကြဝဠာ · Cosmos";case "Sport":return "အားကစား · Sport";case "Cozy":return "အေးချမ်း · Cozy";case "Ethnic flags":return "တိုင်းရင်းသားအလံ · Ethnic flags";default:return group;}}
    private void themes(){
        heading("အပြင်အဆင်များ","အရောင်နဲ့ ပုံစံရွေးပါ · All themes are free");
        int selected=ThemePalette.allowedTheme(prefs.getInt("theme",0),prefs.getBoolean("flagThemesUnlocked",false));
        LinearLayout featured=card();featured.addView(text("ရွေးထားသည့် Theme · Selected",16,accent,true));space(featured,9);ThemePreviewView pv=new ThemePreviewView(this,ThemePalette.get(selected,systemDark()),selected);featured.addView(pv,new LinearLayout.LayoutParams(-1,dp(178)));space(featured,7);featured.addView(text("✓ "+ThemePalette.name(selected),18,ink,true));space(featured,8);featured.addView(actionButton("Spacebar logo ပုံ ရွေးရန်",false,()->logoSettings()));addCard(featured);
        for(String group:new String[]{"Everyday","Heritage","Cosmos","Sport","Cozy","Ethnic flags"}){section(themeGroupLabel(group));int[] ids=ThemePalette.groupIds(group);for(int i=0;i<ids.length;i+=2){LinearLayout row=horizontal();row.setGravity(Gravity.TOP);for(int j=i;j<Math.min(ids.length,i+2);j++){int id=ids[j];LinearLayout c=vertical();c.setPadding(dp(5),dp(5),dp(5),dp(8));c.setBackground(rounded(surface,15,id==selected?accent:outline));ThemePreviewView preview=new ThemePreviewView(this,ThemePalette.get(id,systemDark()),id);c.addView(preview,new LinearLayout.LayoutParams(-1,dp(104)));space(c,6);TextView label=text((id==selected?"✓ ":!ThemePalette.themeAllowed(id,prefs.getBoolean("flagThemesUnlocked",false))?"🔒 ":"")+ThemePalette.name(id),13,id==selected?accent:ink,true);label.setPadding(dp(4),0,0,0);c.addView(label);c.setOnClickListener(v->selectTheme(id));c.setContentDescription(ThemePalette.name(id)+(id==selected?" selected":" apply theme"));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(dp(3),dp(4),dp(3),dp(4));row.addView(c,cp);}if(i+1>=ids.length)row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));content.addView(row);}}
        space(content,14);content.addView(text("ပုံစံအားလုံးကို offline အသုံးပြုနိုင်သည်။ Sport အပြင်အဆင်များသည် ကိုယ်ပိုင် fan badge များဖြစ်ပြီး တရားဝင်အသင်း logo မဟုတ်ပါ။",14,muted,false));
    }
    private void selectTheme(int id){
        if(ThemePalette.themeAllowed(id,prefs.getBoolean("flagThemesUnlocked",false))){int y=scroll.getScrollY();prefs.edit().putInt("theme",id).apply();render(y);return;}
        // A custom view avoids Android's message/list content conflict and keeps both buttons visible.
        LinearLayout body=vertical();body.setPadding(dp(20),dp(20),dp(20),dp(20));body.setBackground(rounded(surface,24,outline));
        TextView question=text("တောသားလား?\nသခင်လား?",24,ink,true);question.setGravity(Gravity.CENTER);body.addView(question,new LinearLayout.LayoutParams(-1,-2));space(body,18);
        ScrollView viewport=new ScrollView(this);viewport.setFillViewport(false);viewport.addView(body,new ScrollView.LayoutParams(-1,-2));
        AlertDialog prompt=new AlertDialog.Builder(this).setView(viewport).create();
        Button first=actionButton("တောသား",false,()->prompt.dismiss());first.setTextSize(20);first.setMinHeight(dp(60));first.setContentDescription("တောသား");body.addView(first,new LinearLayout.LayoutParams(-1,-2));space(body,12);
        Button second=actionButton("သခင်",true,()->{prompt.dismiss();if(ThemePalette.unlockChoice("သခင်")){prefs.edit().putBoolean("flagThemesUnlocked",true).apply();selectTheme(id);}});
        second.setTextSize(20);second.setMinHeight(dp(60));second.setContentDescription("သခင်");body.addView(second,new LinearLayout.LayoutParams(-1,-2));
        prompt.show();
        if(prompt.getWindow()!=null){prompt.getWindow().setBackgroundDrawableResource(android.R.color.transparent);prompt.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);}

    }
    private void toggle(LinearLayout parent,String label,String key,boolean initial){
        Switch sw=new Switch(this);sw.setText(label);sw.setTextSize(16);sw.setTextColor(ink);sw.setPadding(0,dp(10),0,dp(10));sw.setThumbTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{accent,muted}));sw.setTrackTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{accentWash,outline}));sw.setChecked(prefs.getBoolean(key,initial));sw.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean(key,c).apply());parent.addView(sw);
    }
    private void dialog(String title,LinearLayout body){body.setPadding(dp(22),dp(13),dp(22),dp(16));ScrollView sc=new ScrollView(this);sc.addView(body);new AlertDialog.Builder(this).setTitle(title).setView(sc).setPositiveButton("ပြီးပါပြီ",(d,w)->render(scroll.getScrollY())).show();}
    private String selectedTheme(){return ThemePalette.name(ThemePalette.allowedTheme(prefs.getInt("theme",0),prefs.getBoolean("flagThemesUnlocked",false)));}
    private void voiceSettings(){LinearLayout body=vertical();body.addView(text(micStatus(),16,ink,true));space(body,8);body.addView(actionButton("မိုက်ခရိုဖုန်း ခွင့်ပြုရန်",true,()->requestMic()));toggle(body,"အင်တာနက်မပါဘဲ အသံစနစ် ဦးစားပေးရန်","offlineVoice",false);body.addView(text("Voice သည် Android speech service ကို အသုံးပြုသည်။ ပြောနေစဉ် စာသားအကြမ်းကို ပြပြီး အသံဆုံးလျှင် အလိုအလျောက် ထည့်ပေးမည်။ Provider က partial results ထောက်ပံ့မှ ပြောနေစဉ် ပြနိုင်ပါသည်။",14,muted,false));dialog("အသံဖြင့် စာရိုက်ခြင်း",body);}
    private void translationKeySettings(){
        LinearLayout body=vertical();body.setPadding(dp(18),dp(10),dp(18),dp(12));
        body.addView(text("Live Translate ကို အခမဲ့ offline စာစုဖြင့် Key မလိုဘဲ သုံးနိုင်ပါသည်။ Google Cloud သည် ရွေးချယ်နိုင်သော ဝန်ဆောင်မှုဖြစ်ပြီး ကိုယ်တိုင်ခွင့်ပြုမှသာ မူရင်းစာသားကို Google ထံ ပို့ပါမည်။ ကိုယ်ပိုင် API key၊ ငွေတောင်းခံမှု စနစ် လိုအပ်ပြီး အခကြေးငွေ ဖြစ်နိုင်ပါသည်။",15,ink,false));
        body.addView(text(CloudTranslation.hasKey()?"Key ကို ယာယီ အသုံးပြုထားသည် (ဖိုင်တွင် မသိမ်းပါ)။":"Key မရှိသေးပါ။",14,muted,true));
        EditText key=new EditText(this);key.setHint("Own restricted Google Cloud Translation API key");
        key.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        key.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        key.setSingleLine(true);key.setSaveEnabled(false);key.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        body.addView(key);
        body.addView(text("Key ကို Cloud Translation API သာ သုံးရန် ကန့်သတ်ပြီး quota/budget သတ်မှတ်ပါ။ Key ကို စကားဝိုင်းထဲ မပို့ပါနှင့်။ ဖျက်ခြင်း သို့မဟုတ် App process ပိတ်ခြင်းအထိ Memory ထဲသာ ရှိပါမည်။",13,muted,false));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Google Cloud Key · ရွေးချယ်နိုင်").setView(body)
            .setPositiveButton("Key သုံးရန်",(d,w)->{CloudTranslation.setKey(key.getText().toString());key.setText("");})
            .setNeutralButton("Key ဖျက်ရန်",(d,w)->{CloudTranslation.setKey("");key.setText("");})
            .setNegativeButton("မလုပ်တော့ပါ",(d,w)->key.setText("")).create();
        dialog.setOnDismissListener(d->key.setText(""));dialog.show();
        if(dialog.getWindow()!=null)dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }
    private void sizeSettings(){LinearLayout body=vertical();
        TextView size=text("",16,ink,true),font=text("",16,ink,true);TextView example=text("မေတ္တာ  စေတနာ  ကဏ္ဍာ",ThemePalette.fontSize(prefs.getInt("myFontSize",26)),ink,false);example.setGravity(Gravity.CENTER);example.setPadding(0,dp(10),0,dp(10));
        SeekBar height=new SeekBar(this);height.setMax(16);height.setProgress(ThemePalette.keyHeight(prefs.getInt("keyHeight",56),false)-48);
        size.setText("ခလုတ်အမြင့် · "+(48+height.getProgress())+" dp");body.addView(size);body.addView(height);
        height.setContentDescription("Keyboard height");height.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int n,boolean user){size.setText("ခလုတ်အမြင့် · "+(48+n)+" dp");if(user)prefs.edit().putInt("keyHeight",48+n).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
        space(body,8);SeekBar letters=new SeekBar(this);letters.setMax(10);letters.setProgress(ThemePalette.fontSize(prefs.getInt("myFontSize",26))-20);font.setText("မြန်မာစာလုံး · "+(20+letters.getProgress())+" sp");body.addView(font);body.addView(letters);body.addView(example);
        letters.setContentDescription("Myanmar font size");letters.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int n,boolean user){font.setText("မြန်မာစာလုံး · "+(20+n)+" sp");example.setTextSize(20+n);if(user)prefs.edit().putInt("myFontSize",20+n).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
        body.addView(text("မြန်မာလက်ကွက်ကို အလယ်ထိ မမြင့်စေရန် အလိုအလျောက် ချုံ့ထားပါသည်။ ပြောင်းလဲမှုများသည် နောက်တစ်ကြိမ် keyboard ဖွင့်လျှင် သက်ရောက်မည်။",14,muted,false));
        body.addView(actionButton("ကီးဘုတ် ပုံမှန်အကျယ် ပြန်ထားရန်",false,()->{prefs.edit().putInt("oneHand",0).putBoolean("floating",false).apply();Toast.makeText(this,"ပုံမှန် အကျယ် ပြန်ထားပြီးပါပြီ။",Toast.LENGTH_SHORT).show();}));
        dialog("စာလုံးနှင့် ခလုတ်အရွယ်အစား",body);
    }
    private void touchSettings(){LinearLayout body=vertical();toggle(body,"ခလုတ်အသံ","keySound",false);toggle(body,"တုန်ခါမှု","keyHaptic",false);dialog("ကီးဘုတ် ထိတွေ့မှု",body);}
    private void typingSettings(){LinearLayout body=vertical();toggle(body,"အကြံပြုစာလုံးများ","suggestions",true);toggle(body,"English စာလုံးပေါင်း အလိုအလျောက်ပြင်ရန်","englishAutoCorrect",true);toggle(body,"English Emoji အကြံပြုရန်","englishEmoji",true);toggle(body,"မြန်မာ စာလုံးပေါင်း အလိုအလျောက်ပြင်ရန်","myanmarAutoCorrect",true);toggle(body,"မြန်မာ Emoji အကြံပြုရန်","myanmarEmoji",true);toggle(body,"အတိုကောက် အလိုအလျောက် ဖြည့်ရန်","autoExpand",true);toggle(body,"English ပွတ်ဆွဲစာရိုက်ခြင်း","glide",true);toggle(body,"မြန်မာ ပွတ်ဆွဲစာရိုက်ခြင်း","myGlide",true);toggle(body,"Shift စာလုံးအညွှန်းများ","keyHints",false);body.addView(text("မြန်မာနှင့် English စာလုံးများကို လက်မလွှတ်ဘဲ ဆွဲပြီး အကြံပြုစာလုံး ရွေးနိုင်သည်။ Shift ကိုနှိပ်၍ ပါဠိဆင့်စာများ ရိုက်နိုင်သည်။",14,muted,false));dialog("စာရိုက်ခြင်း",body);}
    private void appearanceSettings(){String[] values={"system","light","dark"};String[] names={"စနစ်အတိုင်း","အလင်း","အမှောင်"};String mode=prefs.getString("appMode","system");int checked=mode.equals("light")?1:mode.equals("dark")?2:0;
        new AlertDialog.Builder(this).setTitle("အက်ပ်ပုံစံ").setSingleChoiceItems(names,checked,(d,n)->{prefs.edit().putString("appMode",values[n]).apply();d.dismiss();render(scroll.getScrollY());}).setNegativeButton("ပိတ်ရန်",null).show();}
    private void logoSettings(){
        final int id=ThemePalette.normalize(prefs.getInt("theme",0));LinearLayout body=vertical();body.addView(text(selectedTheme(),18,ink,true));space(body,8);
        ThemePreviewView preview=new ThemePreviewView(this,ThemePalette.get(id,systemDark()),id);body.addView(preview,new LinearLayout.LayoutParams(-1,dp(146)));space(body,8);
        body.addView(text(LogoStore.has(this,id)?"ကိုယ်ပိုင် logo ပုံ ထည့်ထားသည်။":"ဖုန်းထဲက သင့်ပုံကို Spacebar မှာ ထည့်နိုင်သည်။",14,muted,false));
        AlertDialog d=new AlertDialog.Builder(this).setTitle("Spacebar logo").setView(body).setPositiveButton("ပုံရွေးရန်",(x,w)->pickLogo(id)).setNeutralButton("မူလပုံစံ",(x,w)->{LogoStore.clear(this,id);render(scroll.getScrollY());}).setNegativeButton("ပိတ်ရန်",null).create();body.setPadding(dp(20),dp(10),dp(20),dp(10));d.show();
    }
    private void pickLogo(int id){logoTheme=id;Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);try{startActivityForResult(i,81);}catch(ActivityNotFoundException ex){Toast.makeText(this,"Image picker unavailable",Toast.LENGTH_LONG).show();}}
    @Override public void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=81||result!=RESULT_OK||data==null||data.getData()==null)return;final android.net.Uri uri=data.getData();final int selected=logoTheme;
        new Thread(()->{try{LogoStore.save(getApplicationContext(),selected,uri);runOnUiThread(()->{if(!isFinishing()&&!isDestroyed()){render(scroll.getScrollY());Toast.makeText(this,"Logo saved",Toast.LENGTH_SHORT).show();}});}catch(Exception|OutOfMemoryError e){runOnUiThread(()->{if(!isFinishing())Toast.makeText(this,"Cannot open image. Try a smaller PNG or JPG.",Toast.LENGTH_LONG).show();});}},"logo-import").start();
    }
    private void settings(){
        content.addView(text("စာရိုက်ပုံကို ချိန်ညှိပါ",14,accent,true));space(content,8);heading("ဆက်တင်များ","ကီးဘုတ်ကို သင့်စိတ်ကြိုက် ပြင်ဆင်ပါ။");
        section("အသံနှင့် စာရိုက်ခြင်း");LinearLayout voice=settingsCard();tile(voice,"voice","အသံဖြင့် စာရိုက်ခြင်း",micStatus(),()->voiceSettings());tile(voice,"translate","ဘာသာပြန်","စာသား · ကင်မရာ · ဓာတ်ပုံ · အသံ",()->openTranslate(null));tile(voice,"translate","Live Translate · Cloud ဆက်တင်","အခမဲ့ offline စာစုများ · Google Cloud သီးခြားရွေးနိုင်သည်",()->translationKeySettings());addCard(voice);
        section("ကီးဘုတ်များ");LinearLayout kb=settingsCard();tile(kb,"globe","ကီးဘုတ်များ စီမံရန်","မြန်မာ · အင်္ဂလိပ် · ပါဠိ",()->enable());tile(kb,"keyboard","ကီးဘုတ် ပြောင်းရန်","Android ကီးဘုတ် ရွေးရန်",()->choose());tile(kb,"chat","အမြန်စာစုများ","ne · me · metta · cetana",()->guide());addCard(kb);
        section("ပုံစံနှင့် စာရိုက်မှု ဆက်တင်များ");LinearLayout pref=settingsCard();tile(pref,"palette","အပြင်အဆင်များ",selectedTheme()+" · ၃၀ မျိုး",()->show(1));tile(pref,"image","နေရာလွတ်ခလုတ် အမှတ်တံဆိပ်","ကိုယ်ပိုင်ပုံ ထည့်ရန်",()->logoSettings());tile(pref,"text","စာလုံးနှင့် ခလုတ်အရွယ်အစား","မြန်မာစာလုံး "+ThemePalette.fontSize(prefs.getInt("myFontSize",26))+" sp",()->sizeSettings());tile(pref,"touch","ကီးဘုတ် ထိတွေ့မှု","အသံ · တုန်ခါမှု",()->touchSettings());tile(pref,"swipe","စာရိုက်ခြင်း","အကြံပြုစာလုံး · မြန်မာ / English ပွတ်ဆွဲ",()->typingSettings());tile(pref,"moon","အက်ပ် ပုံစံ","အလင်း · အမှောင် · စနစ်အတိုင်း",()->appearanceSettings());addCard(pref);
        section("အကူအညီ");LinearLayout help=settingsCard();tile(help,"book","စာရိုက်နည်း လမ်းညွှန်","မြန်မာ၊ ပါဠိ၊ အတိုကောက်",()->guide());tile(help,"info","Thakhin Keyboard အကြောင်း","Classic 1.3.3",()->new AlertDialog.Builder(this).setTitle("Thakhin Keyboard Classic").setMessage("Version 1.3.3\nNative Android IME · 108 local aliases · 30 themes · Unicode emoji · Myanmar and English glide · Myanmar and English spelling and suggestions · 12-tool menu. Clipboard saves are manual and local. Live speech preview (provider-dependent), automatic final dictation, and explicit Google Translate / other app handoff. Live Translate has a private source composer, 24 target languages and limited offline exact phrases. Google Cloud can be enabled with your own key and explicit consent each session. Companion Translate supports photo/camera handoff and voice transcript.").setPositiveButton("OK",null).show());addCard(help);
    }
}
