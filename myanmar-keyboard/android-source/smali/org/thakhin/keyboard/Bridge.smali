.class public Lorg/thakhin/keyboard/Bridge;
.super Ljava/lang/Object;
.field private owner:Lorg/thakhin/keyboard/MainActivity;
.method public constructor <init>(Lorg/thakhin/keyboard/MainActivity;)V
 .locals 0
 invoke-direct {p0},Ljava/lang/Object;-><init>()V
 iput-object p1,p0,Lorg/thakhin/keyboard/Bridge;->owner:Lorg/thakhin/keyboard/MainActivity;
 return-void
.end method
.method private dispatch(ILjava/lang/String;Ljava/lang/String;)V
 .locals 2
 iget-object v0,p0,Lorg/thakhin/keyboard/Bridge;->owner:Lorg/thakhin/keyboard/MainActivity;
 new-instance v1,Lorg/thakhin/keyboard/Action;
 invoke-direct {v1,v0,p1,p2,p3},Lorg/thakhin/keyboard/Action;-><init>(Lorg/thakhin/keyboard/MainActivity;ILjava/lang/String;Ljava/lang/String;)V
 invoke-virtual {v0,v1},Landroid/app/Activity;->runOnUiThread(Ljava/lang/Runnable;)V
 return-void
.end method
.method public copy(Ljava/lang/String;)V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/4 v0,0x1
 const-string v1,""
 const-string v2,""
 move-object v1,p1
 invoke-direct {p0,v0,v1,v2},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
.method public voice(Ljava/lang/String;)V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/4 v0,0x2
 const-string v1,""
 const-string v2,""
 move-object v1,p1
 invoke-direct {p0,v0,v1,v2},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
.method public save(Ljava/lang/String;)V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/4 v0,0x3
 const-string v1,""
 const-string v2,""
 move-object v1,p1
 invoke-direct {p0,v0,v1,v2},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
.method public speak(Ljava/lang/String;Ljava/lang/String;)V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/4 v0,0x4
 const-string v1,""
 const-string v2,""
 move-object v1,p1
 move-object v2,p2
 invoke-direct {p0,v0,v1,v2},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
.method public stop()V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/4 v0,0x5
 const-string v1,""
 const-string v2,""
 invoke-direct {p0,v0,v1,v2},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
.method public openTranslate(Ljava/lang/String;)V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/4 v0,0x6
 const-string v1,""
 const-string v2,""
 move-object v1,p1
 invoke-direct {p0,v0,v1,v2},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
.method public enableKeyboard()V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/16 v0,7
 const-string v1,""
 const-string v2,""
 invoke-direct {p0,v0,v1,v2},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
.method public chooseKeyboard()V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/16 v0,8
 const-string v1,""
 const-string v2,""
 invoke-direct {p0,v0,v1,v2},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
.method public micPermission()V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/16 v0,9
 const-string v1,""
 const-string v2,""
 invoke-direct {p0,v0,v1,v2},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method

.method public setTheme(Ljava/lang/String;)V
 .locals 3
 .annotation runtime Landroid/webkit/JavascriptInterface;
 .end annotation
 const/16 v0,0xa
 const-string v1,""
 invoke-direct {p0,v0,p1,v1},Lorg/thakhin/keyboard/Bridge;->dispatch(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
