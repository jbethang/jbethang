.class public Lorg/thakhin/keyboard/SwipeWords;
.super Ljava/lang/Object;
.method public static shortcut(Ljava/lang/String;)Ljava/lang/String;
 .locals 2
 invoke-virtual {p0},Ljava/lang/String;->toLowerCase()Ljava/lang/String;
 move-result-object p0
 const-string v0,"metta"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:metta_done
 const-string v0,"မေတ္တာ"
 return-object v0
 :metta_done
 const-string v0,"cetana"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:setana
 const-string v0,"စေတနာ"
 return-object v0
 :setana
 const-string v0,"setana"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:cetana_done
 const-string v0,"စေတနာ"
 return-object v0
 :cetana_done
 const-string v0,"hi"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:s0
 const-string v0,"hello"
 return-object v0
 :s0
 const-string v0,"ne"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:s1
 const-string v0,"နေကောင်းလား"
 return-object v0
 :s1
 const-string v0,"gm"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:s2
 const-string v0,"good morning"
 return-object v0
 :s2
 const-string v0,"gn"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:s3
 const-string v0,"good night"
 return-object v0
 :s3
 const-string v0,"ty"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:s4
 const-string v0,"thank you"
 return-object v0
 :s4
 const-string v0,"thx"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:s5
 const-string v0,"thanks"
 return-object v0
 :s5
 const-string v0,"mgl"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:s6
 const-string v0,"မင်္ဂလာပါ"
 return-object v0
 :s6
 const-string v0,"kzt"
 invoke-virtual {v0,p0},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:s7
 const-string v0,"ကျေးဇူးတင်ပါတယ်"
 return-object v0
 :s7
 const/4 v0,0x0
 return-object v0
.end method
.method public static collapse(Ljava/lang/String;)Ljava/lang/String;
 .locals 5
 invoke-virtual {p0},Ljava/lang/String;->toLowerCase()Ljava/lang/String;
 move-result-object p0
 new-instance v0,Ljava/lang/StringBuilder;
 invoke-direct {v0},Ljava/lang/StringBuilder;-><init>()V
 const/4 v1,0x0
 const/4 v2,-0x1
 :loop
 invoke-virtual {p0},Ljava/lang/String;->length()I
 move-result v3
 if-ge v1,v3,:done
 invoke-virtual {p0,v1},Ljava/lang/String;->charAt(I)C
 move-result v3
 if-eq v2,v3,:next
 invoke-virtual {v0,v3},Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;
 move v2,v3
 :next
 add-int/lit8 v1,v1,0x1
 goto :loop
 :done
 invoke-virtual {v0},Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
 move-result-object v0
 return-object v0
.end method
.method public static resolve(Ljava/lang/String;)Ljava/lang/String;
 .locals 11
 invoke-static {p0},Lorg/thakhin/keyboard/SwipeWords;->collapse(Ljava/lang/String;)Ljava/lang/String;
 move-result-object p0
 invoke-virtual {p0},Ljava/lang/String;->length()I
 move-result v0
 if-lez v0,:no
 const-string v0,"hello help hi how are you good morning night thank thanks please welcome today tomorrow keyboard myanmar message love yes no set settings test work home happy friend world have nice day cool okay see later sorry fine great time school phone computer right left"
 const-string v1," "
 invoke-virtual {v0,v1},Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
 move-result-object v0
 const/4 v1,0x0
 const/4 v2,-0x1
 const/4 v3,0x0
 :loop
 array-length v4,v0
 if-ge v3,v4,:done
 aget-object v4,v0,v3
 invoke-static {v4},Lorg/thakhin/keyboard/SwipeWords;->collapse(Ljava/lang/String;)Ljava/lang/String;
 move-result-object v5
 invoke-virtual {p0,v5},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v6
 if-nez v6,:exact
 const/4 v6,0x0
 invoke-virtual {p0,v6},Ljava/lang/String;->charAt(I)C
 move-result v7
 invoke-virtual {v5,v6},Ljava/lang/String;->charAt(I)C
 move-result v6
 if-ne v7,v6,:next
 invoke-virtual {p0},Ljava/lang/String;->length()I
 move-result v6
 add-int/lit8 v6,v6,-0x1
 invoke-virtual {p0,v6},Ljava/lang/String;->charAt(I)C
 move-result v6
 invoke-virtual {v5},Ljava/lang/String;->length()I
 move-result v7
 add-int/lit8 v7,v7,-0x1
 invoke-virtual {v5,v7},Ljava/lang/String;->charAt(I)C
 move-result v7
 if-ne v6,v7,:next
 const/4 v6,0x0
 const/4 v7,0x0
 :sub
 invoke-virtual {v5},Ljava/lang/String;->length()I
 move-result v8
 if-ge v6,v8,:score
 invoke-virtual {v5,v6},Ljava/lang/String;->charAt(I)C
 move-result v8
 invoke-virtual {p0,v8,v7},Ljava/lang/String;->indexOf(II)I
 move-result v7
 if-ltz v7,:next
 add-int/lit8 v7,v7,0x1
 add-int/lit8 v6,v6,0x1
 goto :sub
 :score
 invoke-virtual {v5},Ljava/lang/String;->length()I
 move-result v6
 if-le v6,v2,:next
 move v2,v6
 move-object v1,v4
 :next
 add-int/lit8 v3,v3,0x1
 goto :loop
 :exact
 return-object v4
 :done
 return-object v1
 :no
 const/4 v0,0x0
 return-object v0
.end method
