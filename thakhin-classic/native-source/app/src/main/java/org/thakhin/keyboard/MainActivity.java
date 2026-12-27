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
    private TextView status;
    private Typeface myFont;
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private boolean systemDark(){return (getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;}
    private void colors(){String mode=prefs.getString("appMode","system");boolean dark="dark".equals(mode)||("system".equals(mode)&&systemDark());screenBg=dark?0xff17232b:0xfffaf7f1;surface=dark?0xff21333e:0xffffffff;ink=dark?0xfff2f6f5:0xff192f32;muted=dark?0xffb7cbcc:0xff617273;accent=dark?0xff8ee2ce:0xff087b70;accentWash=dark?0xff294d48:0xffdff1e8;outline=dark?0xff36505a:0xffe5e0d6;}
    private GradientDrawable rounded(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String label,int sp,int color,boolean bold){TextView t=new TextView(this);t.setText(label);t.setTextSize(sp);t.setTextColor(color);t.setLineSpacing(dp(2),1.0f);if(myFont!=null&&label.matches("(?s).*[\\u1000-\\u109f].*"))t.setTypeface(Typeface.create(myFont,bold?Typeface.BOLD:Typeface.NORMAL));else t.setTypeface(Typeface.DEFAULT,bold?Typeface.BOLD:Typeface.NORMAL);return t;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void space(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private void heading(String title,String sub){TextView t=text(title,30,ink,true);content.addView(t);space(content,6);content.addView(text(sub,15,muted,false));space(content,17);}
    private void section(String name){space(content,14);content.addView(text(name,17,ink,true));space(content,8);}
    private void addCard(LinearLayout card){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);content.addView(card,p);}
    private LinearLayout card(){LinearLayout c=vertical();c.setPadding(dp(14),dp(13),dp(14),dp(13));c.setBackground(rounded(surface,20,outline));return c;}
    private Button actionButton(String label,boolean primary,Runnable action){Button b=new Button(this);b.setText(label);b.setTextSize(14);b.setAllCaps(false);b.setTextColor(primary?0xffffffff:accent);b.setBackground(rounded(primary?0xff087b70:accentWash,14,0));b.setMinHeight(dp(48));b.setPadding(dp(10),dp(4),dp(10),dp(4));if(myFont!=null&&label.matches("(?s).*[\\u1000-\\u109f].*"))b.setTypeface(myFont);b.setOnClickListener(v->action.run());return b;}
    private void tile(LinearLayout parent,String symbol,String title,String desc,Runnable action){
        LinearLayout row=horizontal();row.setPadding(0,dp(9),0,dp(9));row.setMinimumHeight(dp(66));
        TextView icon=text(symbol,23,accent,true);icon.setGravity(Gravity.CENTER);icon.setBackground(rounded(accentWash,13,0));row.addView(icon,new LinearLayout.LayoutParams(dp(46),dp(46)));
        LinearLayout word=vertical();word.setPadding(dp(12),0,dp(8),0);word.addView(text(title,16,ink,true));space(word,3);word.addView(text(desc,13,muted,false));row.addView(word,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=text("›",27,muted,false);arrow.setGravity(Gravity.CENTER);row.addView(arrow,new LinearLayout.LayoutParams(dp(23),-2));row.setOnClickListener(v->action.run());row.setContentDescription(title+" "+desc);parent.addView(row);View divider=new View(this);divider.setBackgroundColor(outline);LinearLayout.LayoutParams sep=new LinearLayout.LayoutParams(-1,dp(1));sep.leftMargin=dp(58);parent.addView(divider,sep);
    }
    private void enable(){startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));}
    private void choose(){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();}
    private void requestMic(){if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},7);else Toast.makeText(this,"Microphone permission granted",Toast.LENGTH_SHORT).show();}
    private String statusString(){InputMethodManager m=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);boolean enabled=false;for(InputMethodInfo i:m.getEnabledInputMethodList())if(getPackageName().equals(i.getPackageName()))enabled=true;String current=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);boolean selected=current!=null&&current.startsWith(getPackageName()+"/");return (enabled?"✓ ဖွင့်ထားပြီး · Enabled":"• Enable required")+"\n"+(selected?"✓ ရွေးထားပြီး · Selected":"• Select Thakhin Keyboard");}
    private String micStatus(){return checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED?"✓ Microphone allowed":"Optional microphone permission";}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);prefs=getSharedPreferences("appearance",MODE_PRIVATE);try{myFont=Typeface.createFromAsset(getAssets(),"NotoSansMyanmar-Regular.ttf");}catch(Exception ignored){}
        String target=getIntent().getStringExtra("page");page="themes".equals(target)?1:"settings".equals(target)?2:0;if(b!=null)page=b.getInt("page",page);render(0);
        if(getIntent().getBooleanExtra("request_mic",false))requestMic();
    }
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("page",page);}
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);String target=intent.getStringExtra("page");if("themes".equals(target))show(1);if("settings".equals(target))show(2);if(intent.getBooleanExtra("request_mic",false))requestMic();}
    @Override public void onResume(){super.onResume();if(status!=null)status.setText(statusString());}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] grants){super.onRequestPermissionsResult(r,p,grants);if(page==2)render(scroll==null?0:scroll.getScrollY());else if(status!=null)status.setText(statusString());}
    private void show(int n){page=n;render(0);}
    private void render(int oldY){colors();getWindow().setStatusBarColor(screenBg);getWindow().setNavigationBarColor(screenBg);getWindow().getDecorView().setSystemUiVisibility(screenBg==0xfffaf7f1?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
        root=vertical();root.setBackgroundColor(screenBg);root.setFocusableInTouchMode(true);scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setClipToPadding(false);
        content=vertical();content.setPadding(dp(18),dp(20),dp(18),dp(18));scroll.addView(content,new ScrollView.LayoutParams(-1,-2));root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        status=null;if(page==0)home();else if(page==1)themes();else settings();
        nav=horizontal();nav.setPadding(dp(6),dp(5),dp(6),dp(5));nav.setBackground(rounded(surface,30,outline));LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,dp(66));np.setMargins(dp(14),dp(6),dp(14),dp(10));root.addView(nav,np);
        String[] names={"⌂\nပင်မ","◈\nအပြင်အဆင်","⚙\nဆက်တင်"};String[] desc={"Home","Themes","Settings"};
        for(int i=0;i<3;i++){final int which=i;TextView button=text(names[i],15,page==i?accent:muted,page==i);button.setGravity(Gravity.CENTER);button.setBackground(rounded(page==i?accentWash:surface,24,0));button.setContentDescription(desc[i]);button.setClickable(true);button.setOnClickListener(v->show(which));LinearLayout.LayoutParams b=new LinearLayout.LayoutParams(0,-1,1);b.setMargins(dp(2),0,dp(2),0);nav.addView(button,b);}
        setContentView(root);root.requestFocus();if(oldY>0)scroll.post(()->scroll.scrollTo(0,oldY));
    }
    private void home(){
        LinearLayout intro=horizontal();ImageView logo=new ImageView(this);logo.setImageResource(getApplicationInfo().icon);intro.addView(logo,new LinearLayout.LayoutParams(dp(74),dp(74)));LinearLayout title=vertical();title.setPadding(dp(12),0,0,0);title.addView(text("Thakhin Keyboard",25,ink,true));title.addView(text("CLASSIC 1.2.1",13,accent,true));intro.addView(title,new LinearLayout.LayoutParams(0,-2,1));content.addView(intro);space(content,12);content.addView(text("မြန်မာ၊ English နဲ့ ပါဠိစာရိုက်ရန်",16,muted,false));space(content,16);
        LinearLayout setup=card();setup.addView(text("စတင်အသုံးပြုရန်",20,ink,true));space(setup,6);status=text(statusString(),15,accent,true);setup.addView(status);space(setup,8);LinearLayout actions=horizontal();Button b=actionButton("1. Enable",true,()->enable()),c=actionButton("2. Select",false,()->choose());actions.addView(b,new LinearLayout.LayoutParams(0,dp(49),1));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(49),1);cp.leftMargin=dp(8);actions.addView(c,cp);setup.addView(actions);addCard(setup);
        section("စာရိုက်စမ်းရန် · Try it");LinearLayout test=card();EditText edit=new EditText(this);edit.setHint("ဒီနေရာတွင် စာရိုက်စမ်းပါ…");edit.setTextSize(17);edit.setTextColor(ink);edit.setHintTextColor(muted);edit.setMinLines(3);edit.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);edit.setPadding(dp(10),dp(8),dp(10),dp(8));edit.setBackground(rounded(screenBg,12,outline));test.addView(edit,new LinearLayout.LayoutParams(-1,-2));addCard(test);
        section("အမြန်လုပ်ဆောင်ရန်");LinearLayout quick=card();tile(quick,"◈","အပြင်အဆင် ရွေးရန်","Theme preview ၂၂ မျိုး",()->show(1));tile(quick,"⌨","စာရိုက်နည်း လမ်းညွှန်","သဝေထိုး၊ ပါဠိဆင့်၊ မြန်မာဂဏန်း",()->guide());tile(quick,"●","အသံဖြင့် စာရိုက်ခြင်း",micStatus(),()->show(2));addCard(quick);
        TextView privacy=text("စာရိုက်မှုနှင့် local အကြံပြုစနစ်သည် ဖုန်းအတွင်းမှာပဲ အလုပ်လုပ်ပါသည်။ Voice သုံးမှ Android speech service ကို ခေါ်ပါမည်။",14,accent,false);privacy.setPadding(dp(14),dp(12),dp(14),dp(12));privacy.setBackground(rounded(accentWash,16,0));content.addView(privacy);
    }
    private void guide(){new AlertDialog.Builder(this).setTitle("စာရိုက်နည်း").setMessage("🌐 — မြန်မာ / English\n123 — မြန်မာဂဏန်း ၁၂၃၄၅၆၇၈၉၀ နှင့် English digits\n\nေ + န = နေ\nတ နှိပ်ပြီး တ ကိုဖိထား = တ္တ\nက → ဏ → ္ → ဍ → ာ = ကဏ္ဍာ\nေ → မ → တ → တ ကိုဖိထား → ာ = မေတ္တာ\nေ → စ → တ → န → ာ = စေတနာ\n\nme → မေတ္တာ / mean / နေကောင်းလား\nVoice: waveform ခလုတ်ကို နှိပ်ပါ။").setPositiveButton("ပိတ်ရန်",null).show();}
    private void themes(){
        heading("အပြင်အဆင်များ","အရောင်နဲ့ ပုံစံရွေးပါ · All themes are free");
        int selected=ThemePalette.normalize(prefs.getInt("theme",0));
        LinearLayout featured=card();featured.addView(text("ရွေးထားသည့် Theme · Selected",16,accent,true));space(featured,9);ThemePreviewView pv=new ThemePreviewView(this,ThemePalette.get(selected,systemDark()));featured.addView(pv,new LinearLayout.LayoutParams(-1,dp(178)));space(featured,7);featured.addView(text("✓ "+ThemePalette.name(selected),18,ink,true));addCard(featured);
        for(String group:new String[]{"Everyday","Heritage","Cosmos","Sport","Cozy"}){section(group);int[] ids=ThemePalette.groupIds(group);for(int i=0;i<ids.length;i+=2){LinearLayout row=horizontal();row.setGravity(Gravity.TOP);for(int j=i;j<Math.min(ids.length,i+2);j++){int id=ids[j];LinearLayout c=vertical();c.setPadding(dp(5),dp(5),dp(5),dp(8));c.setBackground(rounded(surface,15,id==selected?accent:outline));ThemePreviewView preview=new ThemePreviewView(this,ThemePalette.get(id,systemDark()));c.addView(preview,new LinearLayout.LayoutParams(-1,dp(104)));space(c,6);TextView label=text((id==selected?"✓ ":"")+ThemePalette.name(id),13,id==selected?accent:ink,true);label.setPadding(dp(4),0,0,0);c.addView(label);c.setOnClickListener(v->{int scrollY=scroll.getScrollY();prefs.edit().putInt("theme",id).apply();render(scrollY);});c.setContentDescription(ThemePalette.name(id)+(id==selected?" selected":" apply theme"));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(dp(3),dp(4),dp(3),dp(4));row.addView(c,cp);}if(i+1>=ids.length)row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));content.addView(row);}}
        space(content,14);content.addView(text("ပုံစံအားလုံးကို offline အသုံးပြုနိုင်သည်။ Sport အပြင်အဆင်များသည် ကိုယ်ပိုင် fan badge များဖြစ်ပြီး တရားဝင်အသင်း logo မဟုတ်ပါ။",14,muted,false));
    }
    private void settings(){
        heading("ဆက်တင်များ","ကီးဘုတ်ကို သင့်စိတ်ကြိုက် ပြင်ဆင်ပါ။");
        section("အသံနှင့် စာရိုက်ခြင်း");LinearLayout voice=card();tile(voice,"▅","အသံဖြင့် စာရိုက်ခြင်း",micStatus(),()->requestMic());Switch offline=new Switch(this);offline.setText("Prefer offline voice model");offline.setTextColor(ink);offline.setChecked(prefs.getBoolean("offlineVoice",false));offline.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean("offlineVoice",c).apply());voice.addView(offline);addCard(voice);
        section("ကီးဘုတ် · Keyboard");LinearLayout keyboard=card();tile(keyboard,"⌨","ကီးဘုတ် ဖွင့်ရန်","Android input settings",()->enable());tile(keyboard,"⇄","ကီးဘုတ် ပြောင်းရန်","Select input method",()->choose());tile(keyboard,"◈","အပြင်အဆင်",ThemePalette.name(prefs.getInt("theme",0)),()->show(1));
        TextView size=text("ခလုတ်အမြင့် · "+ThemePalette.keyHeight(prefs.getInt("keyHeight",56),false)+" dp",16,ink,true);keyboard.addView(size);SeekBar bar=new SeekBar(this);bar.setMax(16);bar.setProgress(ThemePalette.keyHeight(prefs.getInt("keyHeight",56),false)-48);bar.setContentDescription("Keyboard key height");bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int n,boolean user){int val=48+n;size.setText("ခလုတ်အမြင့် · "+val+" dp");if(user)prefs.edit().putInt("keyHeight",val).apply();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});keyboard.addView(bar);
        TextView sample=text("English 48 – 64 dp · မြန်မာလက်ကွက် အမြင့်ကို အလိုအလျောက် ချုံ့ထားသည်",13,muted,false);keyboard.addView(sample);space(keyboard,6);
        Switch sound=new Switch(this);sound.setText("ခလုတ်အသံ · Key sound");sound.setTextColor(ink);sound.setChecked(prefs.getBoolean("keySound",false));sound.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean("keySound",c).apply());keyboard.addView(sound);
        Switch touch=new Switch(this);touch.setText("တုန်ခါမှု · Touch feedback");touch.setTextColor(ink);touch.setChecked(prefs.getBoolean("keyHaptic",false));touch.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean("keyHaptic",c).apply());keyboard.addView(touch);addCard(keyboard);
        section("အက်ပ်ပုံစံ · App appearance");LinearLayout appearance=card();String mode=prefs.getString("appMode","system");LinearLayout modes=horizontal();for(String name:new String[]{"system","light","dark"}){String label=name.substring(0,1).toUpperCase()+name.substring(1);Button b=actionButton(label,name.equals(mode),()->{prefs.edit().putString("appMode",name).apply();render(scroll.getScrollY());});LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(46),1);bp.setMargins(dp(2),0,dp(2),0);modes.addView(b,bp);}appearance.addView(modes);addCard(appearance);
        section("အကူအညီ");LinearLayout help=card();tile(help,"?","စာရိုက်နည်း လမ်းညွှန်","Myanmar • English • Pali",()->guide());tile(help,"ⓘ","Thakhin Keyboard အကြောင်း","Classic 1.2.1",()->new AlertDialog.Builder(this).setTitle("Thakhin Keyboard Classic").setMessage("Version 1.2.1\nNative Android system keyboard. 108 local aliases, 22 themes free. Myanmar3 MIT layout and Noto Sans Myanmar OFL font.").setPositiveButton("OK",null).show());addCard(help);
    }
}
