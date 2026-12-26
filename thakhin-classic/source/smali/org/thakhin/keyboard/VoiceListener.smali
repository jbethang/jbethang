.class public Lorg/thakhin/keyboard/VoiceListener;
.super Ljava/lang/Object;
.implements Landroid/speech/RecognitionListener;
.field private owner:Lorg/thakhin/keyboard/KeyboardService;
.method public constructor <init>(Lorg/thakhin/keyboard/KeyboardService;)V
 .locals 0
 invoke-direct {p0},Ljava/lang/Object;-><init>()V
 iput-object p1,p0,Lorg/thakhin/keyboard/VoiceListener;->owner:Lorg/thakhin/keyboard/KeyboardService;
 return-void
.end method
.method public onReadyForSpeech(Landroid/os/Bundle;)V
 .locals 0
 return-void
.end method
.method public onBeginningOfSpeech()V
 .locals 0
 return-void
.end method
.method public onRmsChanged(F)V
 .locals 0
 return-void
.end method
.method public onBufferReceived([B)V
 .locals 0
 return-void
.end method
.method public onEndOfSpeech()V
 .locals 0
 return-void
.end method
.method public onPartialResults(Landroid/os/Bundle;)V
 .locals 0
 return-void
.end method
.method public onEvent(ILandroid/os/Bundle;)V
 .locals 0
 return-void
.end method
.method public onError(I)V
 .locals 2
 iget-object v0,p0,Lorg/thakhin/keyboard/VoiceListener;->owner:Lorg/thakhin/keyboard/KeyboardService;
 invoke-virtual {v0,p0},Lorg/thakhin/keyboard/KeyboardService;->isCurrentVoiceListener(Lorg/thakhin/keyboard/VoiceListener;)Z
 move-result v1
 if-eqz v1,:old
 invoke-virtual {v0,p1},Lorg/thakhin/keyboard/KeyboardService;->voiceFailure(I)V
 :old
 return-void
.end method
.method public onResults(Landroid/os/Bundle;)V
 .locals 3
 iget-object v0,p0,Lorg/thakhin/keyboard/VoiceListener;->owner:Lorg/thakhin/keyboard/KeyboardService;
 invoke-virtual {v0,p0},Lorg/thakhin/keyboard/KeyboardService;->isCurrentVoiceListener(Lorg/thakhin/keyboard/VoiceListener;)Z
 move-result v1
 if-eqz v1,:old
 if-eqz p1,:fail
 const-string v1,"results_recognition"
 invoke-virtual {p1,v1},Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;
 move-result-object v1
 if-eqz v1,:fail
 invoke-virtual {v1},Ljava/util/ArrayList;->isEmpty()Z
 move-result v2
 if-nez v2,:fail
 const/4 v2,0x0
 invoke-virtual {v1,v2},Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
 move-result-object v1
 check-cast v1,Ljava/lang/String;
 invoke-virtual {v0,v1},Lorg/thakhin/keyboard/KeyboardService;->voiceResult(Ljava/lang/String;)V
 return-void
 :fail
 invoke-virtual {v0},Lorg/thakhin/keyboard/KeyboardService;->voiceError()V
 :old
 return-void
.end method
