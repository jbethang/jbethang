.class public Lorg/thakhin/keyboard/Action;
.super Ljava/lang/Object;
.implements Ljava/lang/Runnable;
.field private a:Lorg/thakhin/keyboard/MainActivity;
.field private id:I
.field private one:Ljava/lang/String;
.field private two:Ljava/lang/String;
.method public constructor <init>(Lorg/thakhin/keyboard/MainActivity;ILjava/lang/String;Ljava/lang/String;)V
 .locals 0
 invoke-direct {p0},Ljava/lang/Object;-><init>()V
 iput-object p1,p0,Lorg/thakhin/keyboard/Action;->a:Lorg/thakhin/keyboard/MainActivity;
 iput p2,p0,Lorg/thakhin/keyboard/Action;->id:I
 iput-object p3,p0,Lorg/thakhin/keyboard/Action;->one:Ljava/lang/String;
 iput-object p4,p0,Lorg/thakhin/keyboard/Action;->two:Ljava/lang/String;
 return-void
.end method
.method public run()V
 .locals 4
 iget-object v0,p0,Lorg/thakhin/keyboard/Action;->a:Lorg/thakhin/keyboard/MainActivity;
 iget v1,p0,Lorg/thakhin/keyboard/Action;->id:I
 iget-object v2,p0,Lorg/thakhin/keyboard/Action;->one:Ljava/lang/String;
 iget-object v3,p0,Lorg/thakhin/keyboard/Action;->two:Ljava/lang/String;
 invoke-virtual {v0,v1,v2,v3},Lorg/thakhin/keyboard/MainActivity;->perform(ILjava/lang/String;Ljava/lang/String;)V
 return-void
.end method
