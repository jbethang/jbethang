.class public Lorg/thakhin/keyboard/KeyboardService;
.super Landroid/inputmethodservice/InputMethodService;
.field private root:Landroid/widget/LinearLayout;
.field private mode:I
.field private caps:Z
.field private theme:I
.field private recognizer:Landroid/speech/SpeechRecognizer;
.field private listening:Z
.field private cluster:Ljava/lang/String;
.field private privateField:Z
.field private pendingE:Z
.field private suggestionA:Landroid/widget/Button;
.field private suggestionB:Landroid/widget/Button;
.field private suggestionC:Landroid/widget/Button;
.field private wordC:Ljava/lang/String;
.field private activeVoiceListener:Lorg/thakhin/keyboard/VoiceListener;
.field private token:Ljava/lang/String;
.field private wordA:Ljava/lang/String;
.field private wordB:Ljava/lang/String;
.method public constructor <init>()V
 .locals 1
 invoke-direct {p0},Landroid/inputmethodservice/InputMethodService;-><init>()V
 const-string v0,""
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->cluster:Ljava/lang/String;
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
 if-nez p2,:restart_same
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->stopVoice()V
 :restart_same
 const-string v0,""
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->cluster:Ljava/lang/String;
 const/4 v0,0x0
 iput-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->privateField:Z
 iput-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->pendingE:Z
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
 and-int/lit16 v2,v1,0xff0
 const/16 v3,0x10
 if-ne v2,v3,:number_clear
 const/4 v0,0x1
 iput-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->privateField:Z
 :number_clear
 const/4 v0,0x2
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 :refresh
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
.end method
.method public onFinishInputView(Z)V
 .locals 0
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->stopVoice()V
 invoke-super {p0,p1},Landroid/inputmethodservice/InputMethodService;->onFinishInputView(Z)V
 return-void
.end method
.method public onDestroy()V
 .locals 0
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->stopVoice()V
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
 const-string v0,"appearance"
 const/4 v1,0x0
 invoke-virtual {p0,v0,v1},Landroid/inputmethodservice/InputMethodService;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
 move-result-object v0
 const-string v2,"theme"
 invoke-interface {v0,v2,v1},Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
 move-result v0
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 new-instance v0,Landroid/widget/LinearLayout;
 invoke-direct {v0,p0},Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V
 const/4 v1,0x1
 invoke-virtual {v0,v1},Landroid/widget/LinearLayout;->setOrientation(I)V
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->isNight()Z
 move-result v1
 if-eqz v1,:root_light
 const v1,0xff202124
 iget v2,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 const/4 v3,0x4
 if-ne v2,v3,:not_cyber_root
 const v1,0xff020a04
 goto :root_color
 :not_cyber_root
 const/4 v3,0x3
 if-ne v2,v3,:root_color
 const v1,0xff102b33
 goto :root_color
 :root_light
 const v1,0xffe4e8ee
 :root_color
 iget v2,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 const/4 v3,0x5
 if-ne v2,v3,:root_rose
 const v1,0xff21180e
 goto :root_finish
 :root_rose
 const/4 v3,0x6
 if-ne v2,v3,:root_finish
 const v1,0xff2a172a
 :root_finish
 invoke-virtual {v0,v1},Landroid/widget/LinearLayout;->setBackgroundColor(I)V
 const/4 v1,0x3
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->dp(I)I
 move-result v1
 invoke-virtual {v0,v1,v1,v1,v1},Landroid/widget/LinearLayout;->setPadding(IIII)V
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->root:Landroid/widget/LinearLayout;
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->terminal()V
 const-string v1,"<MY>|<EN>|<NUM>|<SYM>|<EMOJI>|<PICK>|<THEME>|<VOICE>|<SETUP>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->addSuggestions()V
 iget v1,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 const/4 v2,0x1
 if-eq v1,v2,:english
 const/4 v2,0x2
 if-eq v1,v2,:numeric
 const/4 v2,0x3
 if-eq v1,v2,:symbols
 const/4 v2,0x4
 if-eq v1,v2,:emoji
 iget-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->caps:Z
 if-nez v1,:my_shift
 const-string v1,"ဇ|ဗ|ဂ|ဒ|ဓ|ရ|ဝ|ွ|ှ|ဲ|ံ"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ဆ|တ|န|မ|အ|ပ|က|င|သ|စ|ဟ"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ေ|ျ|ိ|ီ|်|ါ|့|ြ|ု|ူ|း"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"<SHIFT>|ဖ|ထ|ခ|လ|ဘ|ည|ာ|ယ|ဥ|<DEL>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ဏ|္|တ္တ|မ္မ|၊|။"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 goto :bottom
 :my_shift
 const-string v1,"ဳ|ဴ|ဵ|ဨ|ၐ|ၑ|ၒ|ၓ|ဢ"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ဋ|ဌ|ဍ|ဎ|ၔ|ၕ|ၖ|ၗ|ၘ|ၙ"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"ဈ|ဃ|ဿ|ဣ|ဤ|ဥ|ဦ|ဧ|ဩ|ဪ"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"<SHIFT>|ဠ|ဉ|ဏ|၌|၍|၏|၎င်း|င်္|<DEL>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"္|တ္တ|မ္မ|က္က|၊|။"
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

 goto :bottom
 :symbols
 const-string v1,"€|£|¥|₹|₩|¢|©|®|™|•"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"@|#|$|%|&|*|+|-|=|<DEL>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"✓|★|♥|…|~|^|_|<|>|?"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 goto :bottom
 :emoji
 const-string v1,"😀|😂|😍|🥰|😊|🙂|😎|😭|😅|🤔"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"👍|🙏|❤️|💚|💯|🎉|🔥|✨|⭐|👏"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 const-string v1,"🙌|💪|🤝|🌸|🌈|☀️|🌙|🎂|🎁|🫶"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 :bottom
 const-string v1,"<LANG>|,|<SPACE>|.|<DEL>|<ENTER>"
 invoke-virtual {p0,v1},Lorg/thakhin/keyboard/KeyboardService;->row(Ljava/lang/String;)V
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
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
 const/high16 v5,0x41b00000
 iget v6,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 const/4 v7,0x4
 if-ne v6,v7,:emoji_size_done
 const-string v6,"<"
 invoke-virtual {v3,v6},Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
 move-result v6
 if-nez v6,:emoji_size_done
 const/high16 v5,0x41c00000
 :emoji_size_done
 const-string v6,"<"
 invoke-virtual {v3,v6},Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
 move-result v6
 if-eqz v6,:font_size
 const/high16 v5,0x41700000
 :font_size
 invoke-virtual {v4,v5},Landroid/widget/Button;->setTextSize(F)V
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->isNight()Z
 move-result v5
 if-eqz v5,:text_light
 const v5,0xffeafff9
 goto :text_color
 :text_light
 const v5,0xff25303d
 :text_color
 iget v6,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 const/4 v7,0x4
 if-ne v6,v7,:normal_text
 const v5,0xff69ff99
 :normal_text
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
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->isNight()Z
 move-result v8
 if-eqz v8,:day_color
 iget v8,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 const/4 v6,0x3
 if-eq v8,v6,:jade_color
 const v6,0xff3c4043
 if-eqz v7,:draw_color
 const v6,0xff50638d
 goto :draw_color
 :jade_color
 const v6,0xff24505a
 if-eqz v7,:draw_color
 const v6,0xff246c61
 goto :draw_color
 :day_color
 const v6,0xfffdfdff
 if-eqz v7,:draw_color
 const v6,0xffcbdcf6
 :draw_color
 iget v8,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 const/4 v7,0x4
 if-ne v8,v7,:apply_color
 const v6,0xff102b1a
 :apply_color
 iget v8,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 const/4 v7,0x5
 if-ne v8,v7,:color_rose
 const v6,0xff71522e
 goto :color_finish
 :color_rose
 const/4 v7,0x6
 if-ne v8,v7,:color_finish
 const v6,0xff603551
 :color_finish
 invoke-virtual {v5,v6},Landroid/graphics/drawable/GradientDrawable;->setColor(I)V
 const/16 v6,0x7
 invoke-virtual {p0,v6},Lorg/thakhin/keyboard/KeyboardService;->dp(I)I
 move-result v6
 int-to-float v6,v6
 invoke-virtual {v5,v6},Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V
 invoke-virtual {v4,v5},Landroid/widget/Button;->setBackground(Landroid/graphics/drawable/Drawable;)V
 new-instance v5,Landroid/widget/LinearLayout$LayoutParams;
 const/4 v6,0x0
 const/16 v7,0x32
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
 invoke-virtual {v4,v3},Landroid/widget/Button;->setTag(Ljava/lang/Object;)V
 new-instance v6,Lorg/thakhin/keyboard/SwipeListener;
 invoke-direct {v6,p0,v3},Lorg/thakhin/keyboard/SwipeListener;-><init>(Lorg/thakhin/keyboard/KeyboardService;Ljava/lang/String;)V
 invoke-virtual {v4,v6},Landroid/widget/Button;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V
 iget v6,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 if-nez v6,:no_long
 invoke-static {v3},Lorg/thakhin/keyboard/Composer;->isBase(Ljava/lang/String;)Z
 move-result v6
 if-eqz v6,:no_long
 new-instance v6,Lorg/thakhin/keyboard/StackClick;
 invoke-direct {v6,p0,v3},Lorg/thakhin/keyboard/StackClick;-><init>(Lorg/thakhin/keyboard/KeyboardService;Ljava/lang/String;)V
 invoke-virtual {v4,v6},Landroid/widget/Button;->setOnLongClickListener(Landroid/view/View$OnLongClickListener;)V
 :no_long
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
 const-string v0,"⇄"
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
 const-string v0,"<LANG>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label10
 const-string v0,"🌐"
 return-object v0
 :label10
 const-string v0,"<SYM>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label11
 const-string v0,"#+="
 return-object v0
 :label11
 const-string v0,"<THEME>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label12
 const-string v0,"🎨"
 return-object v0
 :label12
 const-string v0,"<EMOJI>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label13
 const-string v0,"☺"
 return-object v0
 :label13
 const-string v0,"္"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:label_mark
 const-string v0,"ဆင့် ◌္"
 return-object v0
 :label_mark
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
 const-string v0,"<SUG1>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:second_suggestion
 const/4 v0,0x1
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->pickSuggestion(I)V
 return-void
 :second_suggestion
 const-string v0,"<SUG2>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:existing_handle
 const/4 v0,0x2
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->pickSuggestion(I)V
 return-void
 :existing_handle
 const-string v0,"<SUG3>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:handle_lang
 const/4 v0,0x3
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->pickSuggestion(I)V
 return-void
 :handle_lang
 const-string v0,"<LANG>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:language_done
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
 iget v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 const/4 v1,0x0
 if-nez v0,:language_set
 const/4 v1,0x1
 :language_set
 const/4 v0,0x0
 iput-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->caps:Z
 iput v1,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
 :language_done
 const-string v0,"<SYM>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:theme_button
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
 const/4 v0,0x3
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
 :theme_button
 const-string v0,"<THEME>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:normal_modes
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->cycleTheme()V
 return-void
 :normal_modes
 const-string v0,"<EMOJI>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:mode_start
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
 const/4 v0,0x4
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
 :mode_start
 const-string v0,"<MY>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:mode0
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
 const/4 v0,0x0
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
 :mode0
 const-string v0,"<EN>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:mode1
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
 const/4 v0,0x1
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
 :mode1
 const-string v0,"<NUM>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:mode2
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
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
 const-string v0,"<VOICE>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:settings
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->voice()V
 return-void
 :settings
 const-string v0,"<SETUP>"
 invoke-virtual {v0,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:picker
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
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
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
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
 iget-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->pendingE:Z
 if-eqz v1,:normal_delete
 const/4 v1,0x0
 iput-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->pendingE:Z
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
 return-void
 :normal_delete
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->deleteCluster(Landroid/view/inputmethod/InputConnection;)Z
 move-result v1
 if-nez v1,:done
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
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
 return-void
 :delete_code
 const/4 v1,0x1
 const/4 v2,0x0
 invoke-interface {v0,v1,v2},Landroid/view/inputmethod/InputConnection;->deleteSurroundingTextInCodePoints(II)Z
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
 return-void
 :space
 const-string v1,"<SPACE>"
 invoke-virtual {v1,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:enter
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->expandShortcut(Landroid/view/inputmethod/InputConnection;)Z
 move-result v1
 if-nez v1,:done
 const-string p1," "
 goto :commit
 :enter
 const-string v1,"<ENTER>"
 invoke-virtual {v1,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:commit
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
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
 iget v1,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 if-nez v1,:ordinary
 invoke-static {p1},Lorg/thakhin/keyboard/Composer;->isMyanmar(Ljava/lang/String;)Z
 move-result v1
 if-eqz v1,:ordinary
 invoke-virtual {p0,v0,p1},Lorg/thakhin/keyboard/KeyboardService;->compose(Landroid/view/inputmethod/InputConnection;Ljava/lang/String;)V
 return-void
 :ordinary
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
 const/4 v1,0x1
 invoke-interface {v0,p1,v1},Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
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

.method public finishCluster()V
 .locals 2
 const/4 v0,0x0
 iput-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->pendingE:Z
 iget-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->cluster:Ljava/lang/String;
 invoke-virtual {v0},Ljava/lang/String;->isEmpty()Z
 move-result v1
 if-nez v1,:done
 const-string v0,""
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->cluster:Ljava/lang/String;
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
 move-result-object v0
 if-eqz v0,:done
 invoke-interface {v0},Landroid/view/inputmethod/InputConnection;->finishComposingText()Z
 :done
 return-void
.end method
.method public compose(Landroid/view/inputmethod/InputConnection;Ljava/lang/String;)V
 .locals 6
 const-string v0,"ေ"
 invoke-virtual {v0,p2},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:base
 const/4 v1,0x1
 iput-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->pendingE:Z
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
 return-void
 :base
 invoke-static {p2},Lorg/thakhin/keyboard/Composer;->isBase(Ljava/lang/String;)Z
 move-result v1
 if-eqz v1,:mark
 iget-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->pendingE:Z
 if-eqz v1,:commit
 const/4 v1,0x0
 iput-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->pendingE:Z
 invoke-virtual {p2,v0},Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
 move-result-object p2
 goto :commit
 :mark
 iget-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->pendingE:Z
 if-eqz v1,:order
 const-string v0,"Choose a consonant after ေ"
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 return-void
 :order
 const-string v0,"္"
 invoke-virtual {v0,p2},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-nez v1,:commit
 iget-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->privateField:Z
 if-nez v1,:commit
 const/16 v0,0x18
 const/4 v1,0x0
 invoke-interface {p1,v0,v1},Landroid/view/inputmethod/InputConnection;->getTextBeforeCursor(II)Ljava/lang/CharSequence;
 move-result-object v0
 if-eqz v0,:commit
 invoke-interface {v0},Ljava/lang/CharSequence;->toString()Ljava/lang/String;
 move-result-object v0
 const-string v1,"[ျြွှေါာိီဲုူံ့်း]+$"
 invoke-static {v1},Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;
 move-result-object v1
 invoke-virtual {v1,v0},Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;
 move-result-object v1
 invoke-virtual {v1},Ljava/util/regex/Matcher;->find()Z
 move-result v2
 if-eqz v2,:commit
 invoke-virtual {v1},Ljava/util/regex/Matcher;->group()Ljava/lang/String;
 move-result-object v2
 invoke-virtual {v2,p2},Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v3
 invoke-static {v3},Lorg/thakhin/keyboard/Composer;->order(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v3
 invoke-virtual {v2},Ljava/lang/String;->length()I
 move-result v4
 const/4 v5,0x0
 invoke-interface {p1,v4,v5},Landroid/view/inputmethod/InputConnection;->deleteSurroundingText(II)Z
 move-result v4
 if-eqz v4,:commit
 move-object p2,v3
 :commit
 const/4 v0,0x1
 invoke-interface {p1,p2,v0},Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
 return-void
.end method
.method public deleteCluster(Landroid/view/inputmethod/InputConnection;)Z
 .locals 3
 iget-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->cluster:Ljava/lang/String;
 invoke-virtual {v0},Ljava/lang/String;->length()I
 move-result v1
 if-lez v1,:no
 add-int/lit8 v1,v1,-0x1
 const/4 v2,0x0
 invoke-virtual {v0,v2,v1},Ljava/lang/String;->substring(II)Ljava/lang/String;
 move-result-object v0
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->cluster:Ljava/lang/String;
 const/4 v1,0x1
 invoke-interface {p1,v0,v1},Landroid/view/inputmethod/InputConnection;->setComposingText(Ljava/lang/CharSequence;I)Z
 return v1
 :no
 const/4 v0,0x0
 return v0
.end method
.method public onUpdateSelection(IIIIII)V
 .locals 1
 invoke-super/range {p0 .. p6},Landroid/inputmethodservice/InputMethodService;->onUpdateSelection(IIIIII)V
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
 return-void
.end method
.method public isNight()Z
 .locals 2
 iget v0,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 const/4 v1,0x1
 if-eq v0,v1,:no
 if-gt v0,v1,:yes
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getResources()Landroid/content/res/Resources;
 move-result-object v0
 invoke-virtual {v0},Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
 move-result-object v0
 iget v0,v0,Landroid/content/res/Configuration;->uiMode:I
 and-int/lit8 v0,v0,0x30
 const/16 v1,0x20
 if-ne v0,v1,:no
 :yes
 const/4 v0,0x1
 return v0
 :no
 const/4 v0,0x0
 return v0
.end method

.method public cycleTheme()V
 .locals 4
 iget v0,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 add-int/lit8 v0,v0,0x1
 rem-int/lit8 v0,v0,0x7
 const-string v1,"appearance"
 const/4 v2,0x0
 invoke-virtual {p0,v1,v2},Landroid/inputmethodservice/InputMethodService;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
 move-result-object v1
 invoke-interface {v1},Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;
 move-result-object v1
 const-string v2,"theme"
 invoke-interface {v1,v2,v0},Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;
 move-result-object v1
 invoke-interface {v1},Landroid/content/SharedPreferences$Editor;->apply()V
 iput v0,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 const/4 v1,0x0
 if-ne v0,v1,:light
 const-string v2,"Theme: Auto"
 goto :message
 :light
 const/4 v1,0x1
 if-ne v0,v1,:dark
 const-string v2,"Theme: Light"
 goto :message
 :dark
 const/4 v1,0x2
 if-ne v0,v1,:jade
 const-string v2,"Theme: Dark"
 goto :message
 :jade
 const/4 v1,0x3
 if-ne v0,v1,:cyber
 const-string v2,"Theme: Jade"
 goto :message
 :cyber
 const/4 v1,0x4
 if-ne v0,v1,:gold
 const-string v2,"Theme: Cyber Matrix"
 goto :message
 :gold
 const/4 v1,0x5
 if-ne v0,v1,:rose
 const-string v2,"Theme: Royal Gold"
 goto :message
 :rose
 const-string v2,"Theme: Rose"
 :message
 invoke-virtual {p0,v2},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->refresh()V
 return-void
.end method

.method public terminal()V
 .locals 4
 iget v0,p0,Lorg/thakhin/keyboard/KeyboardService;->theme:I
 const/4 v1,0x4
 if-ne v0,v1,:done
 new-instance v0,Landroid/widget/TextView;
 invoke-direct {v0,p0},Landroid/widget/TextView;-><init>(Landroid/content/Context;)V
 const-string v1,"> THAKHIN // LOCAL • ၀၁၀၁  က ခ ဂ ဃ င စ ဆ ဇ  ၂၃၄၅၆၇၈၉  မ ယ ရ လ ဝ သ ဟ  ၀၁၀၁ • UNICODE  > အဆင်ပြေပါစေ   ၀၁၂၃၄၅၆၇၈၉  "
 invoke-virtual {v0,v1},Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
 const v1,0xff45ff82
 invoke-virtual {v0,v1},Landroid/widget/TextView;->setTextColor(I)V
 const/high16 v1,0x41400000
 invoke-virtual {v0,v1},Landroid/widget/TextView;->setTextSize(F)V
 sget-object v1,Landroid/graphics/Typeface;->MONOSPACE:Landroid/graphics/Typeface;
 invoke-virtual {v0,v1},Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V
 const/4 v1,0x1
 invoke-virtual {v0,v1},Landroid/widget/TextView;->setSingleLine(Z)V
 sget-object v2,Landroid/text/TextUtils$TruncateAt;->MARQUEE:Landroid/text/TextUtils$TruncateAt;
 invoke-virtual {v0,v2},Landroid/widget/TextView;->setEllipsize(Landroid/text/TextUtils$TruncateAt;)V
 const/4 v2,-0x1
 invoke-virtual {v0,v2},Landroid/widget/TextView;->setMarqueeRepeatLimit(I)V
 invoke-virtual {v0,v1},Landroid/widget/TextView;->setSelected(Z)V
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->root:Landroid/widget/LinearLayout;
 invoke-virtual {v1,v0},Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V
 :done
 return-void
.end method
.method public voice()V
 .locals 4
 iget-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->privateField:Z
 if-eqz v0,:permission
 const-string v0,"Voice disabled in password fields"
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 return-void
 :permission
 const-string v0,"android.permission.RECORD_AUDIO"
 invoke-virtual {p0,v0},Landroid/inputmethodservice/InputMethodService;->checkSelfPermission(Ljava/lang/String;)I
 move-result v0
 if-eqz v0,:available
 new-instance v0,Landroid/content/Intent;
 const-class v1,Lorg/thakhin/keyboard/MainActivity;
 invoke-direct {v0,p0,v1},Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
 const/high16 v1,0x10000000
 invoke-virtual {v0,v1},Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
 const-string v1,"request_mic"
 const/4 v2,0x1
 invoke-virtual {v0,v1,v2},Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;
 invoke-virtual {p0,v0},Landroid/inputmethodservice/InputMethodService;->startActivity(Landroid/content/Intent;)V
 return-void
 :available
 invoke-static {p0},Landroid/speech/SpeechRecognizer;->isRecognitionAvailable(Landroid/content/Context;)Z
 move-result v0
 if-nez v0,:begin
 const-string v0,"No Android speech recognition service installed."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 return-void
 :begin
 iget-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->listening:Z
 if-eqz v0,:start
 iget-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->recognizer:Landroid/speech/SpeechRecognizer;
 if-eqz v0,:start
 :stop_try
 invoke-virtual {v0},Landroid/speech/SpeechRecognizer;->stopListening()V
 const-string v0,"Processing speech…"
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 :stop_end
 return-void
 .catch Ljava/lang/Exception; {:stop_try .. :stop_end} :failed
 :start
 :try_start
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
 invoke-static {p0},Landroid/speech/SpeechRecognizer;->createSpeechRecognizer(Landroid/content/Context;)Landroid/speech/SpeechRecognizer;
 move-result-object v0
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->recognizer:Landroid/speech/SpeechRecognizer;
 new-instance v1,Lorg/thakhin/keyboard/VoiceListener;
 invoke-direct {v1,p0},Lorg/thakhin/keyboard/VoiceListener;-><init>(Lorg/thakhin/keyboard/KeyboardService;)V
 iput-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->activeVoiceListener:Lorg/thakhin/keyboard/VoiceListener;
 invoke-virtual {v0,v1},Landroid/speech/SpeechRecognizer;->setRecognitionListener(Landroid/speech/RecognitionListener;)V
 new-instance v1,Landroid/content/Intent;
 const-string v2,"android.speech.action.RECOGNIZE_SPEECH"
 invoke-direct {v1,v2},Landroid/content/Intent;-><init>(Ljava/lang/String;)V
 const-string v2,"android.speech.extra.LANGUAGE_MODEL"
 const-string v3,"free_form"
 invoke-virtual {v1,v2,v3},Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
 const-string v2,"android.speech.extra.LANGUAGE"
 iget v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 const/4 v3,0x1
 if-ne v0,v3,:my
 const-string v3,"en-US"
 goto :lang
 :my
 const-string v3,"my-MM"
 :lang
 invoke-virtual {v1,v2,v3},Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
 const-string v2,"android.speech.extra.PREFER_OFFLINE"
 const-string v3,"appearance"
 const/4 v0,0x0
 invoke-virtual {p0,v3,v0},Landroid/inputmethodservice/InputMethodService;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
 move-result-object v3
 const-string v0,"offlineVoice"
 const/4 v2,0x0
 invoke-interface {v3,v0,v2},Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
 move-result v3
 const-string v2,"android.speech.extra.PREFER_OFFLINE"
 invoke-virtual {v1,v2,v3},Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;
 const/4 v3,0x1
 iput-boolean v3,p0,Lorg/thakhin/keyboard/KeyboardService;->listening:Z
 iget-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->recognizer:Landroid/speech/SpeechRecognizer;
 invoke-virtual {v0,v1},Landroid/speech/SpeechRecognizer;->startListening(Landroid/content/Intent;)V
 const-string v0,"Listening… tap microphone again to stop."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 :try_end
 return-void
 .catch Ljava/lang/Exception; {:try_start .. :try_end} :failed
 :failed
 move-exception v0
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->stopVoice()V
 const-string v0,"Voice typing unavailable on this device."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 return-void
.end method
.method public stopVoice()V
 .locals 2
 const/4 v0,0x0
 iput-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->listening:Z
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->activeVoiceListener:Lorg/thakhin/keyboard/VoiceListener;
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->recognizer:Landroid/speech/SpeechRecognizer;
 if-eqz v1,:done
 const/4 v0,0x0
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->recognizer:Landroid/speech/SpeechRecognizer;
 :cancel_start
 invoke-virtual {v1},Landroid/speech/SpeechRecognizer;->cancel()V
 :cancel_end
 goto :destroy
 .catch Ljava/lang/Exception; {:cancel_start .. :cancel_end} :cancel_fail
 :cancel_fail
 move-exception v0
 :destroy
 :destroy_start
 invoke-virtual {v1},Landroid/speech/SpeechRecognizer;->destroy()V
 :destroy_end
 goto :done
 .catch Ljava/lang/Exception; {:destroy_start .. :destroy_end} :destroy_fail
 :destroy_fail
 move-exception v0
 :done
 return-void
.end method
.method public voiceResult(Ljava/lang/String;)V
 .locals 2
 iget-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->listening:Z
 if-eqz v0,:done
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
 move-result-object v0
 if-eqz v0,:done
 const/4 v1,0x1
 invoke-interface {v0,p1,v1},Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
 :done
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->stopVoice()V
 return-void
.end method
.method public voiceError()V
 .locals 1
 iget-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->listening:Z
 if-eqz v0,:done
 const-string v0,"No speech result. Check installed language / voice service."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 :done
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->stopVoice()V
 return-void
.end method

.method public isEnglish()Z
 .locals 2
 iget v0,p0,Lorg/thakhin/keyboard/KeyboardService;->mode:I
 const/4 v1,0x1
 if-ne v0,v1,:no
 return v1
 :no
 const/4 v0,0x0
 return v0
.end method
.method public shortcutAllowed()Z
 .locals 4
 iget-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->privateField:Z
 if-nez v0,:no
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->isEnglish()Z
 move-result v0
 if-eqz v0,:no
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;
 move-result-object v0
 if-eqz v0,:no
 iget v1,v0,Landroid/view/inputmethod/EditorInfo;->inputType:I
 and-int/lit8 v2,v1,0xf
 const/4 v3,0x1
 if-ne v2,v3,:no
 and-int/lit16 v2,v1,0xff0
 const/16 v3,0x10
 if-eq v2,v3,:no
 const/16 v3,0x20
 if-eq v2,v3,:no
 const/16 v3,0xd0
 if-eq v2,v3,:no
 const/4 v0,0x1
 return v0
 :no
 const/4 v0,0x0
 return v0
.end method
.method public expandShortcut(Landroid/view/inputmethod/InputConnection;)Z
 .locals 5
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->shortcutAllowed()Z
 move-result v0
 if-eqz v0,:no
 const/16 v0,0x18
 const/4 v1,0x0
 invoke-interface {p1,v0,v1},Landroid/view/inputmethod/InputConnection;->getTextBeforeCursor(II)Ljava/lang/CharSequence;
 move-result-object v0
 if-eqz v0,:no
 invoke-interface {v0},Ljava/lang/CharSequence;->toString()Ljava/lang/String;
 move-result-object v0
 invoke-virtual {v0},Ljava/lang/String;->isEmpty()Z
 move-result v1
 if-nez v1,:no
 invoke-virtual {v0},Ljava/lang/String;->length()I
 move-result v1
 add-int/lit8 v1,v1,-0x1
 invoke-virtual {v0,v1},Ljava/lang/String;->charAt(I)C
 move-result v1
 invoke-static {v1},Ljava/lang/Character;->isWhitespace(C)Z
 move-result v1
 if-nez v1,:no
 const-string v1,"\\s+"
 invoke-virtual {v0,v1},Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
 move-result-object v0
 array-length v1,v0
 if-lez v1,:no
 add-int/lit8 v1,v1,-0x1
 aget-object v0,v0,v1
 invoke-static {v0},Lorg/thakhin/keyboard/SwipeWords;->shortcut(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v1
 if-eqz v1,:no
 invoke-virtual {v0},Ljava/lang/String;->length()I
 move-result v0
 const/4 v2,0x0
 invoke-interface {p1,v0,v2},Landroid/view/inputmethod/InputConnection;->deleteSurroundingText(II)Z
 move-result v0
 if-eqz v0,:no
 const-string v0," "
 invoke-virtual {v1,v0},Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v1
 const/4 v0,0x1
 invoke-interface {p1,v1,v0},Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
 return v0
 :no
 const/4 v0,0x0
 return v0
.end method
.method public commitSwipe(Ljava/lang/String;)V
 .locals 3
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->shortcutAllowed()Z
 move-result v0
 if-eqz v0,:done
 invoke-static {p1},Lorg/thakhin/keyboard/SwipeWords;->resolve(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v0
 if-nez v0,:commit
 const-string v0,"Swipe not recognized. Tap letters instead."
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 return-void
 :commit
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
 move-result-object v1
 if-eqz v1,:done
 const-string v2," "
 invoke-virtual {v0,v2},Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v0
 const/4 v2,0x1
 invoke-interface {v1,v0,v2},Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
 :done
 return-void
.end method
.method public keyAt(FF)Ljava/lang/String;
 .locals 11
 iget-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->root:Landroid/widget/LinearLayout;
 const/4 v1,0x0
 :outer
 invoke-virtual {v0},Landroid/widget/LinearLayout;->getChildCount()I
 move-result v2
 if-ge v1,v2,:none
 invoke-virtual {v0,v1},Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;
 move-result-object v2
 instance-of v3,v2,Landroid/widget/LinearLayout;
 if-eqz v3,:outer_next
 check-cast v2,Landroid/widget/LinearLayout;
 const/4 v3,0x0
 :inner
 invoke-virtual {v2},Landroid/widget/LinearLayout;->getChildCount()I
 move-result v4
 if-ge v3,v4,:outer_next
 invoke-virtual {v2,v3},Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;
 move-result-object v4
 const/4 v5,0x2
 new-array v5,v5,[I
 invoke-virtual {v4,v5},Landroid/view/View;->getLocationOnScreen([I)V
 const/4 v6,0x0
 aget v6,v5,v6
 int-to-float v7,v6
 cmpg-float v8,p1,v7
 if-ltz v8,:inner_next
 invoke-virtual {v4},Landroid/view/View;->getWidth()I
 move-result v8
 add-int/2addr v8,v6
 int-to-float v8,v8
 cmpl-float v8,p1,v8
 if-gtz v8,:inner_next
 const/4 v6,0x1
 aget v6,v5,v6
 int-to-float v7,v6
 cmpg-float v8,p2,v7
 if-ltz v8,:inner_next
 invoke-virtual {v4},Landroid/view/View;->getHeight()I
 move-result v8
 add-int/2addr v8,v6
 int-to-float v8,v8
 cmpl-float v8,p2,v8
 if-gtz v8,:inner_next
 invoke-virtual {v4},Landroid/view/View;->getTag()Ljava/lang/Object;
 move-result-object v4
 instance-of v5,v4,Ljava/lang/String;
 if-eqz v5,:inner_next
 check-cast v4,Ljava/lang/String;
 const-string v5,"[A-Za-z]"
 invoke-virtual {v4,v5},Ljava/lang/String;->matches(Ljava/lang/String;)Z
 move-result v5
 if-eqz v5,:inner_next
 return-object v4
 :inner_next
 add-int/lit8 v3,v3,0x1
 goto :inner
 :outer_next
 add-int/lit8 v1,v1,0x1
 goto :outer
 :none
 const/4 v0,0x0
 return-object v0
.end method

.method public addSuggestions()V
 .locals 6
 new-instance v0,Landroid/widget/LinearLayout;
 invoke-direct {v0,p0},Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V
 const/4 v1,0x0
 invoke-virtual {v0,v1},Landroid/widget/LinearLayout;->setOrientation(I)V
 new-instance v1,Landroid/widget/Button;
 invoke-direct {v1,p0},Landroid/widget/Button;-><init>(Landroid/content/Context;)V
 iput-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->suggestionA:Landroid/widget/Button;
 new-instance v2,Landroid/widget/LinearLayout$LayoutParams;
 const/4 v3,0x0
 const/16 v4,0x2c
 invoke-virtual {p0,v4},Lorg/thakhin/keyboard/KeyboardService;->dp(I)I
 move-result v4
 const/high16 v5,0x3f800000
 invoke-direct {v2,v3,v4,v5},Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V
 new-instance v3,Lorg/thakhin/keyboard/KeyClick;
 const-string v4,"<SUG1>"
 invoke-direct {v3,p0,v4},Lorg/thakhin/keyboard/KeyClick;-><init>(Lorg/thakhin/keyboard/KeyboardService;Ljava/lang/String;)V
 invoke-virtual {v1,v3},Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V
 const/4 v3,0x0
 invoke-virtual {v1,v3},Landroid/widget/Button;->setAllCaps(Z)V
 invoke-virtual {v0,v1,v2},Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
 new-instance v1,Landroid/widget/Button;
 invoke-direct {v1,p0},Landroid/widget/Button;-><init>(Landroid/content/Context;)V
 iput-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->suggestionB:Landroid/widget/Button;
 new-instance v2,Landroid/widget/LinearLayout$LayoutParams;
 const/4 v3,0x0
 const/16 v4,0x2c
 invoke-virtual {p0,v4},Lorg/thakhin/keyboard/KeyboardService;->dp(I)I
 move-result v4
 const/high16 v5,0x3f800000
 invoke-direct {v2,v3,v4,v5},Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V
 new-instance v3,Lorg/thakhin/keyboard/KeyClick;
 const-string v4,"<SUG2>"
 invoke-direct {v3,p0,v4},Lorg/thakhin/keyboard/KeyClick;-><init>(Lorg/thakhin/keyboard/KeyboardService;Ljava/lang/String;)V
 invoke-virtual {v1,v3},Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V
 const/4 v3,0x0
 invoke-virtual {v1,v3},Landroid/widget/Button;->setAllCaps(Z)V
 invoke-virtual {v0,v1,v2},Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
 new-instance v1,Landroid/widget/Button;
 invoke-direct {v1,p0},Landroid/widget/Button;-><init>(Landroid/content/Context;)V
 iput-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->suggestionC:Landroid/widget/Button;
 new-instance v2,Landroid/widget/LinearLayout$LayoutParams;
 const/4 v3,0x0
 const/16 v4,0x2c
 invoke-virtual {p0,v4},Lorg/thakhin/keyboard/KeyboardService;->dp(I)I
 move-result v4
 const/high16 v5,0x3f800000
 invoke-direct {v2,v3,v4,v5},Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V
 new-instance v3,Lorg/thakhin/keyboard/KeyClick;
 const-string v4,"<SUG3>"
 invoke-direct {v3,p0,v4},Lorg/thakhin/keyboard/KeyClick;-><init>(Lorg/thakhin/keyboard/KeyboardService;Ljava/lang/String;)V
 invoke-virtual {v1,v3},Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V
 const/4 v3,0x0
 invoke-virtual {v1,v3},Landroid/widget/Button;->setAllCaps(Z)V
 invoke-virtual {v0,v1,v2},Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
 const/16 v2,0x8
 invoke-virtual {v1,v2},Landroid/widget/Button;->setVisibility(I)V
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->root:Landroid/widget/LinearLayout;
 invoke-virtual {v1,v0},Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V
 return-void
.end method
.method private currentToken()Ljava/lang/String;
 .locals 4
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->shortcutAllowed()Z
 move-result v0
 if-eqz v0,:none
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
 move-result-object v0
 if-eqz v0,:none
 const/16 v1,0x18
 const/4 v2,0x0
 invoke-interface {v0,v1,v2},Landroid/view/inputmethod/InputConnection;->getTextBeforeCursor(II)Ljava/lang/CharSequence;
 move-result-object v0
 if-eqz v0,:none
 invoke-interface {v0},Ljava/lang/CharSequence;->toString()Ljava/lang/String;
 move-result-object v0
 const-string v1,"[A-Za-z]+$"
 invoke-static {v1},Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;
 move-result-object v1
 invoke-virtual {v1,v0},Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;
 move-result-object v0
 invoke-virtual {v0},Ljava/util/regex/Matcher;->find()Z
 move-result v1
 if-eqz v1,:none
 invoke-virtual {v0},Ljava/util/regex/Matcher;->group()Ljava/lang/String;
 move-result-object v0
 return-object v0
 :none
 const-string v0,""
 return-object v0
.end method
.method public updateSuggestions()V
 .locals 4
 iget-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->suggestionA:Landroid/widget/Button;
 if-eqz v0,:done
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->suggestionB:Landroid/widget/Button;
 if-eqz v1,:done
 const/4 v2,0x0
 invoke-virtual {v0,v2},Landroid/widget/Button;->setEnabled(Z)V
 invoke-virtual {v1,v2},Landroid/widget/Button;->setEnabled(Z)V
 iget-object v2,p0,Lorg/thakhin/keyboard/KeyboardService;->suggestionC:Landroid/widget/Button;
 const/16 v3,0x8
 invoke-virtual {v2,v3},Landroid/widget/Button;->setVisibility(I)V
 const-string v2,"Thakhin • Offline"
 invoke-virtual {v0,v2},Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V
 const-string v2,"MY / EN"
 invoke-virtual {v1,v2},Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V
 iget-boolean v2,p0,Lorg/thakhin/keyboard/KeyboardService;->pendingE:Z
 if-eqz v2,:token
 const-string v2,"ေ → ဗျည်းရွေးပါ"
 invoke-virtual {v0,v2},Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V
 return-void
 :token
 invoke-direct {p0},Lorg/thakhin/keyboard/KeyboardService;->currentToken()Ljava/lang/String;
 move-result-object v2
 iput-object v2,p0,Lorg/thakhin/keyboard/KeyboardService;->token:Ljava/lang/String;
 invoke-static {v2},Lorg/thakhin/keyboard/ClassicWords;->options(Ljava/lang/String;)[Ljava/lang/String;
 move-result-object v2
 if-eqz v2,:done
 const/4 v3,0x0
 aget-object v3,v2,v3
 iput-object v3,p0,Lorg/thakhin/keyboard/KeyboardService;->wordA:Ljava/lang/String;
 invoke-virtual {v0,v3},Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V
 const/4 v3,0x1
 invoke-virtual {v0,v3},Landroid/widget/Button;->setEnabled(Z)V
 aget-object v0,v2,v3
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->wordB:Ljava/lang/String;
 invoke-virtual {v1,v0},Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V
 invoke-virtual {v1,v3},Landroid/widget/Button;->setEnabled(Z)V
 array-length v0,v2
 const/4 v1,0x3
 if-lt v0,v1,:done
 const/4 v0,0x2
 aget-object v0,v2,v0
 iput-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->wordC:Ljava/lang/String;
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->suggestionC:Landroid/widget/Button;
 invoke-virtual {v1,v0},Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V
 const/4 v0,0x0
 invoke-virtual {v1,v0},Landroid/widget/Button;->setVisibility(I)V
 const/4 v0,0x1
 invoke-virtual {v1,v0},Landroid/widget/Button;->setEnabled(Z)V
 :done
 return-void
.end method
.method public pickSuggestion(I)V
 .locals 5
 invoke-direct {p0},Lorg/thakhin/keyboard/KeyboardService;->currentToken()Ljava/lang/String;
 move-result-object v0
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->token:Ljava/lang/String;
 invoke-virtual {v0,v1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:done
 const/4 v1,0x1
 if-ne p1,v1,:b
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->wordA:Ljava/lang/String;
 goto :word
 :b
 const/4 v1,0x2
 if-ne p1,v1,:c
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->wordB:Ljava/lang/String;
 goto :word
 :c
 iget-object v1,p0,Lorg/thakhin/keyboard/KeyboardService;->wordC:Ljava/lang/String;
 :word
 if-eqz v1,:done
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
 move-result-object v2
 if-eqz v2,:done
 invoke-virtual {v0},Ljava/lang/String;->length()I
 move-result v3
 const/4 v4,0x0
 invoke-interface {v2,v3,v4},Landroid/view/inputmethod/InputConnection;->deleteSurroundingText(II)Z
 move-result v3
 if-eqz v3,:done
 const-string v3," "
 invoke-virtual {v1,v3},Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v1
 const/4 v3,0x1
 invoke-interface {v2,v1,v3},Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
 :done
 return-void
.end method

.method public stack(Ljava/lang/String;)Z
 .locals 5
 invoke-static {p1},Lorg/thakhin/keyboard/Composer;->isBase(Ljava/lang/String;)Z
 move-result v0
 if-eqz v0,:no
 iget-boolean v0,p0,Lorg/thakhin/keyboard/KeyboardService;->privateField:Z
 if-nez v0,:no
 invoke-virtual {p0},Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
 move-result-object v0
 if-eqz v0,:no
 const/4 v1,0x1
 const/4 v2,0x0
 invoke-interface {v0,v1,v2},Landroid/view/inputmethod/InputConnection;->getTextBeforeCursor(II)Ljava/lang/CharSequence;
 move-result-object v2
 if-eqz v2,:double
 invoke-interface {v2},Ljava/lang/CharSequence;->toString()Ljava/lang/String;
 move-result-object v2
 const-string v3,"္"
 invoke-virtual {v3,v2},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v4
 if-nez v4,:commit
 invoke-static {v2},Lorg/thakhin/keyboard/Composer;->isBase(Ljava/lang/String;)Z
 move-result v4
 if-eqz v4,:double
 invoke-virtual {v3,p1},Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
 move-result-object p1
 goto :commit
 :double
 const-string v3,"္"
 invoke-virtual {p1,v3},Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v3
 invoke-virtual {v3,p1},Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
 move-result-object p1
 :commit
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->finishCluster()V
 invoke-interface {v0,p1,v1},Landroid/view/inputmethod/InputConnection;->commitText(Ljava/lang/CharSequence;I)Z
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->updateSuggestions()V
 const/4 v0,0x1
 return v0
 :hint
 const-string v0,"ဗျည်းအရင်ရိုက်ပြီး ဆင့်မည့်ဗျည်းကို ဖိထားပါ"
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 const/4 v0,0x1
 return v0
 :no
 const/4 v0,0x0
 return v0
.end method

.method public isCurrentVoiceListener(Lorg/thakhin/keyboard/VoiceListener;)Z
 .locals 2
 iget-object v0,p0,Lorg/thakhin/keyboard/KeyboardService;->activeVoiceListener:Lorg/thakhin/keyboard/VoiceListener;
 if-ne v0,p1,:no
 iget-boolean v1,p0,Lorg/thakhin/keyboard/KeyboardService;->listening:Z
 return v1
 :no
 const/4 v0,0x0
 return v0
.end method
.method public voiceFailure(I)V
 .locals 2
 const/16 v0,0x9
 if-ne p1,v0,:lang
 const-string v0,"Microphone permission required. Open Thakhin setup."
 goto :report
 :lang
 const/16 v0,0xc
 if-eq p1,v0,:unsupported
 const/16 v0,0xd
 if-ne p1,v0,:network
 :unsupported
 const-string v0,"Speech language unavailable. Install Burmese speech support or choose English."
 goto :report
 :network
 const/4 v0,0x1
 if-eq p1,v0,:net
 const/4 v0,0x2
 if-ne p1,v0,:empty
 :net
 const-string v0,"Speech service network error. Check internet or the offline language model."
 goto :report
 :empty
 const-string v0,"No speech result. Try again or check Android Speech Services."
 :report
 invoke-virtual {p0,v0},Lorg/thakhin/keyboard/KeyboardService;->toast(Ljava/lang/String;)V
 invoke-virtual {p0},Lorg/thakhin/keyboard/KeyboardService;->stopVoice()V
 return-void
.end method
