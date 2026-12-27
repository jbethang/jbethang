package org.thakhin.keyboard;
import java.io.*;
import java.util.*;
public final class EnglishSpellingTest {
 private static int n=0;
 private static void eq(Object expected,Object observed){n++;if(!Objects.equals(expected,observed))throw new AssertionError("Expected "+expected+" got "+observed);}
 private static void yes(boolean b){n++;if(!b)throw new AssertionError("Expected true");}
 public static void main(String[] args)throws Exception{
  EnglishSpelling e=new EnglishSpelling(new InputStreamReader(new FileInputStream("app/src/main/assets/english-lexicon.txt"),java.nio.charset.StandardCharsets.UTF_8));
  yes(e.size()>75000);eq(Arrays.asList("Keyboard","Kill"),e.suggestions("K",2));
  eq("hello",e.suggestions("hel",3).get(0));eq("Hello",e.suggestions("Hel",3).get(0));
  eq("hello",e.autoCorrect("helo"));eq("the",e.autoCorrect("teh"));eq("the",e.autoCorrect("hte"));eq("receive",e.autoCorrect("recieve"));eq("Keyboard",e.autoCorrect("Keybaord"));
  eq("friend",e.autoCorrect("freind"));eq("spelling",e.autoCorrect("speling"));eq("don't",e.autoCorrect("dont"));
  eq(null,e.autoCorrect("keyboard"));eq(null,e.autoCorrect("Kill"));eq(null,e.autoCorrect("HELLO"));eq(null,e.autoCorrect("Jbe"));eq(null,e.autoCorrect("a1b"));
  yes(e.suggestions("hell",3).contains("hello"));yes(e.suggestions("keybo",3).contains("keyboard"));
  yes(e.suggestions("spel",3).contains("spelling"));yes(e.suggestions("mesage",3).contains("message"));
  eq("👋",EnglishSpelling.emoji("hel",e.suggestions("hel",2))[0]);eq("you",EnglishSpelling.next("thank")[0]);
  eq("နေကောင်းလား",TypingEngine.autoSpace("ne"));eq("မေတ္တာ",Dictionary.candidates("me")[0]);
  System.out.println("EnglishSpellingTest: "+n+" checks passed; "+e.size()+" offline entries");
 }
}
