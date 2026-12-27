package org.thakhin.keyboard;
/** Four compact rows; Shift and extra symbols preserve rare letters and Paḷi. */
final class MyanmarLayout {
    static final String[] MAIN={"ဆ|တ|န|မ|အ|ပ|က|င|သ|စ|ဟ","ေ|ျ|ိ|်|ါ|့|ြ|ု|ူ|း|ဒ","<SHIFT>|ဖ|ထ|ခ|လ|ဘ|ည|ာ|ယ|<DEL>","<NUM>|<LANG>|ဝ|<SPACE>|ရ|<ENTER>"};
    static final String[] SHIFT={"ဇ|ဗ|ဂ|ဃ|ဓ|ဈ|ဏ|ဋ|ဌ|ဍ|ဎ","ဲ|ီ|ံ|ွ|ှ|္|ဿ|ဥ|ဦ|ဧ|ဠ","<SHIFT>|ဉ|ဣ|ဤ|ဩ|ဪ|၌|၍|၏|<DEL>","<NUM>|<LANG>|င်္|<SPACE>|။|<ENTER>"};
    static final String[] EXTRA={"ဳ|ဴ|ဵ|ဨ|ၐ|ၑ|ၒ|ၓ|ဢ|၎|၎င်း","ၔ|ၕ|ၖ|ၗ|ၘ|ၙ|တ္တ|မ္မ|က္က|၊|။"};
    static String hint(String key){
        for(int r=0;r<MAIN.length;r++){String[] a=MAIN[r].split("\\|"),b=SHIFT[r].split("\\|");for(int i=0;i<a.length;i++)if(a[i].equals(key)&&!key.startsWith("<")&&!b[i].startsWith("<"))return b[i];}return "";
    }
}
