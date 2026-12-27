package org.thakhin.keyboard;
public class ThemePaletteTest{
 static void check(boolean b){if(!b)throw new AssertionError("Theme check failed");}
 static double lum(int c){double r=channel((c>>16)&255),g=channel((c>>8)&255),b=channel(c&255);return .2126*r+.7152*g+.0722*b;}
 static double channel(int c){double s=c/255.0;return s<=.04045?s/12.92:Math.pow((s+.055)/1.055,2.4);}
 static double ratio(int a,int b){double x=lum(a),y=lum(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
 public static void main(String[] args){check(ThemePalette.count()==30);check(ThemePalette.get(4,false).name.equals("Night Orbit"));check(ThemePalette.normalize(99)==0);check(ThemePalette.keyHeight(56,false)==56);check(ThemePalette.keyHeight(90,false)==64);check(ThemePalette.keyHeight(2,false)==48);check(ThemePalette.keyHeight(64,true)==48);check(ThemePalette.groupIds("Sport").length==5);check(ThemePalette.groupIds("Ethnic flags").length==8);for(int i=0;i<8;i++)check(ThemePalette.flagIndex(22+i)==i);check(ThemePalette.flagIndex(21)==-1);for(int i=0;i<21;i++)check(ThemePalette.themeAllowed(i,false));check(!ThemePalette.themeAllowed(21,false));check(ThemePalette.allowedTheme(21,false)==0);check(ThemePalette.allowedTheme(21,true)==21);check(ThemePalette.name(27).equals("ဗမာ (Burma)"));check(Math.abs(ThemePalette.flagLogoScale(27,false)-.82f*.8f)<.001f);check(ThemePalette.flagLogoScale(27,true)==.82f);check(ThemePalette.flagLogoScale(21,false)==.82f);for(int i=22;i<30;i++){check(!ThemePalette.themeAllowed(i,false));check(ThemePalette.allowedTheme(i,false)==0);check(ThemePalette.allowedTheme(i,true)==i);}check(ThemePalette.unlockChoice("သခင်"));check(!ThemePalette.unlockChoice("တောသား"));check(!ThemePalette.unlockChoice(null));
  for(int preferred=48;preferred<=64;preferred++){for(boolean landscape:new boolean[]{false,true}){int en=ThemePalette.keyboardRowHeight(preferred,landscape,4),my=ThemePalette.keyboardRowHeight(preferred,landscape,6);check(en==ThemePalette.keyHeight(preferred,landscape));check(Math.abs(4*(en+3)-6*(my+3))<=5);check(my>=24&&my<en);}}
  for(int id:ThemePalette.groupIds("Sport"))check(!ThemePalette.get(id,false).fanCode().isEmpty());check(ThemePalette.get(0,false).fanCode().isEmpty());
  for(int i=0;i<ThemePalette.count();i++){ThemePalette t=ThemePalette.get(i,false);check(t.id==i);check(!t.name.toLowerCase().contains("matrix"));check(ratio(t.key,t.ink)>4.0);check(ratio(t.action,t.ink)>3.0);check(ratio(t.enter,t.enterInk)>3.0);}
  System.out.println("30 native themes, color contrast, key sizing and migration verified.");
 }
}
