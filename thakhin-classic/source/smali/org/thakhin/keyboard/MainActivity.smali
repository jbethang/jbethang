.class public Lorg/thakhin/keyboard/MainActivity;
.super Landroid/app/Activity;
.implements Landroid/speech/tts/TextToSpeech$OnInitListener;
.field private web:Landroid/webkit/WebView;
.field private tts:Landroid/speech/tts/TextToSpeech;
.field private pending:Ljava/lang/String;

.method public constructor <init>()V
 .locals 0
 invoke-direct {p0}, Landroid/app/Activity;-><init>()V
 return-void
.end method

.method public onCreate(Landroid/os/Bundle;)V
 .locals 4
 invoke-super {p0,p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
 new-instance v0,Landroid/webkit/WebView;
 invoke-direct {v0,p0},Landroid/webkit/WebView;-><init>(Landroid/content/Context;)V
 iput-object v0,p0,Lorg/thakhin/keyboard/MainActivity;->web:Landroid/webkit/WebView;
 invoke-virtual {v0}, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;
 move-result-object v1
 const/4 v2,0x1
 invoke-virtual {v1,v2},Landroid/webkit/WebSettings;->setJavaScriptEnabled(Z)V
 invoke-virtual {v1,v2},Landroid/webkit/WebSettings;->setDomStorageEnabled(Z)V
 invoke-virtual {v1,v2},Landroid/webkit/WebSettings;->setBlockNetworkLoads(Z)V
 const/4 v2,0x0
 invoke-virtual {v1,v2},Landroid/webkit/WebSettings;->setAllowFileAccess(Z)V
 invoke-virtual {v1,v2},Landroid/webkit/WebSettings;->setAllowContentAccess(Z)V
 invoke-virtual {v1,v2},Landroid/webkit/WebSettings;->setAllowFileAccessFromFileURLs(Z)V
 invoke-virtual {v1,v2},Landroid/webkit/WebSettings;->setAllowUniversalAccessFromFileURLs(Z)V
 new-instance v1,Lorg/thakhin/keyboard/LocalClient;
 invoke-direct {v1},Lorg/thakhin/keyboard/LocalClient;-><init>()V
 invoke-virtual {v0,v1}, Landroid/webkit/WebView;->setWebViewClient(Landroid/webkit/WebViewClient;)V
 new-instance v1,Landroid/webkit/WebChromeClient;
 invoke-direct {v1},Landroid/webkit/WebChromeClient;-><init>()V
 invoke-virtual {v0,v1},Landroid/webkit/WebView;->setWebChromeClient(Landroid/webkit/WebChromeClient;)V
 new-instance v1,Lorg/thakhin/keyboard/Bridge;
 invoke-direct {v1,p0},Lorg/thakhin/keyboard/Bridge;-><init>(Lorg/thakhin/keyboard/MainActivity;)V
 const-string v2,"ThakhinAndroid"
 invoke-virtual {v0,v1,v2},Landroid/webkit/WebView;->addJavascriptInterface(Ljava/lang/Object;Ljava/lang/String;)V
 invoke-virtual {p0,v0}, Landroid/app/Activity;->setContentView(Landroid/view/View;)V
 const-string v1,"file:///android_asset/index.html"
 invoke-virtual {v0,v1}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V
 new-instance v0,Landroid/speech/tts/TextToSpeech;
 invoke-direct {v0,p0,p0},Landroid/speech/tts/TextToSpeech;-><init>(Landroid/content/Context;Landroid/speech/tts/TextToSpeech$OnInitListener;)V
 iput-object v0,p0,Lorg/thakhin/keyboard/MainActivity;->tts:Landroid/speech/tts/TextToSpeech;
 invoke-virtual {p0},Landroid/app/Activity;->getIntent()Landroid/content/Intent;
 move-result-object v0
 const-string v1,"request_mic"
 const/4 v2,0x0
 invoke-virtual {v0,v1,v2},Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z
 move-result v0
 if-eqz v0,:setup_done
 const/16 v0,0x9
 const-string v1,""
 invoke-virtual {p0,v0,v1,v1},Lorg/thakhin/keyboard/MainActivity;->perform(ILjava/lang/String;Ljava/lang/String;)V
 :setup_done
 return-void
.end method

.method public onInit(I)V
 .locals 0
 return-void
.end method

.method public emit(Ljava/lang/String;Ljava/lang/String;)V
 .locals 3
 new-instance v0,Ljava/lang/StringBuilder;
 invoke-direct {v0},Ljava/lang/StringBuilder;-><init>()V
 const-string v1,"window."
 invoke-virtual {v0,v1},Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
 invoke-virtual {v0,p1},Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
 const-string v1,"("
 invoke-virtual {v0,v1},Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
 invoke-static {p2},Lorg/json/JSONObject;->quote(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v1
 invoke-virtual {v0,v1},Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
 const-string v1,")"
 invoke-virtual {v0,v1},Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
 invoke-virtual {v0},Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
 move-result-object v0
 iget-object v1,p0,Lorg/thakhin/keyboard/MainActivity;->web:Landroid/webkit/WebView;
 const/4 v2,0x0
 invoke-virtual {v1,v0,v2},Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
 return-void
.end method

.method public message(Ljava/lang/String;)V
 .locals 1
 const-string v0,"thakhinStatus"
 invoke-virtual {p0,v0,p1},Lorg/thakhin/keyboard/MainActivity;->emit(Ljava/lang/String;Ljava/lang/String;)V
 return-void
.end method

.method public perform(ILjava/lang/String;Ljava/lang/String;)V
 .locals 5
 :try_start
 packed-switch p1,:switch
 return-void
 :copy
 const-string v0,"clipboard"
 invoke-virtual {p0,v0},Landroid/app/Activity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
 move-result-object v0
 check-cast v0,Landroid/content/ClipboardManager;
 const-string v1,"Thakhin text"
 invoke-static {v1,p2},Landroid/content/ClipData;->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;
 move-result-object v1
 invoke-virtual {v0,v1},Landroid/content/ClipboardManager;->setPrimaryClip(Landroid/content/ClipData;)V
 return-void
 :voice
 new-instance v0,Landroid/content/Intent;
 const-string v1,"android.speech.action.RECOGNIZE_SPEECH"
 invoke-direct {v0,v1},Landroid/content/Intent;-><init>(Ljava/lang/String;)V
 const-string v1,"android.speech.extra.LANGUAGE_MODEL"
 const-string v2,"free_form"
 invoke-virtual {v0,v1,v2},Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
 const-string v1,"android.speech.extra.LANGUAGE"
 invoke-virtual {v0,v1,p2},Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
 const-string v1,"appearance"
 const/4 v2,0x0
 invoke-virtual {p0,v1,v2},Landroid/app/Activity;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
 move-result-object v1
 const-string v3,"offlineVoice"
 invoke-interface {v1,v3,v2},Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
 move-result v2
 const-string v1,"android.speech.extra.PREFER_OFFLINE"
 invoke-virtual {v0,v1,v2},Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;
 const/16 v1,0x41
 invoke-virtual {p0,v0,v1},Landroid/app/Activity;->startActivityForResult(Landroid/content/Intent;I)V
 return-void
 :save
 iput-object p2,p0,Lorg/thakhin/keyboard/MainActivity;->pending:Ljava/lang/String;
 new-instance v0,Landroid/content/Intent;
 const-string v1,"android.intent.action.CREATE_DOCUMENT"
 invoke-direct {v0,v1},Landroid/content/Intent;-><init>(Ljava/lang/String;)V
 const-string v1,"android.intent.category.OPENABLE"
 invoke-virtual {v0,v1},Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;
 const-string v1,"text/plain"
 invoke-virtual {v0,v1},Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;
 const-string v1,"android.intent.extra.TITLE"
 const-string v2,"thakhin-text.txt"
 invoke-virtual {v0,v1,v2},Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
 const/16 v1,0x42
 invoke-virtual {p0,v0,v1},Landroid/app/Activity;->startActivityForResult(Landroid/content/Intent;I)V
 return-void
 :speak
 iget-object v0,p0,Lorg/thakhin/keyboard/MainActivity;->tts:Landroid/speech/tts/TextToSpeech;
 if-eqz v0,:no_voice
 invoke-static {p3},Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;
 move-result-object v1
 invoke-virtual {v0,v1},Landroid/speech/tts/TextToSpeech;->setLanguage(Ljava/util/Locale;)I
 move-result v1
 if-ltz v1,:no_voice
 const/4 v1,0x0
 const/4 v2,0x0
 const-string v3,"thakhin-read"
 invoke-virtual {v0,p2,v1,v2,v3},Landroid/speech/tts/TextToSpeech;->speak(Ljava/lang/CharSequence;ILandroid/os/Bundle;Ljava/lang/String;)I
 move-result v1
 if-ltz v1,:no_voice
 return-void
 :no_voice
 const-string v0,"No installed voice for this language."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/MainActivity;->message(Ljava/lang/String;)V
 return-void
 :stop
 iget-object v0,p0,Lorg/thakhin/keyboard/MainActivity;->tts:Landroid/speech/tts/TextToSpeech;
 if-eqz v0,:done
 invoke-virtual {v0},Landroid/speech/tts/TextToSpeech;->stop()I
 :done
 return-void
 :enable
 new-instance v0,Landroid/content/Intent;
 const-string v1,"android.settings.INPUT_METHOD_SETTINGS"
 invoke-direct {v0,v1},Landroid/content/Intent;-><init>(Ljava/lang/String;)V
 invoke-virtual {p0,v0},Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
 return-void
 :picker
 const-string v0,"input_method"
 invoke-virtual {p0,v0},Landroid/app/Activity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
 move-result-object v0
 check-cast v0,Landroid/view/inputmethod/InputMethodManager;
 invoke-virtual {v0},Landroid/view/inputmethod/InputMethodManager;->showInputMethodPicker()V
 return-void
 :mic
 const/4 v0,0x1
 new-array v0,v0,[Ljava/lang/String;
 const/4 v1,0x0
 const-string v2,"android.permission.RECORD_AUDIO"
 aput-object v2,v0,v1
 const/16 v1,0x43
 invoke-virtual {p0,v0,v1},Landroid/app/Activity;->requestPermissions([Ljava/lang/String;I)V
 return-void
 :theme
 const/4 v0,0x0
 const-string v1,"midnight"
 invoke-virtual {v1,p2},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:theme_jade
 const/4 v0,0x4
 goto :save_theme
 :theme_jade
 const-string v1,"jade"
 invoke-virtual {v1,p2},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:theme_paper
 const/4 v0,0x3
 goto :save_theme
 :theme_paper
 const-string v1,"paper"
 invoke-virtual {v1,p2},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:theme_royal
 const/4 v0,0x1
 goto :save_theme
 :theme_royal
 const-string v1,"royal"
 invoke-virtual {v1,p2},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:theme_rose
 const/4 v0,0x5
 goto :save_theme
 :theme_rose
 const-string v1,"rose"
 invoke-virtual {v1,p2},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:save_theme
 const/4 v0,0x6
 :save_theme
 const-string v1,"appearance"
 const/4 v2,0x0
 invoke-virtual {p0,v1,v2},Landroid/app/Activity;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
 move-result-object v1
 invoke-interface {v1},Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;
 move-result-object v1
 const-string v2,"theme"
 invoke-interface {v1,v2,v0},Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;
 move-result-object v1
 invoke-interface {v1},Landroid/content/SharedPreferences$Editor;->apply()V
 const-string v0,"Theme applied to Android keyboard"
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/MainActivity;->message(Ljava/lang/String;)V
 return-void
 :offline_voice
 const-string v0,"appearance"
 const/4 v1,0x0
 invoke-virtual {p0,v0,v1},Landroid/app/Activity;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
 move-result-object v0
 invoke-interface {v0},Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;
 move-result-object v0
 const-string v1,"yes"
 invoke-virtual {v1,p2},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 const-string v2,"offlineVoice"
 invoke-interface {v0,v2,v1},Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;
 move-result-object v0
 invoke-interface {v0},Landroid/content/SharedPreferences$Editor;->apply()V
 const-string v0,"Voice preference saved"
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/MainActivity;->message(Ljava/lang/String;)V
 return-void
 :translate
 invoke-static {p2},Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
 move-result-object v0
 invoke-virtual {v0},Landroid/net/Uri;->getScheme()Ljava/lang/String;
 move-result-object v1
 const-string v2,"https"
 invoke-virtual {v2,v1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:done
 invoke-virtual {v0},Landroid/net/Uri;->getHost()Ljava/lang/String;
 move-result-object v1
 const-string v2,"translate.google.com"
 invoke-virtual {v2,v1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:done
 new-instance v1,Landroid/content/Intent;
 const-string v2,"android.intent.action.VIEW"
 invoke-direct {v1,v2,v0},Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V
 invoke-virtual {p0,v1},Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
 :try_end
 return-void
 .catch Ljava/lang/Exception; {:try_start .. :try_end} :failed
 :failed
 move-exception v0
 const-string v0,"Device service unavailable. Try your system keyboard or browser."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/MainActivity;->message(Ljava/lang/String;)V
 return-void
 :switch
 .packed-switch 0x1
  :copy
  :voice
  :save
  :speak
  :stop
  :translate
  :enable
  :picker
  :mic
  :theme
  :offline_voice
 .end packed-switch
.end method

.method protected onActivityResult(IILandroid/content/Intent;)V
 .locals 5
 invoke-super {p0,p1,p2,p3},Landroid/app/Activity;->onActivityResult(IILandroid/content/Intent;)V
 const/4 v0,-0x1
 if-ne p2,v0,:cancel
 if-eqz p3,:cancel
 :try_start
 const/16 v0,0x41
 if-ne p1,v0,:save_result
 const-string v0,"android.speech.extra.RESULTS"
 invoke-virtual {p3,v0},Landroid/content/Intent;->getStringArrayListExtra(Ljava/lang/String;)Ljava/util/ArrayList;
 move-result-object v0
 if-eqz v0,:cancel
 invoke-virtual {v0},Ljava/util/ArrayList;->isEmpty()Z
 move-result v1
 if-nez v1,:cancel
 const/4 v1,0x0
 invoke-virtual {v0,v1},Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
 move-result-object v0
 check-cast v0,Ljava/lang/String;
 const-string v1,"thakhinVoiceResult"
 invoke-virtual {p0,v1,v0},Lorg/thakhin/keyboard/MainActivity;->emit(Ljava/lang/String;Ljava/lang/String;)V
 return-void
 :save_result
 const/16 v0,0x42
 if-ne p1,v0,:cancel
 invoke-virtual {p3},Landroid/content/Intent;->getData()Landroid/net/Uri;
 move-result-object v0
 invoke-virtual {p0},Landroid/app/Activity;->getContentResolver()Landroid/content/ContentResolver;
 move-result-object v1
 invoke-virtual {v1,v0},Landroid/content/ContentResolver;->openOutputStream(Landroid/net/Uri;)Ljava/io/OutputStream;
 move-result-object v0
 if-eqz v0,:cancel
 iget-object v1,p0,Lorg/thakhin/keyboard/MainActivity;->pending:Ljava/lang/String;
 if-eqz v1,:close
 const-string v2,"UTF-8"
 invoke-virtual {v1,v2},Ljava/lang/String;->getBytes(Ljava/lang/String;)[B
 move-result-object v1
 invoke-virtual {v0,v1},Ljava/io/OutputStream;->write([B)V
 :close
 invoke-virtual {v0},Ljava/io/OutputStream;->close()V
 const/4 v0,0x0
 iput-object v0,p0,Lorg/thakhin/keyboard/MainActivity;->pending:Ljava/lang/String;
 const-string v0,"Text file saved."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/MainActivity;->message(Ljava/lang/String;)V
 :try_end
 return-void
 .catch Ljava/lang/Exception; {:try_start .. :try_end} :failed
 :failed
 move-exception v0
 const-string v0,"Could not complete device action."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/MainActivity;->message(Ljava/lang/String;)V
 return-void
 :cancel
 const/4 v0,0x0
 iput-object v0,p0,Lorg/thakhin/keyboard/MainActivity;->pending:Ljava/lang/String;
 const-string v0,"No result returned."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/MainActivity;->message(Ljava/lang/String;)V
 return-void
.end method

.method protected onDestroy()V
 .locals 1
 iget-object v0,p0,Lorg/thakhin/keyboard/MainActivity;->tts:Landroid/speech/tts/TextToSpeech;
 if-eqz v0,:done
 invoke-virtual {v0},Landroid/speech/tts/TextToSpeech;->shutdown()V
 :done
 invoke-super {p0},Landroid/app/Activity;->onDestroy()V
 return-void
.end method
