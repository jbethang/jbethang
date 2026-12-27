package org.thakhin.keyboard;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

public final class TranslateActivity extends Activity {
    private static final int PHOTO=91,CAMERA=92,MIC=93;
    private static final String GOOGLE_TRANSLATE="com.google.android.apps.translate",GOOGLE_LENS="com.google.ar.lens",GOOGLE_APP="com.google.android.googlequicksearchbox";
    private int ink=0xff14213d,bg=0xfff6f8ff,cardBg=0xffffffff,accent=0xff080799,wash=0xffe7ebff,muted=0xff586580;
    private LinearLayout body;
    private EditText source;
    private Spinner speechLanguage,target;
    private TextView translation,status,imageInfo;
    private Button copy,mic,shareImage;
    private ImageView previewImage;
    private Typeface myFont;
    private Uri selectedImage,capturePending;
    private boolean capturedImageShared=false;
    private long imageGeneration=0;
    private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
    private boolean resumed=false,requestVoiceOnPermission=false,startVoiceAfterResume=false;
    private SpeechRecognizer recognizer;
    private Voice voice;
    private static final String[] SPEECH_CODES={"my-MM","en-US","ms-MY","zh-CN","zh-TW","th-TH","ar-SA","ja-JP","fil-PH","hi-IN","id-ID","km-KH","ko-KR","bn-BD","pl-PL","pt-BR","ru-RU","es-ES","ta-IN","te-IN","tr-TR","uk-UA","ur-PK","vi-VN"};
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private TextView text(String t,int size,int color,boolean bold){
        TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setLineSpacing(dp(2),1.0f);
        if(myFont!=null&&t.matches("(?s).*[\\u1000-\\u109f].*"))v.setTypeface(Typeface.create(myFont,bold?Typeface.BOLD:Typeface.NORMAL));
        else v.setTypeface(Typeface.DEFAULT,bold?Typeface.BOLD:Typeface.NORMAL);return v;
    }
    private void gap(LinearLayout box,int h){box.addView(new View(this),new LinearLayout.LayoutParams(1,dp(h)));}
    private Button button(String title,boolean primary,Runnable r){
        Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(15);b.setMinHeight(dp(44));b.setPadding(dp(6),dp(4),dp(6),dp(4));b.setTextColor(primary?0xffffffff:accent);b.setBackground(shape(primary?0xff080799:wash,13));
        if(myFont!=null&&title.matches("(?s).*[\\u1000-\\u109f].*"))b.setTypeface(myFont);
        b.setOnClickListener(v->r.run());return b;
    }
    private void columnButton(LinearLayout row,Button b){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(47),1);p.setMargins(dp(2),dp(2),dp(2),dp(2));row.addView(b,p);}
    private LinearLayout card(){LinearLayout l=vertical();l.setPadding(dp(14),dp(13),dp(14),dp(13));l.setBackground(shape(cardBg,18));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);body.addView(l,p);return l;}
    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);
        String appMode=getSharedPreferences("appearance",MODE_PRIVATE).getString("appMode","system");
        boolean dark="dark".equals(appMode)||("system".equals(appMode)&&(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES);
        if(dark){ink=0xfff3f5ff;bg=0xff12182e;cardBg=0xff202948;accent=0xffbdc7ff;wash=0xff303969;muted=0xffc4cce8;}
        getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        try{myFont=Typeface.createFromAsset(getAssets(),"NotoSansMyanmar-Regular.ttf");}catch(Exception ignored){}
        TranslateCaptureStore.prune(TranslateCaptureProvider.directory(this),System.currentTimeMillis());
        if(saved!=null){String token=saved.getString("pending_capture");if(token!=null)capturePending=Uri.parse(token);}
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);body=vertical();body.setPadding(dp(16),dp(12),dp(16),dp(20));body.setFocusableInTouchMode(true);scroll.addView(body);setContentView(scroll);
        LinearLayout heading=horizontal();Button back=button("‹",false,this::finish);heading.addView(back,new LinearLayout.LayoutParams(dp(46),dp(44)));TextView title=text("ဘာသာပြန် · Translate",25,ink,true);title.setPadding(dp(10),0,0,0);heading.addView(title,new LinearLayout.LayoutParams(0,-2,1));body.addView(heading);
        gap(body,7);body.addView(text("စာသား · Camera · Photos · Voice",14,muted,false));gap(body,12);
        LinearLayout inputs=card();inputs.addView(text("ဘာသာစကား · Languages",18,ink,true));gap(inputs,4);
        inputs.addView(text("အသံပြောမည့် ဘာသာစကား · Voice input",13,muted,false));speechLanguage=spinner();inputs.addView(speechLanguage);speechLanguage.setSelection(0);
        inputs.addView(text("ပြန်ဆိုမည့် ဘာသာစကား · Translate to",13,muted,false));target=spinner();inputs.addView(target);target.setSelection(2);
        inputs.addView(text("မူရင်းစာသား · Source",15,ink,true));source=new EditText(this);source.setHint("ဒီနေရာမှာ ရိုက်ပါ သို့မဟုတ် အသံဖြင့် ပြောပါ");source.setTextSize(18);source.setTextColor(ink);source.setHintTextColor(muted);source.setGravity(Gravity.TOP|Gravity.START);source.setMinLines(3);source.setMaxLines(6);source.setBackground(shape(bg,12));source.setPadding(dp(10),dp(10),dp(10),dp(10));source.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);source.setFilters(new InputFilter[]{new InputFilter.LengthFilter(LiveTranslation.MAX_SOURCE)});source.setSaveEnabled(false);source.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);source.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        inputs.addView(source,new LinearLayout.LayoutParams(-1,-2));gap(inputs,6);
        LinearLayout actions=horizontal();mic=button("အသံ · Voice",false,this::startOrFinishVoice);columnButton(actions,mic);columnButton(actions,button("ရှင်းရန် · Clear",false,()->{stopVoice();source.setText("");}));inputs.addView(actions);
        status=text("အသံဖြင့် စာရေးခြင်းသည် Android စနစ်၏ အသံဝန်ဆောင်မှုကို သုံးပါသည်။",13,muted,false);status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);inputs.addView(status);gap(inputs,6);
        inputs.addView(text("ဘာသာပြန်ရလဒ် · Translation",17,ink,true));translation=text("",19,ink,false);translation.setTextIsSelectable(true);translation.setMinHeight(dp(72));translation.setPadding(dp(9),dp(8),dp(9),dp(8));translation.setBackground(shape(wash,12));inputs.addView(translation);gap(inputs,6);
        copy=button("ဘာသာပြန်စာကို ကူးရန် · Copy",true,this::copyResult);inputs.addView(copy);gap(inputs,5);
        inputs.addView(button("အခြား App ဖြင့် ဘာသာပြန်ရန်",false,this::confirmTextHandoff));
        gap(inputs,5);inputs.addView(text("အခမဲ့ offline စာစုများကိုသာ တိုက်ရိုက် ဘာသာပြန်နိုင်ပါသည်။ အခြားစာသားကို ကိုယ်တိုင် ရွေးချယ်သော App တွင် ဖွင့်နိုင်ပြီး အင်တာနက်လိုနိုင်ပါသည်။",13,muted,false));
        LinearLayout images=card();images.addView(text("ပုံမှ စာသား ဘာသာပြန်ရန်",19,ink,true));images.addView(text("ကင်မရာ / ဓာတ်ပုံ → ပုံကို စစ်ပါ → OCR သို့မဟုတ် ဘာသာပြန် App ရွေးပါ။",14,muted,false));gap(images,8);
        LinearLayout picks=horizontal();columnButton(picks,button("📷 ကင်မရာ",false,this::capture));columnButton(picks,button("🖼 ဓာတ်ပုံများ",false,this::pickPhoto));images.addView(picks);
        imageInfo=text("ပုံ မရွေးရသေးပါ။ · No photo selected",14,muted,false);images.addView(imageInfo);
        previewImage=new ImageView(this);previewImage.setScaleType(ImageView.ScaleType.FIT_CENTER);previewImage.setAdjustViewBounds(true);previewImage.setVisibility(View.GONE);images.addView(previewImage,new LinearLayout.LayoutParams(-1,dp(155)));
        LinearLayout imageButtons=horizontal();shareImage=button("ပုံကို ဘာသာပြန်ရန်",true,this::confirmImageHandoff);shareImage.setEnabled(false);columnButton(imageButtons,shareImage);columnButton(imageButtons,button("ပုံဖယ်ရန်",false,this::clearImage));images.addView(imageButtons);
        images.addView(button("Google Translate / Lens Camera ကို ဖွင့်ရန်",false,this::openImageAppChoice));
        images.addView(text("ဓာတ်ပုံမှ စာဖတ်ခြင်း (OCR) ကို သင်ရွေးချယ်သည့် App က လုပ်ဆောင်ပါသည်။ Thakhin ထဲတွင် offline OCR မပါသေးပါ။ App က ပုံကို အင်တာနက်မှ ပို့နိုင်ပြီး သင်ရွေးထားသောပုံသာ ပေးပါမည်။ ကင်မရာပုံကို ယာယီ cache ထဲသာ ထားပြီး Gallery တွင် မသိမ်းပါ။",13,muted,false));
        source.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence t,int start,int count,int after){}public void onTextChanged(CharSequence t,int start,int before,int count){if(voice!=null)stopVoice();updateTranslation();}public void afterTextChanged(Editable e){}});
        target.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> a,View v,int p,long id){updateTranslation();}public void onNothingSelected(AdapterView<?> a){}});
        speechLanguage.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> a,View v,int p,long id){if(voice!=null)stopVoice();}public void onNothingSelected(AdapterView<?> a){}});
        updateTranslation();body.requestFocus();
        if(saved==null){String action=getIntent().getStringExtra("action");body.post(()->{if("camera".equals(action))capture();else if("photos".equals(action))pickPhoto();else if("voice".equals(action))startOrFinishVoice();});}
    }
    private Spinner spinner(){Spinner s=new Spinner(this);String[] names=new String[LiveTranslation.LANG_CODES.length];for(int i=0;i<names.length;i++)names[i]=LiveTranslation.menuName(i);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,names);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(adapter);s.setSaveEnabled(false);return s;}
    private String result(){return LiveTranslation.lookup(source.getText().toString(),target.getSelectedItemPosition());}
    private void updateTranslation(){if(source==null||target==null||translation==null)return;String out=result();translation.setText(out==null?(source.getText().length()==0?"ရိုက်ထည့်ပါ သို့မဟုတ် အသံဖြင့် ပြောပါ…":"အင်တာနက်မပါသော စာစုတွင် မတွေ့ပါ · အခြား ဘာသာပြန် App သုံးပါ"):out);if(out!=null&&myFont!=null&&out.matches("(?s).*[\\u1000-\\u109f].*"))translation.setTypeface(myFont);else translation.setTypeface(Typeface.DEFAULT);copy.setEnabled(out!=null);copy.setAlpha(out==null?.5f:1f);}
    private void copyResult(){String out=result();if(out==null)return;ClipboardManager clipboard=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);ClipData clip=ClipData.newPlainText("Translation",out);android.os.PersistableBundle extras=new android.os.PersistableBundle();extras.putBoolean("android.content.extra.IS_SENSITIVE",true);clip.getDescription().setExtras(extras);if(clipboard!=null){clipboard.setPrimaryClip(clip);say("Translation copied.");}}
    private void hideInput(){((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(source.getWindowToken(),0);source.clearFocus();body.requestFocus();}
    private void say(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void confirmTextHandoff(){
        stopVoice();String value=source.getText().toString();if(value.trim().isEmpty()){say("Type source text first.");return;}
        new AlertDialog.Builder(this).setTitle("အခြား App ဖြင့် ဘာသာပြန်ရန်").setMessage("မူရင်းစာသားကိုသာ သင်ရွေးချယ်သော App ထံ ပေးမည်။ App က အင်တာနက် သုံးနိုင်ပြီး အသုံးပြုမှု မှတ်တမ်း ထားနိုင်ပါသည်။ Thakhin က မပို့ပါ။")
          .setPositiveButton("Google Translate",(d,w)->sendText(value,true)).setNeutralButton("App ရွေးရန်",(d,w)->sendText(value,false)).setNegativeButton("မလုပ်တော့ပါ",null).show();
    }
    private void sendText(String value,boolean google){
        hideInput();Intent i=new Intent(Intent.ACTION_PROCESS_TEXT).setType("text/plain").putExtra(Intent.EXTRA_PROCESS_TEXT,value).putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY,true);
        if(google){if(start(i.setPackage(GOOGLE_TRANSLATE)))return;if(start(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,value).setPackage(GOOGLE_TRANSLATE)))return;say("Google Translate unavailable. Choose another app.");}
        else if(start(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,value),"Choose translation app")))return;
        else say("No compatible translation app.");
    }
    private boolean start(Intent i){try{startActivity(i);return true;}catch(RuntimeException e){return false;}}
    private void pickPhoto(){
        stopVoice();hideInput();Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try{startActivityForResult(i,PHOTO);}catch(ActivityNotFoundException e){say("Photo picker unavailable.");}
    }
    private void capture(){
        stopVoice();hideInput();
        if(capturePending!=null)TranslateCaptureProvider.remove(this,capturePending);
        try{
            capturePending=TranslateCaptureProvider.create(this);
            Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);i.putExtra(MediaStore.EXTRA_OUTPUT,capturePending);i.setClipData(ClipData.newRawUri("Camera output",capturePending));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            startActivityForResult(i,CAMERA);
        }catch(Exception e){if(capturePending!=null)TranslateCaptureProvider.remove(this,capturePending);capturePending=null;say("Camera unavailable.");}
    }
    @Override protected void onActivityResult(int request,int code,Intent data){
        super.onActivityResult(request,code,data);
        if(request==PHOTO&&code==RESULT_OK&&data!=null&&data.getData()!=null){Uri uri=data.getData();if(!"content".equals(uri.getScheme())){say("Unable to open photo.");return;}setImage(uri);}
        if(request==CAMERA&&capturePending!=null){Uri uri=capturePending;capturePending=null;
            revokeUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            if(code==RESULT_OK){try{File f=TranslateCaptureProvider.captureFile(this,uri);if(f.length()>0){setImage(uri);return;}}catch(IOException ignored){}}
            TranslateCaptureProvider.remove(this,uri);if(code==RESULT_OK)say("No camera image returned.");
        }
    }
    private void setImage(Uri uri){
        clearImage();selectedImage=uri;capturedImageShared=false;
        final long revision=++imageGeneration;imageInfo.setText("ပုံ ရွေးပြီးပါပြီ · မျှဝေမီ စစ်ကြည့်ပါ");shareImage.setEnabled(true);previewImage.setVisibility(View.VISIBLE);
        // Decode only a bounded preview; keep source URI untouched.
        new Thread(()->{
            Bitmap thumbnail=null;
            try{
                BitmapFactory.Options opt=new BitmapFactory.Options();opt.inJustDecodeBounds=true;
                try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opt);}
                int sample=1;while(opt.outWidth/sample>1600||opt.outHeight/sample>1600)sample*=2;
                opt.inJustDecodeBounds=false;opt.inSampleSize=sample;
                try(InputStream in=getContentResolver().openInputStream(uri)){thumbnail=BitmapFactory.decodeStream(in,null,opt);}
            }catch(Exception|OutOfMemoryError ignored){}
            final Bitmap ready=thumbnail;runOnUiThread(()->{if(isFinishing()||isDestroyed()||revision!=imageGeneration){if(ready!=null)ready.recycle();return;}if(ready==null){imageInfo.setText("ပုံအကြမ်း ပြ၍မရပါ · ဘာသာပြန် App ရွေးနိုင်ပါသည်");previewImage.setVisibility(View.GONE);}else previewImage.setImageBitmap(ready);});
        },"translate-preview").start();
    }
    private void clearImage(){
        ++imageGeneration;if(selectedImage!=null&&TranslateCaptureProvider.ours(this,selectedImage))TranslateCaptureProvider.remove(this,selectedImage);
        selectedImage=null;capturedImageShared=false;
        if(previewImage!=null){previewImage.setImageDrawable(null);previewImage.setVisibility(View.GONE);}
        if(imageInfo!=null)imageInfo.setText("ပုံ မရွေးရသေးပါ။ · No photo selected");if(shareImage!=null)shareImage.setEnabled(false);
    }
    private void confirmImageHandoff(){
        stopVoice();Uri uri=selectedImage;if(uri==null)return;
        new AlertDialog.Builder(this).setTitle("ရွေးထားသောပုံ ဘာသာပြန်ရန်").setMessage("သင်ရွေးချယ်သော App သို့ ရွေးထားသောပုံသာ ပေးမည်။ App က OCR / ဘာသာပြန်၍ အင်တာနက်သို့ ပို့နိုင်ပါသည်။ ယုံကြည်ရသော App ရွေးပါ။")
          .setPositiveButton("Google Translate",(d,w)->sendImage(uri,GOOGLE_TRANSLATE)).setNeutralButton("App ရွေးရန်",(d,w)->sendImage(uri,null)).setNegativeButton("မလုပ်တော့ပါ",null).show();
    }
    private void sendImage(Uri uri,String pkg){
        if(!uri.equals(selectedImage))return;hideInput();
        String mime;try{mime=getContentResolver().getType(uri);}catch(RuntimeException e){mime=null;}if(mime==null||!mime.startsWith("image/"))mime="image/*";
        Intent send=new Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);send.setClipData(ClipData.newRawUri("Selected image",uri));
        boolean launched=pkg==null?start(Intent.createChooser(send,"Choose OCR or translation app")):start(send.setPackage(pkg));
        if(launched){if(TranslateCaptureProvider.ours(this,uri)){capturedImageShared=true;final Context app=getApplicationContext();new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->TranslateCaptureProvider.remove(app,uri),30*60*1000L);}return;}
        if(pkg!=null){say("This app did not accept image sharing. Try Choose app, or open its Camera / All images.");return;}
        say("No compatible image translation app found.");
    }
    private void openImageAppChoice(){
        stopVoice();hideInput();
        new AlertDialog.Builder(this).setTitle("ပုံဘာသာပြန် App ဖွင့်ရန်").setMessage("ရွေးထားသောပုံကို မပို့ဘဲ App ကို ဖွင့်ပေးမည်။ App ထဲရှိ Camera သို့မဟုတ် Screenshots / All images ကို ရွေးပါ။")
          .setPositiveButton("Google Translate",(d,w)->launchPackage(GOOGLE_TRANSLATE)).setNeutralButton("Google Lens",(d,w)->{if(!launchPackage(GOOGLE_LENS))launchPackage(GOOGLE_APP);}).setNegativeButton("မလုပ်တော့ပါ",null).show();
    }
    private boolean launchPackage(String pkg){Intent i=getPackageManager().getLaunchIntentForPackage(pkg);if(i!=null&&start(i)){say("Select Camera / Lens and choose Translate.");return true;}say("App unavailable. Install or open a compatible translation app.");return false;}
    @Override protected void onResume(){super.onResume();resumed=true;if(startVoiceAfterResume){startVoiceAfterResume=false;startSpeech();}}
    @Override protected void onPause(){resumed=false;stopVoice();super.onPause();}
    @Override protected void onSaveInstanceState(Bundle b){if(capturePending!=null)b.putString("pending_capture",capturePending.toString());super.onSaveInstanceState(b);}
    @Override protected void onDestroy(){
        stopVoice();handler.removeCallbacksAndMessages(null);imageGeneration++;
        if(selectedImage!=null&&TranslateCaptureProvider.ours(this,selectedImage)&&!capturedImageShared)TranslateCaptureProvider.remove(this,selectedImage);
        if(capturePending!=null&&isFinishing())TranslateCaptureProvider.remove(this,capturePending);
        super.onDestroy();
    }
    private void startOrFinishVoice(){
        if(voice!=null){voice.finish();return;}
        if(!resumed)return;
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestVoiceOnPermission=true;requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},MIC);return;}
        startSpeech();
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] grants){
        super.onRequestPermissionsResult(request,permissions,grants);if(request==MIC&&requestVoiceOnPermission){requestVoiceOnPermission=false;if(grants.length>0&&grants[0]==PackageManager.PERMISSION_GRANTED){if(resumed)startSpeech();else startVoiceAfterResume=true;}else say("Microphone permission required.");}
    }
    private void startSpeech(){
        if(!resumed||voice!=null)return;if(!SpeechRecognizer.isRecognitionAvailable(this)){say("Android speech service unavailable.");return;}
        hideInput();try{
            recognizer=SpeechRecognizer.createSpeechRecognizer(this);voice=new Voice();recognizer.setRecognitionListener(voice);
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
              .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true).putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1)
              .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,getSharedPreferences("appearance",MODE_PRIVATE).getBoolean("offlineVoice",false))
              .putExtra(RecognizerIntent.EXTRA_LANGUAGE,SPEECH_CODES[speechLanguage.getSelectedItemPosition()]);
            recognizer.startListening(i);mic.setText("နားထောင်နေသည် · Finish");status.setText("နားထောင်နေသည်…");
        }catch(RuntimeException e){stopVoice();say("Speech service unavailable.");}
    }
    private void stopVoice(){
        SpeechRecognizer r=recognizer;recognizer=null;Voice v=voice;voice=null;
        if(v!=null){v.transcript.cancel();handler.removeCallbacks(v.deadline);if(status!=null)status.setText("အသံဖြင့် စာရေးခြင်းသည် Android စနစ်၏ အသံဝန်ဆောင်မှုကို သုံးပါသည်။");}
        if(r!=null){try{r.cancel();}catch(RuntimeException ignored){}try{r.destroy();}catch(RuntimeException ignored){}}
        if(mic!=null)mic.setText("အသံ · Voice");
    }
    private final class Voice implements RecognitionListener{
        final DictationTranscript transcript=new DictationTranscript();boolean finishing=false;
        final Runnable deadline=()->{if(valid()){stopVoice();say("No final speech result. Try again.");}};
        boolean valid(){return resumed&&voice==this;}
        void processing(){if(!valid())return;finishing=true;mic.setText("စကားသံကို စစ်နေသည်…");handler.removeCallbacks(deadline);handler.postDelayed(deadline,12000);}
        void finish(){if(!valid()||finishing)return;processing();try{recognizer.stopListening();}catch(RuntimeException e){stopVoice();say("Speech service unavailable.");}}
        ArrayList<String> results(Bundle b){return b==null?null:b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);}
        @Override public void onReadyForSpeech(Bundle b){}
        @Override public void onBeginningOfSpeech(){}
        @Override public void onRmsChanged(float n){}
        @Override public void onBufferReceived(byte[] b){}
        @Override public void onEndOfSpeech(){processing();}
        @Override public void onPartialResults(Bundle b){if(valid()){transcript.update(results(b));status.setText("အသံ: "+transcript.preview());}}
        @Override public void onEvent(int t,Bundle b){}
        @Override public void onResults(Bundle b){if(!valid())return;String t=transcript.finish(results(b)).trim();stopVoice();if(t.isEmpty()){say("No speech recognized.");return;}int length=source.getText().length();if(length>0&&!Character.isWhitespace(source.getText().charAt(length-1)))source.append(" ");source.append(t);status.setText("အသံမှ စာသားရပါပြီ · ပြင်ဆင်နိုင်ပါသည်။");}
        @Override public void onError(int code){if(!valid())return;stopVoice();if(code==SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED||code==SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE)say("Speech language unsupported by your provider.");else say("Speech recognition unavailable. Check mic or speech settings.");}
    }
}
