.class public Lorg/thakhin/keyboard/Composer;
.super Ljava/lang/Object;
.method public static isBase(Ljava/lang/String;)Z
 .locals 3
 invoke-virtual {p0},Ljava/lang/String;->length()I
 move-result v0
 const/4 v1,0x1
 if-ne v0,v1,:no
 const/4 v0,0x0
 invoke-virtual {p0,v0},Ljava/lang/String;->charAt(I)C
 move-result v0
 const/16 v1,0x1000
 if-lt v0,v1,:no
 const/16 v1,0x102a
 if-gt v0,v1,:no
 const/4 v0,0x1
 return v0
 :no
 const/4 v0,0x0
 return v0
.end method
.method public static isMyanmar(Ljava/lang/String;)Z
 .locals 2
 invoke-static {p0},Lorg/thakhin/keyboard/Composer;->isBase(Ljava/lang/String;)Z
 move-result v0
 if-nez v0,:yes
 const-string v0,"ါာိီုူေဲံ့း္်ျြွှ"
 invoke-virtual {v0,p0},Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
 move-result v0
 return v0
 :yes
 const/4 v0,0x1
 return v0
.end method
.method public static hasBase(Ljava/lang/String;)Z
 .locals 4
 const/4 v0,0x0
 :loop
 invoke-virtual {p0},Ljava/lang/String;->length()I
 move-result v1
 if-ge v0,v1,:no
 invoke-virtual {p0,v0},Ljava/lang/String;->charAt(I)C
 move-result v1
 const/16 v2,0x1000
 if-lt v1,v2,:next
 const/16 v2,0x102a
 if-le v1,v2,:yes
 :next
 add-int/lit8 v0,v0,0x1
 goto :loop
 :yes
 const/4 v0,0x1
 return v0
 :no
 const/4 v0,0x0
 return v0
.end method
.method public static order(Ljava/lang/String;)Ljava/lang/String;
 .locals 9
 invoke-virtual {p0},Ljava/lang/String;->toCharArray()[C
 move-result-object v0
 const/4 v1,-0x1
 const/4 v2,0x0
 array-length v3,v0
 :scan
 if-ge v2,v3,:rank
 aget-char v4,v0,v2
 const/16 v5,0x1000
 if-lt v4,v5,:scan_next
 const/16 v5,0x102a
 if-gt v4,v5,:scan_next
 move v1,v2
 :scan_next
 add-int/lit8 v2,v2,0x1
 goto :scan
 :rank
 add-int/lit8 v1,v1,0x1
 const-string v2,"ျြွှေါာိီဲုူံ့်း"
 move v4,v1
 :outer
 if-ge v4,v3,:end
 add-int/lit8 v5,v4,0x1
 :inner
 if-ge v5,v3,:next_outer
 aget-char v6,v0,v4
 aget-char v7,v0,v5
 invoke-virtual {v2,v6},Ljava/lang/String;->indexOf(I)I
 move-result v8
 if-ltz v8,:end
 invoke-virtual {v2,v7},Ljava/lang/String;->indexOf(I)I
 move-result p0
 if-ltz p0,:end
 if-le v8,p0,:inside_next
 aput-char v7,v0,v4
 aput-char v6,v0,v5
 :inside_next
 add-int/lit8 v5,v5,0x1
 goto :inner
 :next_outer
 add-int/lit8 v4,v4,0x1
 goto :outer
 :end
 new-instance v1,Ljava/lang/String;
 invoke-direct {v1,v0},Ljava/lang/String;-><init>([C)V
 return-object v1
.end method
