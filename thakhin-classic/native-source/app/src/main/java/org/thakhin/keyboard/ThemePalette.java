package org.thakhin.keyboard;

public final class ThemePalette {
    public final int id,bg,endBg,key,action,ink,accent,enter,enterInk,pattern,radius;
    public final String name,group;
    private ThemePalette(int id,String name,String group,int bg,int endBg,int key,int action,int ink,int accent,int enter,int enterInk,int pattern,int radius){
        this.id=id;this.name=name;this.group=group;this.bg=bg;this.endBg=endBg;this.key=key;this.action=action;this.ink=ink;this.accent=accent;this.enter=enter;this.enterInk=enterInk;this.pattern=pattern;this.radius=radius;
    }
    private static final ThemePalette[] ALL={
        new ThemePalette(0,"System","Everyday",0xffe4e8ed,0xffdde4eb,0xffffffff,0xffcdd9e9,0xff24313b,0xff0f766e,0xff0f766e,0xffffffff,0,8),
        new ThemePalette(1,"Porcelain","Everyday",0xfff1f1f4,0xffdedfe5,0xffffffff,0xffd0d5df,0xff252b35,0xff355c8e,0xff345f9a,0xffffffff,0,8),
        new ThemePalette(2,"Graphite","Everyday",0xff1d2530,0xff111820,0xff323d49,0xff435267,0xfff2f6fa,0xff90b9ef,0xff7fc2ff,0xff13263e,0,9),
        new ThemePalette(3,"Mint","Everyday",0xffd8efe7,0xffb8dacf,0xfff3fbf7,0xffc4e5d8,0xff244c40,0xff217368,0xff26786f,0xffffffff,0,10),
        new ThemePalette(4,"Night Orbit","Cosmos",0xff141f3b,0xff191634,0xff293651,0xff394569,0xfff0f6ff,0xff75d5ed,0xff00ba9b,0xff071e29,2,5),
        new ThemePalette(5,"Golden Weave","Heritage",0xffc7a268,0xff775031,0xfffff3d7,0xffe5be80,0xff513719,0xff8b542b,0xff8c4d30,0xffffffff,1,7),
        new ThemePalette(6,"Rose Petal","Everyday",0xfff0cbdc,0xffe9a8c7,0xfffff6fa,0xfff6d9e5,0xff60374c,0xffa04a70,0xffa94e70,0xffffffff,0,11),
        new ThemePalette(7,"Royal Indigo","Heritage",0xff182947,0xff102039,0xff263c60,0xff344f79,0xfff9f3e4,0xfff2c978,0xffdbab53,0xff322207,1,7),
        new ThemePalette(8,"Lantern Glow","Heritage",0xff563238,0xff261927,0xff51323f,0xff704354,0xfffff2d2,0xfff9bc69,0xffe57247,0xff291d17,3,8),
        new ThemePalette(9,"Nebula Arcade","Cosmos",0xff291a4b,0xff14182d,0xff41325e,0xff523f7b,0xffeeedff,0xffa4f4da,0xff4fd0cf,0xff13262e,2,4),
        new ThemePalette(10,"Moonstone","Cosmos",0xffc5d3dd,0xffa3bacb,0xfff3f7fa,0xffd7e0e9,0xff213b54,0xff357ab7,0xff326da7,0xffffffff,2,4),
        new ThemePalette(11,"Peach Paw","Cozy",0xfff0d1bc,0xffe7bca6,0xfffff7ee,0xfff0d1bd,0xff5b4438,0xffb96c51,0xffad6147,0xffffffff,4,11),
        new ThemePalette(12,"Sage Garden","Cozy",0xffd9dfc0,0xffaebf93,0xfff6f7e8,0xffdce0be,0xff3e4c39,0xff51764f,0xff4c7148,0xffffffff,4,11),
        new ThemePalette(13,"Tea House","Cozy",0xff1e665b,0xff123f3e,0xfffff2d8,0xffead09b,0xff3d4537,0xffe4b777,0xff9d492e,0xffffffff,5,8),
        new ThemePalette(14,"Honey Gold","Heritage",0xffd69d40,0xffb56c32,0xfffff3ce,0xffffdf9d,0xff593510,0xff843f27,0xffa74627,0xffffffff,1,8),
        new ThemePalette(15,"Arsenal","Sport",0xfff3dadc,0xfff8edef,0xffffffff,0xfff3bdc0,0xff42232c,0xffb32240,0xffbd2440,0xffffffff,0,8),
        new ThemePalette(16,"Manchester City","Sport",0xffcde4f2,0xffe5f1f7,0xfffcfeff,0xffa6d5eb,0xff284b64,0xff235c88,0xff287ca8,0xffffffff,0,8),
        new ThemePalette(17,"Liverpool","Sport",0xfff3dce1,0xffeac4cd,0xfffffafb,0xffeac1c9,0xff572133,0xffa0193c,0xffa9183d,0xffffffff,0,9),
        new ThemePalette(18,"Chelsea","Sport",0xffd1ddec,0xffb1c8e8,0xfff6f9fe,0xffbfd2ed,0xff233d68,0xff2b5f9d,0xff285d9c,0xffffffff,0,8),
        new ThemePalette(19,"Warm Sunrise","Everyday",0xfff5cea3,0xffe8a07d,0xfffff4df,0xfff1c3a5,0xff5b392e,0xff9c4e35,0xffa54b36,0xffffffff,0,10),
        new ThemePalette(20,"Sea Glass","Everyday",0xffdcecf0,0xffb3d5df,0xfff1fafc,0xffc5e2e9,0xff315060,0xff317482,0xff276e7d,0xffffffff,0,9),
        new ThemePalette(21,"Manchester United","Sport",0xfff1d5d6,0xffeac4c3,0xfffffafa,0xffecc0be,0xff492425,0xffad1f24,0xffb91f25,0xffffffff,0,8),
        new ThemePalette(22,"Kachin · ကချင်","Ethnic flags",0xffd3e7d8,0xffa9c9ad,0xfff7fbf5,0xffd6e5cc,0xff203c2b,0xff24623d,0xff9f2336,0xffffffff,0,8),
        new ThemePalette(23,"Kayah · ကယား","Ethnic flags",0xfff3dce2,0xffd0ddef,0xfffffbfc,0xffd8e0f0,0xff2c3450,0xff334d8a,0xffaf2437,0xffffffff,0,8),
        new ThemePalette(24,"Karen · ကရင်","Ethnic flags",0xffd6e4f4,0xffecd0d6,0xfff5f9ff,0xffd7e2ee,0xff243a53,0xff264e85,0xff9e2034,0xffffffff,0,8),
        new ThemePalette(25,"Chin · ချင်း","Ethnic flags",0xffdbe5fa,0xffbbd8c7,0xfff7faff,0xffcbded0,0xff24364e,0xff124d8b,0xffa62238,0xffffffff,0,8),
        new ThemePalette(26,"Mon · မွန်","Ethnic flags",0xffffedd1,0xffebc48a,0xfffff9ea,0xffebd7a8,0xff542d20,0xff8b291c,0xffa62528,0xffffffff,0,8),
        new ThemePalette(27,"ဗမာ (Burma)","Ethnic flags",0xffffe8ad,0xffb6d6ae,0xfffffaee,0xffd6e5b8,0xff343c24,0xff2f673c,0xffa32c32,0xffffffff,0,8),
        new ThemePalette(28,"Rakhine · ရခိုင်","Ethnic flags",0xffedf2fa,0xffe7c8d0,0xfffcfdff,0xffd9e0ed,0xff29374f,0xff235488,0xffa01f32,0xffffffff,0,8),
        new ThemePalette(29,"Shan · ရှမ်း","Ethnic flags",0xffffe9ac,0xffc0dbb4,0xfffffbeb,0xffdce8bd,0xff333d28,0xff356a3c,0xffaa2b32,0xffffffff,0,8)
    };
    public static int count(){return ALL.length;}
    public static int normalize(int id){return id>=0&&id<ALL.length?id:0;}
    public static ThemePalette get(int id,boolean systemDark){id=normalize(id);return id==0&&systemDark?ALL[2]:ALL[id];}
    public static String name(int id){return ALL[normalize(id)].name;}
    public static String group(int id){return ALL[normalize(id)].group;}
    public static int keyHeight(int preferred,boolean landscape){int h=Math.max(48,Math.min(64,preferred));return landscape?Math.max(40,Math.min(48,h-8)):h;}
    public static int keyboardRowHeight(int preferred,boolean landscape,int rows){int standard=keyHeight(preferred,landscape);return rows<=4?standard:Math.max(24,4*(standard+3)/rows-3);}
    public static int myKeyHeight(int preferred,boolean landscape){return Math.max(34,Math.min(56,keyHeight(preferred,landscape)-6));}
    public static int fontSize(int preferred){return Math.max(20,Math.min(30,preferred));}
    public static boolean themeAllowed(int id,boolean unlocked){return (flagIndex(id)<0&&id!=21)||unlocked;}
    public static int allowedTheme(int id,boolean unlocked){return themeAllowed(normalize(id),unlocked)?normalize(id):0;}
    public static boolean unlockChoice(String answer){return "သခင်".equals(answer);}
    public static float flagLogoScale(int id,boolean custom){return flagIndex(id)>=0&&!custom?.656f:.82f;}
    public static int flagIndex(int id){return id>=22&&id<=29?id-22:-1;}
    public String fanCode(){switch(id){case 15:return "ARS";case 16:return "MCI";case 17:return "LIV";case 18:return "CHE";case 21:return "MUN";default:return "";}}
    public static int[] groupIds(String group){int n=0;for(ThemePalette t:ALL)if(t.group.equals(group))n++;int[] out=new int[n];int i=0;for(ThemePalette t:ALL)if(t.group.equals(group))out[i++]=t.id;return out;}
}
