.class public Lorg/thakhin/keyboard/KeyboardService;
.super Landroid/inputmethodservice/InputMethodService;
.field private root:Landroid/widget/LinearLayout;
.field private mode:I
.field private caps:Z
.field private privateField:Z
.method public constructor <init>()V
 .locals 0
 invoke-direct {p0},Landroid/inputmethodservice/InputMethodService;-><init>()V
 return-void
.end method
.method public onEvaluateFullscreenMode()Z
 .locals 1
 const/4 v0,0x0
 return v0
.end method
.method public dp(I)I
 .locals 2
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getResources()Landroid/content/res/Resources;
 move-result-object v0
 invoke-virtual {v0},Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
 move-result-object v0
 iget v0,v0,Landroid/util/DisplayMetrics;->density:F
 int-to-float v1,p1
 mul-float/2addr v1,v0
 invoke-static {v1},Ljava/lang/Math;->round(F)I
 move-result v0
 return v0
.end method
.method public onStartInputView(Landroid/view/inputmethod/EditorInfo;Z)V
 .locals 4
 invoke-super {p0,p1,p2},Landroid/inputmethodservice/InputMethodService;->onStartInputView(Landroid/view/inputmethod/EditorInfo;Z)V
 const/4 v0,0x0
 iput-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->privateField:Z
 if-eqz p1,:refresh
 iget v1,p1,Landroid/view/inputmethod/EditorInfo;->inputType:I
 and-int/lit8 v2,v1,0xf
 const/4 v3,0x2
 if-eq v2,v3,:numeric
 const/4 v3,0x3
 if-eq v2,v3,:numeric
 const/4 v3,0x4
 if-eq v2,v3,:numeric
 and-int/lit16 v2,v1,0xff0
 const/16 v3,0x80
 if-eq v2,v3,:password
 const/16 v3,0x90
 if-eq v2,v3,:password
 const/16 v3,0xe0
 if-eq v2,v3,:password
 const/16 v3,0x20
 if-eq v2,v3,:english
 const/16 v3,0x10
 if-eq v2,v3,:english
 const/16 v3,0xd0
 if-eq v2,v3,:english
 iget v1,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 const/4 v2,0x2
 if-ne v1,v2,:refresh
 const/4 v0,0x0
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 goto :refresh
 :password
 const/4 v0,0x1
 iput-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->privateField:Z
 :english
 const/4 v0,0x1
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 goto :refresh
 :numeric
 const/4 v0,0x2
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 :refresh
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
.end method
.method public onFinishInputView(Z)V
 .locals 0
 invoke-super {p0,p1},Landroid/inputmethodservice/InputMethodService;->onFinishInputView(Z)V
 return-void
.end method
.method public onDestroy()V
 .locals 0
 invoke-super {p0},Landroid/inputmethodservice/InputMethodService;->onDestroy()V
 return-void
.end method
.method public refresh()V
 .locals 1
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->onCreateInputView()Landroid/view/View;
 move-result-object v0
 invoke-virtual {p0,v0},Landroid/inputmethodservice/InputMethodService;->setInputView(Landroid/view/View;)V
 return-void
.end method
.method public onCreateInputView()Landroid/view/View;
 .locals 4
 new-instance v0,Landroid/widget/LinearLayout;
 invoke-direct {v0,p0},Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V
 const/4 v1,0x1
 invoke-virtual {v0,v1},Landroid/widget/LinearLayout;->setOrientation(I)V
 const v1,0xff102b33
 invoke-virtual {v0,v1},Landroid/widget/LinearLayout;->setBackgroundColor(I)V
 const/4 v1,0x3
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->dp(I)I
 move-result v1
 invoke-virtual {v0,v1,v1,v1,v1},Landroid/widget/LinearLayout;->setPadding(IIII)V
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->root:Landroid/widget/LinearLayout;
 const-string v1,"<MY>|<EN>|<NUM>|<SETUP>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 iget v1,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 const/4 v2,0x1
 if-eq v1,v2,:english
 const/4 v2,0x2
 if-eq v1,v2,:numeric
 const-string v1,"က|ခ|ဂ|ဃ|င|စ|ဆ|ဇ|ဈ|ည"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ဋ|ဌ|ဍ|ဎ|ဏ|တ|ထ|ဒ|ဓ|န"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ပ|ဖ|ဗ|ဘ|မ|ယ|ရ|လ|ဝ|သ"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ဟ|ဠ|အ|ာ|ိ|ီ|ု|ူ|ေ|ဲ"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ါ|ံ|့|း|္|်|ျ|ြ|ွ|ှ"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ဣ|ဤ|ဥ|ဦ|ဧ|ဩ|ဪ|၊|။|<DEL>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 goto :bottom
 :english
 iget-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->caps:Z
 if-eqz v1,:lower
 const-string v1,"Q|W|E|R|T|Y|U|I|O|P"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"A|S|D|F|G|H|J|K|L"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"<SHIFT>|Z|X|C|V|B|N|M|<DEL>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 goto :bottom
 :lower
 const-string v1,"q|w|e|r|t|y|u|i|o|p"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"a|s|d|f|g|h|j|k|l"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"<SHIFT>|z|x|c|v|b|n|m|<DEL>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 goto :bottom
 :numeric
 const-string v1,"1|2|3|4|5|6|7|8|9|0"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"၀|၁|၂|၃|၄|၅|၆|၇|၈|၉"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"@|#|$|%|&|*|+|-|=|<DEL>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"(|)|[|]|/|?|!|:|;|,"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V

 :bottom
 const-string v1,"<PICK>|,|<SPACE>|.|<ENTER>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 iget-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->root:Landroid/widget/LinearLayout;
 return-object v0
.end method
.method public row(Ljava/lang/String;)V
 .locals 9
 new-instance v0,Landroid/widget/LinearLayout;
 invoke-direct {v0,p0},Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V
 const/4 v1,0x0
 invoke-virtual {v0,v1},Landroid/widget/LinearLayout;->setOrientation(I)V
 const-string v1,"\\|"
 invoke-virtual {p1,v1},Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
 move-result-object v1
 const/4 v2,0x0
 :loop
 array-length v3,v1
 if-ge v2,v3,:end
 aget-object v3,v1,v2
 new-instance v4,Landroid/widget/Button;
 invoke-direct {v4,p0},Landroid/widget/Button;-><init>(Landroid/content/Context;)V
 invoke-virtual {p0,v3},Lorg/thakhin/keyboard/KeyboardService;->label(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v5
 invoke-virtual {v4,v5},Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V
 const/4 v5,0x0
 invoke-virtual {v4,v5},Landroid/widget/Button;->setAllCaps(Z)V
 invoke-virtual {v4,v5,v5,v5,v5},Landroid/widget/Button;->setPadding(IIII)V
 invoke-virtual {v4,v5},Landroid/widget/Button;->setMinimumWidth(I)V
 invoke-virtual {v4,v5},Landroid/widget/Button;->setMinimumHeight(I)V
 const/high16 v5,0x41900000
 invoke-virtual {v4,v5},Landroid/widget/Button;->setTextSize(F)V
 const v5,0xffeafff9
 invoke-virtual {v4,v5},Landroid/widget/Button;->setTextColor(I)V
 new-instance v5,Landroid/graphics/drawable/GradientDrawable;
 invoke-direct {v5},Landroid/graphics/drawable/GradientDrawable;-><init>()V
 const v6,0xff24505a
 const-string v7,"<"
 invoke-virtual {v3,v7},Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
 move-result v7
 if-eqz v7,:key_color
 const v6,0xff246c61
 :key_color
 invoke-virtual {v5,v6},Landroid/graphics/drawable/GradientDrawable;->setColor(I)V
 const/16 v6,0x7
 invoke-virtual {p0,v6},Lorg/thakhin/keyboard/KeyboardService;->dp(I)I
 move-result v6
 int-to-float v6,v6
 invoke-virtual {v5,v6},Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V
 invoke-virtual {v4,v5},Landroid/widget/Button;->setBackground(Landroid/graphics/drawable/Drawable;)V
 new-instance v5,Landroid/widget/LinearLayout$LayoutParams;
 const/4 v6,0x0
 const/16 v7,0x2b
 invoke-virtual {p0,v7},Lorg/thakhin/keyboard/KeyboardService;->dp(I)I
 move-result v7
 const/high16 v8,0x3f800000
 const-string p1,"<SPACE>"
 invoke-virtual {p1,v3},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result p1
 if-eqz p1,:weight
 const/high16 v8,0x40800000
 :weight
 invoke-direct {v5,v6,v7,v8},Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V
 const/4 v6,0x1
 invoke-virtual {p0,v6},Lorg/thakhin/keyboard/KeyboardService;->dp(I)I
 move-result v6
 invoke-virtual {v5,v6,v6,v6,v6},Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V
 new-instance v6,Lorg/thakhin/keyboard/KeyClick;
 invoke-direct {v6,p0,v3},Lorg/thakhin/keyboard/KeyClick;-><init>(Lorg/thakhin/keyboard/KeyboardService;Ljava/lang/String;)V
 invoke-virtual {v4,v6},Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V
 invoke-virtual {v0,v4,v5},Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
 add-int/lit8 v2,v2,0x1
 goto :loop
 :end
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->root:Landroid/widget/LinearLayout;
 invoke-virtual {v1,v0},Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V
 return-void
.end method
.method public label(Ljava/lang/String;)Ljava/lang/String;
 .locals 2
 const-string v0,"<MY>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label0
 const-string v0,"မြန်မာ"
 return-object v0
 :label0
 const-string v0,"<EN>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label1
 const-string v0,"EN"
 return-object v0
 :label1
 const-string v0,"<NUM>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label2
 const-string v0,"123"
 return-object v0
 :label2
 const-string v0,"<VOICE>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label3
 const-string v0,"🎙"
 return-object v0
 :label3
 const-string v0,"<SETUP>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label4
 const-string v0,"⚙"
 return-object v0
 :label4
 const-string v0,"<SHIFT>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label5
 const-string v0,"⇧"
 return-object v0
 :label5
 const-string v0,"<DEL>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label6
 const-string v0,"⌫"
 return-object v0
 :label6
 const-string v0,"<PICK>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label7
 const-string v0,"🌐"
 return-object v0
 :label7
 const-string v0,"<SPACE>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label8
 const-string v0,"Space"
 return-object v0
 :label8
 const-string v0,"<ENTER>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label9
 const-string v0,"↵"
 return-object v0
 :label9

 const-string v0,"ါာိီုူေဲံ့း္်ျြွှ"
 invoke-virtual {v0,p1},Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
 move-result v1
 if-eqz v1,:plain
 const-string v0,"◌"
 invoke-virtual {v0,p1},Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v0
 return-object v0
 :plain
 return-object p1
.end method
.method public handle(Ljava/lang/String;)V
 .locals 4
 const-string v0,"<MY>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:mode0
 const/4 v0,0x0
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
 :mode0
 const-string v0,"<EN>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:mode1
 const/4 v0,0x1
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
 :mode1
 const-string v0,"<NUM>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:mode2
 const/4 v0,0x2
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
 :mode2

 const-string v0,"<SHIFT>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:voice
 iget-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->caps:Z
 xor-int/lit8 v0,v0,0x1
 iput-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->caps:Z
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
 :voice
 :settings
 const-string v0,"<SETUP>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:picker
 new-instance v0,Landroid/content/Intent;
 const-class v1,Lorg/thakhin/keyboard/MainActivity;
 invoke-direct {v0,p0,v1},Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
 const/high16 v1,0x10000000
 invoke-virtual {v0,v1},Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
 invoke-virtual {p0,v0},Landroid/inputmethodservice/InputMethodService;->startActivity(Landroid/content/Intent;)V
 return-void
 :picker
 const-string v0,"<PICK>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:input
 const-string v0,"input_method"
 invoke-virtual {p0,v0},Landroid/inputmethodservice/InputMethodService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
 move-result-object v0
 check-cast v0,Landroid/view/inputmethod/InputMethodManager;
 invoke-virtual {v0},Landroid/view/inputmethod/InputMethodManager;->showInputMethodPicker()V
 return-void
 :input
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
 move-result-object v0
 if-eqz v0,:done
 const-string v1,"<DEL>"
 invoke-virtual {v1,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:space
 const/4 v1,0x0
 invoke-interface {v0,v1},Landroid/view/inputmethod/InputConnection;->getSelectedText(I)Ljava/lang/CharSequence;
 move-result-object v1
 if-eqz v1,:delete_code
 invoke-interface {v1},Ljava/lang/CharSequence;->length()I
 move-result v2
 if-eqz v2,:delete_code
 const-string v1,""
 const/4 v2,0x1
 invoke-interface {v0,v1,v2},Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
 return-void
 :delete_code
 const/4 v1,0x1
 const/4 v2,0x0
 invoke-interface {v0,v1,v2},Landroid/view/inputmethod/InputConnection;->deleteSurroundingTextInCodePoints(II)Z
 return-void
 :space
 const-string v1,"<SPACE>"
 invoke-virtual {v1,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:enter
 const-string p1," "
 goto :commit
 :enter
 const-string v1,"<ENTER>"
 invoke-virtual {v1,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:commit
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;
 move-result-object v1
 if-eqz v1,:newline
 iget v1,v1,Landroid/view/inputmethod/EditorInfo;->imeOptions:I
 and-int/lit16 v1,v1,0xff
 const/4 v2,0x1
 if-le v1,v2,:newline
 invoke-interface {v0,v1},Landroid/view/inputmethod/InputConnection;->performEditorAction(I)Z
 return-void
 :newline
 const-string p1,"\n"
 :commit
 const/4 v1,0x1
 invoke-interface {v0,p1,v1},Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
 :done
 return-void
.end method
.method public toast(Ljava/lang/String;)V
 .locals 2
 const/4 v0,0x0
 invoke-static {p0,p1,v0},Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
 move-result-object v0
 invoke-virtual {v0},Landroid/widget/Toast;->show()V
 return-void
.end method
