package org.thakhin.keyboard;

import java.io.*;
import java.util.*;
import java.text.Normalizer;
import java.util.regex.*;

/** Frequency-ranked offline Burmese prediction, with explicit conservative typo corrections. */
final class MyanmarSpelling {
    static final class Choice {
        final String label,expected,insert;
        final boolean correction;
        Choice(String label,String expected,String insert,boolean correction){this.label=label;this.expected=expected;this.insert=insert;this.correction=correction;}
    }
    private final Map<String,Integer> frequency=new HashMap<>();
    private final Map<String,Integer> priority=new HashMap<>();
    private final ArrayList<String> words=new ArrayList<>();
    private static final Pattern TAIL=Pattern.compile("[\\u1000-\\u102a\\u102b-\\u103f\\u104e]+$");
    private static final Map<String,String> TYPOS=new LinkedHashMap<>();
    private static final Map<String,String[]> CONTEXT=new LinkedHashMap<>();
    static {
        typo("မင်ဂလာပါ","မင်္ဂလာပါ");typo("မင်ဂလာ","မင်္ဂလာ");typo("မဂ်လာပါ","မင်္ဂလာပါ");
        typo("မဂ်လာ","မင်္ဂလာ");typo("မင်္ဂလာပ","မင်္ဂလာပါ");
        typo("ကျေးဇူတင်ပါတယ်","ကျေးဇူးတင်ပါတယ်");typo("ကျေဇူးတင်ပါတယ်","ကျေးဇူးတင်ပါတယ်");
        typo("ကျေးဇူပါ","ကျေးဇူးပါ");typo("ကျေးဇူတင်ပါသည်","ကျေးဇူးတင်ပါသည်");
        typo("နေကောင်လား","နေကောင်းလား");typo("နေကောင်ပါတယ်","နေကောင်းပါတယ်");typo("ကောင်ပါတယ်","ကောင်းပါတယ်");
        typo("ကောင်တယ်","ကောင်းတယ်");typo("နှေကောင်းလား","နေကောင်းလား");typo("မေတ်တာ","မေတ္တာ");typo("မေတ္တာာ","မေတ္တာ");
        typo("စေတဏာ","စေတနာ");typo("အင်ဂလိပ်","အင်္ဂလိပ်");typo("အင်ဂလိပ်စာ","အင်္ဂလိပ်စာ");
        typo("အလိုအလျှောက်","အလိုအလျောက်");typo("အလိုအလျေက်","အလိုအလျောက်");
        typo("မြန်မားစာ","မြန်မာစာ");typo("မြန်မာာ","မြန်မာ");typo("ကီးဘုတ််","ကီးဘုတ်");
        typo("ပျော်ရွင်ပါစေ","ပျော်ရွှင်ပါစေ");typo("ပျော်ရွင်","ပျော်ရွှင်");
        typo("ကျွန်တော","ကျွန်တော်");typo("ခင်ဗျာာ","ခင်ဗျာ");
        typo("တောင်းပန်ပါဒယ်","တောင်းပန်ပါတယ်"); // suggestion only; colloquial spelling is preserved below
        typo("သတိယတယ်","သတိရတယ်");typo("လွမ်တယ်","လွမ်းတယ်");
        typo("ပညာရေးး","ပညာရေး");typo("သင်္ချာာ","သင်္ချာ");
        typo("တနင်္ဂနွေ့","တနင်္ဂနွေ");typo("ဗုဒဟူး","ဗုဒ္ဓဟူး");
        context("အလိုအလျောက်","ပြင်","ပြောင်း","ဖြည့်");context("မင်္ဂလာ","ပါ","နံနက်ခင်းပါ","ရှိပါစေ");
        context("ကျေးဇူး","တင်ပါတယ်","ပါ","အများကြီး");context("ကျေးဇူးတင်","ပါတယ်","ပါသည်","တယ်");
        context("နေကောင်း","လား","ပါတယ်","ပါစေ");context("မေတ္တာ","တရား","ထားပါ","ပို့ပါ");
        context("စေတနာ","ကောင်း","ထားပါ","ဖြင့်");context("ကျွန်တော်","တို့","က","လည်း");
        context("ကျွန်မ","တို့","က","လည်း");context("မြန်မာ","စာ","နိုင်ငံ","ဘာသာ");context("ကီးဘုတ်","အသစ်","ဆက်တင်","အပြင်အဆင်");
        context("အင်္ဂလိပ်","စာ","ဘာသာ","စကား");context("အဆင်ပြေ","ပါတယ်","လား","တယ်");
        context("ဘယ်လို","လဲ","လုပ်မလဲ","ဖြစ်လဲ");context("ဘာ","လုပ်နေလဲ","ဖြစ်လို့လဲ","လဲ");
        context("ဒီနေ့","ဘာလုပ်မလဲ","အဆင်ပြေလား","တွေ့မယ်");context("မနက်ဖြန်","တွေ့မယ်","လာမယ်","သွားမယ်");
        context("ချစ်","တယ်","ပါတယ်","သူ");context("သတိ","ရတယ်","ထားပါ","ထား");
        context("နေ","ကောင်းလား","ကောင်းပါတယ်","ပါ");context("စာ","ရိုက်","ဖတ်","ရေး");
        context("စာရိုက်","ခြင်း","နိုင်ပါတယ်","စနစ်");context("အကြံပြု","ချက်","စာလုံး","ပါတယ်");
        context("ပြန်","ပြင်","ပို့ပေးပါ","လာမယ်");context("လုပ်","ပေးပါ","မယ်","ပြီးပြီ");
        context("ပို့","ပေးပါ","မယ်","ပြီးပြီ");context("ရေး","ပေးပါ","မယ်","ပါ");
        context("တွေ့","မယ်","ရတာဝမ်းသာပါတယ်","ပါပြီ");context("ပျော်ရွှင်","ပါစေ","တယ်","မှု");
        context("ကောင်း","ပါတယ်","တယ်","ပါစေ");context("ကျန်းမာ","ပါစေ","ရေး","တယ်");
        context("အားလုံး","ပဲ","ပါ","အဆင်ပြေပါစေ");context("အလုပ်","လုပ်ပါတယ်","သွားမယ်","လုပ်တယ်");
        context("ထမင်း","စားပြီးပြီလား","စားမယ်","စားပါ");context("အိမ်","ပြန်မယ်","ရောက်ပြီ","မှာ");
        context("ဖုန်း","ဆက်ပါ","ခေါ်ပါ","နံပါတ်");context("ဘောလုံး","ကစား","အသင်း","ပွဲ");
    }
    private static void typo(String wrong,String correct){TYPOS.put(wrong,correct);}
    private static void context(String word,String... next){CONTEXT.put(word,next);}
    MyanmarSpelling(Reader source)throws IOException{
        int rank=0;for(String w:MyanmarLexicon.WORDS){priority.put(w,rank++);frequency.put(w,0);}
        try(BufferedReader r=new BufferedReader(source)){String line;while((line=r.readLine())!=null){int sep=line.lastIndexOf('\t');if(sep<1)continue;String w=line.substring(0,sep);try{frequency.put(w,Integer.parseInt(line.substring(sep+1)));}catch(NumberFormatException ignored){}}}
        for(String w:TYPOS.values())frequency.putIfAbsent(w,0);
        words.addAll(frequency.keySet());Collections.sort(words);
    }
    int size(){return frequency.size();}
    private static String norm(String s){return Normalizer.normalize(s,Normalizer.Form.NFC);}
    static String tail(String s){if(s==null)return "";Matcher m=TAIL.matcher(s);return m.find()?m.group():"";}
    private static boolean base(char c){return c>=0x1000&&c<=0x102a||c==0x103f||c==0x104e;}
    private Comparator<String> rank(){return Comparator.comparingInt((String w)->priority.getOrDefault(w,Integer.MAX_VALUE))
        .thenComparing(Comparator.comparingInt((String w)->frequency.getOrDefault(w,0)).reversed()).thenComparingInt(String::length).thenComparing(Comparator.naturalOrder());}
    private List<String> prefix(String prefix,int max){
        int pos=Collections.binarySearch(words,prefix);if(pos<0)pos=-pos-1;
        ArrayList<String> matches=new ArrayList<>();for(;pos<words.size()&&words.get(pos).startsWith(prefix);pos++){String w=words.get(pos);if(!w.equals(prefix)&&!TYPOS.containsKey(w))matches.add(w);}
        matches.sort(rank());return matches.size()>max?new ArrayList<>(matches.subList(0,max)):matches;
    }
    String autoCorrect(String before){
        String raw=tail(before);if(raw.isEmpty()||raw.length()>32)return null;
        // Only explicit, unambiguous misspellings of the entire trailing run.
        if(raw.equals("တောင်းပန်ပါဒယ်")||raw.equals("မင်္ဂလာပ")||raw.equals("ကျွန်တော")||raw.equals("ကောင်တယ်"))return null;
        return TYPOS.get(norm(raw));
    }
    private static String[] nextWords(String before){
        if(before==null)return new String[0];String b=before.trim();String[] best=new String[0];int n=0;
        for(Map.Entry<String,String[]> e:CONTEXT.entrySet())if(b.endsWith(e.getKey())&&e.getKey().length()>n){n=e.getKey().length();best=e.getValue();}
        return best;
    }
    List<Choice> complete(String before,int limit){
        if(limit<1)return Collections.emptyList();String raw=tail(before);ArrayList<Choice> out=new ArrayList<>();LinkedHashSet<String> seen=new LinkedHashSet<>();
        if(!raw.isEmpty()){
            // Explicit typo suggestion, even when it occurs as a suffix of unspaced Burmese.
            String typoKey="";for(String key:TYPOS.keySet())if(raw.endsWith(key)&&key.length()>typoKey.length())typoKey=key;
            if(!typoKey.isEmpty()){String correction=TYPOS.get(typoKey);out.add(new Choice(correction,typoKey,correction,true));seen.add(correction);}
            // Longest suffix that is a prefix of a dictionary word; don't consume already typed text.
            int start=Math.max(0,raw.length()-20);
            for(int i=start;i<raw.length()&&out.size()<limit;i++){
                if(!base(raw.charAt(i))||(i>0&&raw.charAt(i-1)==0x1039))continue;
                String part=raw.substring(i);List<String> pref=prefix(part,limit);
                for(String w:pref)if(seen.add(w)){out.add(new Choice(w,part,w.substring(part.length()),false));if(out.size()==limit)break;}
                if(!pref.isEmpty())break;
            }
        }
        if(out.size()<limit)for(String w:nextWords(before)){if(seen.add(w))out.add(new Choice(w,"",w,false));if(out.size()==limit)break;}
        if(out.size()<limit&&raw.isEmpty())for(String w:new String[]{"မင်္ဂလာပါ","နေကောင်းလား","ကျေးဇူးတင်ပါတယ်"}){if(seen.add(w))out.add(new Choice(w,"",w,false));if(out.size()==limit)break;}
        return out;
    }
    static String[] emoji(String before){
        String t=tail(before);if(t.endsWith("မင်္ဂလာ")||t.endsWith("မင်္ဂလာပါ"))return new String[]{"👋","🤗"};
        if(t.endsWith("ချစ်")||t.endsWith("ချစ်တယ်")||t.endsWith("မေတ္တာ"))return new String[]{"❤️","🥰"};
        if(t.endsWith("ပျော်")||t.endsWith("ပျော်ရွှင်")||t.endsWith("ဝမ်းသာ"))return new String[]{"😊","🎉"};
        if(t.endsWith("ကျေးဇူး")||t.endsWith("ကျေးဇူးတင်ပါတယ်"))return new String[]{"🙏","❤️"};
        if(t.endsWith("ဝမ်းနည်း")||t.endsWith("ငို"))return new String[]{"😢","😭"};
        if(t.endsWith("ဘောလုံး"))return new String[]{"⚽","🏆"};
        if(t.endsWith("ကော်ဖီ"))return new String[]{"☕"};
        return new String[0];
    }
}
