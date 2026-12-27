package org.thakhin.keyboard;
import java.util.*;
/** Rank swiped key sequences against local words, including front-vowel and stacked alternatives. */
final class MyanmarGlideMatcher {
    private static final String E="ေ";
    private static List<String> chars(String word){ArrayList<String> out=new ArrayList<>();for(int i=0;i<word.length();i++)out.add(word.substring(i,i+1));return out;}
    static List<String> frontVowels(String word){
        List<String> out=chars(word);
        for(int i=0;i<out.size();i++)if(E.equals(out.get(i))){int j=i-1;while(j>=0&&"ျြွှ".contains(out.get(j)))j--;if(j>=0&&TypingEngine.isBase(out.get(j))){out.remove(i);out.add(j,E);}}
        return out;
    }
    private static List<String> stacks(List<String> a){ArrayList<String> out=new ArrayList<>();for(int i=0;i<a.size();i++){if(i+2<a.size()&&a.get(i+1).equals("္")&&a.get(i).equals(a.get(i+2))){out.add(a.get(i)+"္"+a.get(i+2));i+=2;}else if(i+2<a.size()&&a.get(i).equals("င")&&a.get(i+1).equals("်")&&a.get(i+2).equals("္")){out.add("င်္");i+=2;}else out.add(a.get(i));}return out;}
    private static List<String> omitVirama(List<String> a){ArrayList<String> out=new ArrayList<>();for(String k:a)if(!k.equals("္"))out.add(k);return out;}
    private static List<String> collapse(List<String> a){ArrayList<String> out=new ArrayList<>();for(String x:a)if(out.isEmpty()||!out.get(out.size()-1).equals(x))out.add(x);return out;}
    private static final List<Entry> ENTRIES=new ArrayList<>();
    static {for(String w:MyanmarLexicon.WORDS){if(w.length()>30)continue;List<String> raw=chars(w),front=frontVowels(w);for(List<String> v:Arrays.asList(raw,front,stacks(raw),stacks(front),omitVirama(raw),omitVirama(front)))ENTRIES.add(new Entry(w,collapse(v)));}}
    private static final class Entry{final String word;final List<String> keys;Entry(String word,List<String> keys){this.word=word;this.keys=keys;}}
    private static float distance(List<String> p,List<String> t){float[] d=new float[t.size()+1];for(int j=1;j<d.length;j++)d[j]=j*1.4f;for(int i=1;i<=p.size();i++){float old=d[0];d[0]=i*.26f;for(int j=1;j<d.length;j++){float prev=d[j];d[j]=Math.min(Math.min(prev+.26f,d[j-1]+1.4f),old+(p.get(i-1).equals(t.get(j-1))?0:1.8f));old=prev;}}return d[t.size()];}
    static String literal(List<String> path){
        String value="";boolean pending=false;
        for(String key:path){TypingEngine.Edit e=TypingEngine.myanmar(value,key,pending,false);pending=e.pending;value=value.substring(0,Math.max(0,value.length()-e.remove))+e.insert;}
        if(pending&&!value.isEmpty())value=value+E;
        return value;
    }
    static String[] rank(List<String> raw){
        List<String> p=collapse(raw);if(p.size()<2)return new String[0];if(p.size()>64)p=p.subList(0,64);
        Map<String,Float> score=new LinkedHashMap<>();String first=p.get(0),last=p.get(p.size()-1);
        for(Entry e:ENTRIES){List<String> t=e.keys;if(t.size()<2||!t.get(0).equals(first)||!t.get(t.size()-1).equals(last))continue;
            float s=distance(p,t)+.025f*Math.abs(p.size()-t.size());
            if(s<=Math.max(.75f,p.size()*.27f)){Float best=score.get(e.word);if(best==null||s<best)score.put(e.word,s);}
        }
        List<String> candidates=new ArrayList<>(score.keySet());candidates.sort((a,b)->Float.compare(score.get(a),score.get(b)));
        String direct=literal(p);if(!direct.isEmpty()&&!candidates.contains(direct)&&candidates.size()<3)candidates.add(direct);
        return candidates.subList(0,Math.min(3,candidates.size())).toArray(new String[0]);
    }
}
