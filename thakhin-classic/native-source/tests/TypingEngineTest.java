package org.thakhin.keyboard;
import java.util.*;
public final class TypingEngineTest{
 static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError("Mismatch: "+a+" != "+b);}
 static String type(String... ks){String out="";boolean pending=false;for(String key:ks){boolean hold=key.startsWith("!");TypingEngine.Edit e=TypingEngine.myanmar(out,hold?key.substring(1):key,pending,hold);out=out.substring(0,out.length()-e.remove)+e.insert;pending=e.pending;}return out;}
 public static void main(String[] args){
 eq(type("ေ","န"),"နေ");eq(type("ေ","မ","တ","!တ","ာ"),"မေတ္တာ");eq(type("ေ","မ","!တ","ာ"),"မေတ္တာ");eq(type("ေ","စ","တ","န","ာ"),"စေတနာ");eq(type("ဓ","မ","!မ"),"ဓမ္မ");eq(type("ဗ","ု","ဒ","!ဓ"),"ဗုဒ္ဓ");eq(type("ေ","က","ျ","ာ","င","်","း"),"ကျောင်း");eq(type("န","္","တ"),"န္တ");eq(type("မ","!မ"),"မ္မ");
 eq(Dictionary.count(),108);eq(Arrays.asList(Dictionary.candidates("me")),Arrays.asList("မေတ္တာ","mean","နေကောင်းလား"));eq(Dictionary.candidates("metta")[0],"မေတ္တာ");eq(Dictionary.candidates("cetana")[0],"စေတနာ");eq(Dictionary.candidates("ne")[0],"နေကောင်းလား");eq(TypingEngine.autoSpace("ne"),"နေကောင်းလား");eq(TypingEngine.autoSpace("me"),null);eq(TypingEngine.autoSpace("metta"),"မေတ္တာ");eq(TypingEngine.autoSpace("cetana"),"စေတနာ");eq(TypingEngine.romanTail("hello metta"),"metta");
 List<TypingEngine.Completion> s=TypingEngine.myanmarCompletions("မေ");eq(s.get(0).label,"မေတ္တာ");eq("မေ"+s.get(0).append,"မေတ္တာ");eq(type("က","ဏ","္","ဍ","ာ"),"ကဏ္ဍာ");eq(type("ခ","န","္","ဓ","ာ"),"ခန္ဓာ");eq(Dictionary.candidates("kanda")[0],"ကဏ္ဍာ");eq(Dictionary.candidates("kandha")[0],"ခန္ဓာ");System.out.println("25 native typing-engine assertions passed");
 }
}
