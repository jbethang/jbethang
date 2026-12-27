package org.thakhin.keyboard;
import java.util.*;
public class MyanmarSwipeTest{
 static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
 static void rank(String word,String... keys){String[] out=MyanmarGlideMatcher.rank(Arrays.asList(keys));check(out.length>0&&out[0].equals(word),word+" -> "+Arrays.toString(out));}
 public static void main(String[] args){
  rank("နေ","ေ","န");rank("နေ","န","ေ");rank("မေတ္တာ","ေ","မ","တ","္","တ","ာ");rank("မေတ္တာ","မ","ေ","တ္တ","ာ");rank("မေတ္တာ","ေ","မ","တ","ာ");rank("စေတနာ","ေ","စ","တ","န","ာ");rank("ကဏ္ဍာ","က","ဏ","္","ဍ","ာ");rank("ခန္ဓာ","ခ","န","္","ဓ","ာ");
  rank("မေတ္တာ","ေ","မ","အ","တ","္","တ","ာ");
  check(MyanmarGlideMatcher.rank(Arrays.asList("မ")).length==0,"tap");
  check(MyanmarGlideMatcher.literal(Arrays.asList("ေ","န")).equals("နေ"),"vowel first fallback");
  check(MyanmarLexicon.complete("အလိုအလျောက်").stream().anyMatch(c->c.append.equals("ပြင်")),"context completion");
  check(MyanmarLexicon.complete("မေ").stream().anyMatch(c->c.label.equals("မေတ္တာ")&&c.append.equals("တ္တာ")),"prefix completion");
  check(MyanmarLayout.MAIN.length==4&&MyanmarLayout.SHIFT.length==4,"compact rows");
  Set<String> keys=new HashSet<>();for(String[] a:new String[][]{MyanmarLayout.MAIN,MyanmarLayout.SHIFT,MyanmarLayout.EXTRA})for(String row:a)keys.addAll(Arrays.asList(row.split("\\|")));
  for(String k:new String[]{"ဆ","တ","န","မ","အ","ပ","က","င","သ","စ","ဟ","ေ","ျ","်","ါ","ာ","္","ဏ","ဍ","ဓ","ဝ","ရ","တ္တ","မ္မ","၊","။","<LANG>","<SPACE>"})check(keys.contains(k),"missing "+k);
  System.out.println(MyanmarLexicon.WORDS.size()+" local words; Myanmar swipe, intermediate keys, stacked Pali, contextual completions and layout checks passed.");
 }
}
