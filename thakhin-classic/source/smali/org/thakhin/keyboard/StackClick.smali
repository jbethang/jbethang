.class public Lorg/thakhin/keyboard/StackClick;
.super Ljava/lang/Object;
.implements Landroid/view/View$OnLongClickListener;
.field private service:Lorg/thakhin/keyboard/KeyboardService;
.field private key:Ljava/lang/String;
.method public constructor <init>(Lorg/thakhin/keyboard/KeyboardService;Ljava/lang/String;)V
 .locals 0
 invoke-direct {p0},Ljava/lang/Object;-><init>()V
 iput-object p1,p0,Lorg/thakhin/keyboard/StackClick;->service:Lorg/thakhin/keyboard/KeyboardService;
 iput-object p2,p0,Lorg/thakhin/keyboard/StackClick;->key:Ljava/lang/String;
 return-void
.end method
.method public onLongClick(Landroid/view/View;)Z
 .locals 2
 iget-object v0,p0,Lorg/thakhin/keyboard/StackClick;->service:Lorg/thakhin/keyboard/KeyboardService;
 iget-object v1,p0,Lorg/thakhin/keyboard/StackClick;->key:Ljava/lang/String;
 invoke-virtual {v0,v1},Lorg/thakhin/keyboard/KeyboardService;->stack(Ljava/lang/String;)Z
 move-result v0
 return v0
.end method
