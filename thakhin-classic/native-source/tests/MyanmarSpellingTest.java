package org.thakhin.keyboard;
import java.io.*;
import java.util.*;
public final class MyanmarSpellingTest {
 private static int n=0;
 private static void eq(Object expected,Object actual){n++;if(!Objects.equals(expected,actual))throw new AssertionError("Expected "+expected+" got "+actual);}
 private static void yes(boolean b){n++;if(!b)throw new AssertionError("Expected true");}
 private static MyanmarSpelling.Choice first(MyanmarSpelling sp,String text){return sp.complete(text,3).get(0);}
 private static boolean has(MyanmarSpelling sp,String prefix,String target){for(MyanmarSpelling.Choice c:sp.complete(prefix,3))if(c.label.equals(target))return true;return false;}
 public static void main(String[] args)throws Exception{
  MyanmarSpelling sp=new MyanmarSpelling(new InputStreamReader(new FileInputStream("app/src/main/assets/myanmar-lexicon.tsv"),java.nio.charset.StandardCharsets.UTF_8));
  yes(sp.size()>44000);
  eq("မေတ္တာ",first(sp,"မေ").label);eq("တ္တာ",first(sp,"မေ").insert);
  eq("စေတနာ",first(sp,"စေ").label);
  yes(has(sp,"နေ","နေကောင်းလား"));yes(has(sp,"အလိုအလျောက်","အလိုအလျောက်ပြင်"));
  eq("မင်္ဂလာပါ",first(sp,"မင်ဂလာပါ").label);yes(first(sp,"မင်ဂလာပါ").correction);eq("မင်ဂလာပါ",first(sp,"မင်ဂလာပါ").expected);
  eq("မင်္ဂလာပါ",sp.autoCorrect("မင်ဂလာပါ"));eq("ကျေးဇူးတင်ပါတယ်",sp.autoCorrect("ကျေးဇူတင်ပါတယ်"));
  eq("စေတနာ",sp.autoCorrect("စေတဏာ"));eq("နေကောင်းလား",sp.autoCorrect("နေကောင်လား"));
  eq(null,sp.autoCorrect("မင်္ဂလာပါ"));eq(null,sp.autoCorrect("ကဏ္ဍာ"));eq(null,sp.autoCorrect("အမှန်မင်ဂလာပါ"));eq(null,sp.autoCorrect("တောင်းပန်ပါဒယ်"));
  eq("မင်ဂလာပါ",MyanmarSpelling.tail("hello။ မင်ဂလာပါ"));
  yes(has(sp,"ကျေးဇူး","ကျေးဇူးတင်ပါတယ်"));
  eq("👋",MyanmarSpelling.emoji("မင်္ဂလာ")[0]);eq("❤️",MyanmarSpelling.emoji("ချစ်")[0]);eq("🙏",MyanmarSpelling.emoji("ကျေးဇူး")[0]);
  yes(sp.complete("ကျွန်တော် ",3).size()==3);
  eq("စေတနာ",first(sp,"စာ စေ").label);
  System.out.println("MyanmarSpellingTest: "+n+" checks passed; "+sp.size()+" local entries");
 }
}
