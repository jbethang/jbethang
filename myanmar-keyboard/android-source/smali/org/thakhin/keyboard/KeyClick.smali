.class public Lorg/thakhin/keyboard/KeyClick;
.super Ljava/lang/Object;
.implements Landroid/view/View$OnClickListener;
.field private service:Lorg/thakhin/keyboard/KeyboardService;
.field private key:Ljava/lang/String;
.method public constructor <init>(Lorg/thakhin/keyboard/KeyboardService;Ljava/lang/String;)V
 .locals 0
 invoke-direct {p0},Ljava/lang/Object;-><init>()V
 iput-object p1,p0,Lorg/thakhin/keyboard/KeyClick;->service:Lorg/thakhin/keyboard/KeyboardService;
 iput-object p2,p0,Lorg/thakhin/keyboard/KeyClick;->key:Ljava/lang/String;
 return-void
.end method
.method public onClick(Landroid/view/View;)V
 .locals 2
 iget-object v0,p0,Lorg/thakhin/keyboard/KeyClick;->service:Lorg/thakhin/keyboard/KeyboardService;
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyClick;->key:Ljava/lang/String;
 invoke-virtual {v0,v1},Lorg/thakhin/keyboard/KeyboardService;->handle(Ljava/lang/String;)V
 return-void
.end method
