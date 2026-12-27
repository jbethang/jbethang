package org.thakhin.keyboard;

import java.util.*;
import java.util.regex.*;

public final class TypingEngine {
    private static final String MARKS="ျြွှေါာိီဲုူံ့်း";
    private static final Pattern TRAILING_MARKS=Pattern.compile("[ျြွှေါာိီဲုူံ့်း]+$");
    private TypingEngine() {}
    public static boolean isBase(String s) {return s!=null&&s.length()==1&&s.charAt(0)>=0x1000&&s.charAt(0)<=0x102A;}
    public static boolean isConsonant(String s) {return s!=null&&s.length()==1&&s.charAt(0)>=0x1000&&s.charAt(0)<=0x1021;}
    public static final class Edit {
        public final int remove; public final String insert; public final boolean pending;
        public Edit(int r,String t,boolean p){remove=r;insert=t;pending=p;}
    }
    public static Edit myanmar(String before, String key, boolean pending, boolean hold) {
        before=before==null?"":before;
        if (hold&&isConsonant(key)) {
            String last=before.isEmpty()?"":before.substring(before.length()-1);
            if (pending) return new Edit(0,key+"္"+key+"ေ",false);
            String out="္".equals(last)?key:(isConsonant(last)?"္"+key:key+"္"+key);
            return new Edit(0,out,false);
        }
        if ("ေ".equals(key)) return new Edit(0,"",true);
        if (pending&&isBase(key)) return new Edit(0,key+"ေ",false);
        if (pending&&key.length()==1&&MARKS.contains(key)) return new Edit(0,"",true);
        if (key.length()==1&&MARKS.contains(key)) {
            Matcher m=TRAILING_MARKS.matcher(before);
            if (m.find()) {
                List<Character> list=new ArrayList<>();
                for(char c:(m.group()+key).toCharArray())list.add(c);
                Collections.sort(list,(a,b)->Integer.compare(MARKS.indexOf(a),MARKS.indexOf(b)));
                StringBuilder result=new StringBuilder();
                for(char c:list)result.append(c);
                return new Edit(m.group().length(),result.toString(),false);
            }
        }
        return new Edit(0,key,false);
    }
    public static String autoSpace(String token) {
        switch(token.toLowerCase(Locale.ROOT)) {
          case "ne": return "နေကောင်းလား";
          case "hi": return "hello";
          case "metta": return "မေတ္တာ";
          case "cetana": case "setana": case "seitana": case "saytana": return "စေတနာ";
          default:return null;
        }
    }
    public static String romanTail(String s) {
        if(s==null)return "";
        Matcher m=Pattern.compile("[A-Za-z]+$").matcher(s);return m.find()?m.group():"";
    }
    public static final class Completion {public final String label,append; Completion(String l,String a){label=l;append=a;}}
    public static List<Completion> myanmarCompletions(String before) {
        String[] words={"မေတ္တာ","စေတနာ","နေကောင်းလား","မင်္ဂလာပါ","ဓမ္မ","ဗုဒ္ဓ","ကျေးဇူးတင်ပါတယ်","သဗ္ဗ","အဆင်ပြေပါတယ်","ကဏ္ဍာ","ခန္ဓာ","ကဏ္ဍ"};
        List<Completion> out=new ArrayList<>();
        for(String word:words){
            int limit=Math.min(word.length()-1,before.length());
            for(int k=limit;k>=1;k--){if(before.endsWith(word.substring(0,k))){out.add(new Completion(word,word.substring(k)));break;}}
            if(out.size()==3)break;
        }
        if(out.isEmpty())for(int i=0;i<3;i++)out.add(new Completion(words[i],words[i]));
        return out;
    }
}
