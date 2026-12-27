package org.thakhin.keyboard;
public final class KeyboardToolsTest {
 private static int count=0;
 private static void eq(String expected,String actual){count++;if(!java.util.Objects.equals(expected,actual))throw new AssertionError("Expected "+expected+" got "+actual);}
 public static void main(String[] args){
  eq("14",ToolMath.calculate("2+3×4"));eq("20",ToolMath.calculate("(2+3)×4"));eq("2.5",ToolMath.calculate("5÷2"));eq("-1.5",ToolMath.calculate("−3÷2"));eq("0.25",ToolMath.calculate("25%"));eq("0.3",ToolMath.calculate("0.1+0.2"));
  for(String invalid:new String[]{"1/0","1+","abc","(2+3","2..5","2 3x"}){try{ToolMath.calculate(invalid);throw new AssertionError("Invalid accepted: "+invalid);}catch(IllegalArgumentException|ArithmeticException expected){count++;}}
  eq("Hello",ToolPhrases.translate("မင်္ဂလာပါ"));eq("နေကောင်းလား",ToolPhrases.translate(" HOW ARE YOU? "));eq(null,ToolPhrases.translate("unknown phrase"));
  eq("မင်္ဂလာပါ",ZawgyiConverter.convert("မဂၤလာပါ",true));eq("နေကောင်းလား",ZawgyiConverter.convert("ေနေကာင္းလား".replace("ေန","ေန"),true));eq("ေနေကာင္းလား",ZawgyiConverter.convert("နေကောင်းလား",false));
  eq("null 123 English",ZawgyiConverter.convert("null 123 English",true));
  System.out.println("KeyboardToolsTest: "+count+" checks passed");
 }
}
