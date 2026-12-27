package org.thakhin.keyboard;

/** Stable local-only PUA assignments. Not part of Unicode's flag emoji repertoire. */
public final class EthnicFlags {
    static final int BASE=0xe100, COUNT=8;
    static final String EDITOR_MARKER="org.thakhin.keyboard.local.flags";
    static final String[] NAMES={"Kachin","Kayah","Karen","Chin","Mon","Burma","Rakhine","Shan"};
    static final String[] MY={"ကချင်","ကယား","ကရင်","ချင်း","မွန်","ဗမာ","ရခိုင်","ရှမ်း"};
    static final String[] TEXT={"🟥🟩 ကချင်","🟥⬜🟦 ကယား","🟥⬜🟦 ကရင်","🟦🟥🟩 ချင်း","🟥🟨 မွန်","🟨🟩🟥 ဗမာ","⬜🟦🟥 ရခိုင်","🟨🟩🟥⚪ ရှမ်း"};
    static String text(int n){if(!valid(n))throw new IllegalArgumentException();return TEXT[n];}
    static final String[] FILES={"kachin.jpg","kayah.png","karen.png","chin.png","mon.png","bamar.jpg","rakhine.png","shan.jpg"};
    static boolean valid(int n){return n>=0&&n<COUNT;}
    static int index(char c){int n=c-BASE;return valid(n)?n:-1;}
    static String character(int n){if(!valid(n))throw new IllegalArgumentException();return String.valueOf((char)(BASE+n));}
    static String mime(int n){return FILES[n].endsWith(".jpg")?"image/jpeg":"image/png";}
    static int fileIndex(String s){for(int n=0;n<COUNT;n++)if(FILES[n].equals(s))return n;return -1;}
    static boolean localEditor(String actualPackage,String editorPackage,String marker){return actualPackage!=null&&actualPackage.equals(editorPackage)&&EDITOR_MARKER.equals(marker);}
    private EthnicFlags(){}
}
