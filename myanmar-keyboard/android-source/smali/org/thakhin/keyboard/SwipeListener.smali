.class public Lorg/thakhin/keyboard/SwipeListener;
.super Ljava/lang/Object;
.implements Landroid/view/View$OnTouchListener;
.field private owner:Lorg/thakhin/keyboard/KeyboardService;
.field private initial:Ljava/lang/String;
.field private last:Ljava/lang/String;
.field private path:Ljava/lang/StringBuilder;
.field private moved:Z
.method public constructor <init>(Lorg/thakhin/keyboard/KeyboardService;Ljava/lang/String;)V
 .locals 0
 invoke-direct {p0},Ljava/lang/Object;-><init>()V
 iput-object p1,p0,Lorg/thakhin/keyboard/SwipeListener;->owner:Lorg/thakhin/keyboard/KeyboardService;
 iput-object p2,p0,Lorg/thakhin/keyboard/SwipeListener;->initial:Ljava/lang/String;
 return-void
.end method
.method public onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
 .locals 6
 iget-object v0,p0,Lorg/thakhin/keyboard/SwipeListener;->owner:Lorg/thakhin/keyboard/KeyboardService;
 invoke-virtual {v0},Lorg/thakhin/keyboard/KeyboardService;->shortcutAllowed()Z
 move-result v1
 if-eqz v1,:no
 iget-object v1,p0,Lorg/thakhin/keyboard/SwipeListener;->initial:Ljava/lang/String;
 const-string v2,"[A-Za-z]"
 invoke-virtual {v1,v2},Ljava/lang/String;->matches(Ljava/lang/String;)Z
 move-result v2
 if-eqz v2,:no
 invoke-virtual {p2},Landroid/view/MotionEvent;->getActionMasked()I
 move-result v2
 if-nez v2,:move
 new-instance v3,Ljava/lang/StringBuilder;
 invoke-direct {v3},Ljava/lang/StringBuilder;-><init>()V
 invoke-virtual {v3,v1},Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
 iput-object v3,p0,Lorg/thakhin/keyboard/SwipeListener;->path:Ljava/lang/StringBuilder;
 iput-object v1,p0,Lorg/thakhin/keyboard/SwipeListener;->last:Ljava/lang/String;
 const/4 v1,0x0
 iput-boolean v1,p0,Lorg/thakhin/keyboard/SwipeListener;->moved:Z
 return v1
 :move
 const/4 v1,0x2
 if-ne v2,v1,:up
 iget-object v1,p0,Lorg/thakhin/keyboard/SwipeListener;->path:Ljava/lang/StringBuilder;
 if-eqz v1,:no
 invoke-virtual {p2},Landroid/view/MotionEvent;->getRawX()F
 move-result v3
 invoke-virtual {p2},Landroid/view/MotionEvent;->getRawY()F
 move-result v4
 invoke-virtual {v0,v3,v4},Lorg/thakhin/keyboard/KeyboardService;->keyAt(FF)Ljava/lang/String;
 move-result-object v3
 if-eqz v3,:return_move
 iget-object v4,p0,Lorg/thakhin/keyboard/SwipeListener;->last:Ljava/lang/String;
 invoke-virtual {v3,v4},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v4
 if-nez v4,:return_move
 invoke-virtual {v1},Ljava/lang/StringBuilder;->length()I
 move-result v4
 const/16 v5,0x40
 if-ge v4,v5,:return_move
 invoke-virtual {v1,v3},Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
 iput-object v3,p0,Lorg/thakhin/keyboard/SwipeListener;->last:Ljava/lang/String;
 const/4 v1,0x1
 iput-boolean v1,p0,Lorg/thakhin/keyboard/SwipeListener;->moved:Z
 const/4 v1,0x0
 invoke-virtual {p1,v1},Landroid/view/View;->setPressed(Z)V
 :return_move
 iget-boolean v1,p0,Lorg/thakhin/keyboard/SwipeListener;->moved:Z
 return v1
 :up
 const/4 v1,0x1
 if-ne v2,v1,:cancel
 iget-boolean v3,p0,Lorg/thakhin/keyboard/SwipeListener;->moved:Z
 if-eqz v3,:no
 iget-object v3,p0,Lorg/thakhin/keyboard/SwipeListener;->path:Ljava/lang/StringBuilder;
 if-eqz v3,:no
 invoke-virtual {v3},Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
 move-result-object v3
 invoke-virtual {v0,v3},Lorg/thakhin/keyboard/KeyboardService;->commitSwipe(Ljava/lang/String;)V
 const/4 v0,0x0
 iput-object v0,p0,Lorg/thakhin/keyboard/SwipeListener;->path:Ljava/lang/StringBuilder;
 iput-boolean v0,p0,Lorg/thakhin/keyboard/SwipeListener;->moved:Z
 return v1
 :cancel
 const/4 v0,0x0
 iput-object v0,p0,Lorg/thakhin/keyboard/SwipeListener;->path:Ljava/lang/StringBuilder;
 iput-boolean v0,p0,Lorg/thakhin/keyboard/SwipeListener;->moved:Z
 return v0
 :no
 const/4 v0,0x0
 return v0
.end method
