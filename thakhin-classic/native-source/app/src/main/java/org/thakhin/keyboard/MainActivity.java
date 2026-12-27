package org.thakhin.keyboard;
import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;

public final class MainActivity extends Activity {
    private TextView status;
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private void addText(LinearLayout p,String text,int size,int color){TextView t=new TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(5),0,dp(8));p.addView(t);}
    private Button button(LinearLayout p,String label,Runnable action){Button b=new Button(this);b.setAllCaps(false);b.setText(label);b.setMinHeight(dp(48));b.setOnClickListener(v->action.run());p.addView(b,new LinearLayout.LayoutParams(-1,-2));return b;}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);p.setPadding(dp(22),dp(22),dp(22),dp(22));p.setBackgroundColor(0xfff2f5f8);scroll.addView(p);
        ImageView logo=new ImageView(this);logo.setImageResource(getApplicationInfo().icon);p.addView(logo,new LinearLayout.LayoutParams(dp(76),dp(76)));
        addText(p,"Thakhin Keyboard",29,0xff142739);addText(p,"CLASSIC 1.1.0 · မြန်မာ / English / ပါဠိ",16,0xff38687b);
        status=new TextView(this);status.setTextSize(15);status.setPadding(0,dp(8),0,dp(8));p.addView(status);
        button(p,"1. Enable Keyboard · ကီးဘုတ် ဖွင့်ရန်",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        button(p,"2. Select Keyboard · ရွေးချယ်ရန်",()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
        button(p,"3. Microphone permission (optional)",()->{if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},7);else Toast.makeText(this,"Microphone permission granted",Toast.LENGTH_SHORT).show();});
        addText(p,"Theme · အရောင်",18,0xff142739);
        final String[] labels={"System","Light","Dark","Jade","Cyber Matrix","Gold","Rose"};
        final SharedPreferences prefs=getSharedPreferences("appearance",MODE_PRIVATE);
        Spinner theme=new Spinner(this);theme.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,labels));int old=prefs.getInt("theme",0);theme.setSelection(Math.max(0,Math.min(6,old)));theme.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> a,View v,int position,long id){prefs.edit().putInt("theme",position).apply();}public void onNothingSelected(AdapterView<?> a){}});p.addView(theme);
        Switch offline=new Switch(this);offline.setText("Prefer offline speech model");offline.setChecked(prefs.getBoolean("offlineVoice",false));offline.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean("offlineVoice",checked).apply());p.addView(offline);
        addText(p,"စာရိုက်စမ်းရန် · Try typing",19,0xff142739);EditText edit=new EditText(this);edit.setHint("Type here…");edit.setMinLines(3);edit.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);p.addView(edit,new LinearLayout.LayoutParams(-1,-2));
        addText(p,"မြန်မာ: ေ → န = နေ\nပါဠိ: တ → တ ကိုဖိထား = တ္တ\nEnglish: me → မေတ္တာ / mean / နေကောင်းလား\nmetta + Space → မေတ္တာ · cetana → စေတနာ",15,0xff243649);
        addText(p,"စာရိုက်ခြင်းနှင့် အကြံပြုစာလုံးများ offline သုံးနိုင်သည်။ Voice သည် ဖုန်းရှိ speech service ပေါ်မူတည်သည်။ No API key or direct Internet permission.",14,0xff546879);
        setContentView(scroll);
        if(getIntent().getBooleanExtra("request_mic",false)&&checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},7);
    }
    private void update(){if(status==null)return;InputMethodManager m=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);boolean enabled=false;for(InputMethodInfo i:m.getEnabledInputMethodList())if(getPackageName().equals(i.getPackageName()))enabled=true;String current=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);boolean selected=current!=null&&current.startsWith(getPackageName()+"/");status.setText((enabled?"✓ Enabled":"• Enable required")+"  |  "+(selected?"✓ Selected":"• Select Classic")+"\nMic: "+(checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED?"Allowed":"Optional"));}
    @Override public void onResume(){super.onResume();update();}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] grant){super.onRequestPermissionsResult(r,p,grant);update();}
}
