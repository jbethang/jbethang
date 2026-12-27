package org.thakhin.keyboard;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public class ExtraInputTest{
 static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
  EmojiCatalog emoji=new EmojiCatalog(new InputStreamReader(new FileInputStream("app/src/main/assets/emoji-catalog.tsv"),StandardCharsets.UTF_8));
  int count=0;Set<String> all=new HashSet<>();for(int g=0;g<emoji.groups.size();g++){int n=0;for(int i=0;i<emoji.pages(g);i++){List<String> page=emoji.page(g,i);check(!page.isEmpty()&&page.size()<=30,"page size");n+=page.size();all.addAll(page);}check(n==emoji.groups.get(g).size(),"page continuity");count+=n;}
  check(count==3972&&all.size()==count&&emoji.names.size()==10,"unicode count");
  for(String sample:new String[]{"😀","👍🏽","🇲🇲","❤️","⚽","🍎"})check(all.contains(sample),"missing "+sample);
  check(GlideMatcher.rank("helo")[0].equals("hello"),"hello");
  check(GlideMatcher.rank("world")[0].equals("world"),"world");
  check(GlideMatcher.rank("thaks")[0].equals("thanks"),"thanks");
  check(GlideMatcher.rank("metta")[0].equals("metta"),"metta");
  check(GlideMatcher.rank("a").length==0,"tap not swipe");
  check(ThemePalette.myKeyHeight(56,false)==40,"Myanmar row height");
  check(ThemePalette.fontSize(26)==26&&ThemePalette.fontSize(99)==30,"font bounds");
  System.out.println(count+" unique emoji across 10 categories and all pages; glide/fallback and font checks passed.");
 }
}
