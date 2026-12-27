package org.thakhin.keyboard;
import java.util.*;
/** Small offline English lexicon; rank a swipe's visited-key path. */
final class GlideMatcher{
    private static final String COMMON="hello hi hey good morning night afternoon evening thanks thank welcome please sorry yes no okay ok love hope today tomorrow yesterday later now soon home work school family friend friends happy birthday great nice wonderful beautiful amazing awesome fine well really very much want need know think believe understand remember forget learn speak read write typing keyboard language english myanmar burmese hello world how are you your yours i me my mine we our ours they their them he him his she her it its a an the and but or so because if then this that these those here there where when why what who which can could would should will shall may might must have has had do does did doing done is am are was were be been being get got give gave take took make made go went come came see saw look looked find found tell told say said ask asked call called help start stop try again time day week month year people person child children man woman boy girl life world place house room road city country number name phone message text chat send received reply download update version link share public source code open close select settings theme color photo image logo football arsenal city united liverpool chelsea sport play game team score win lose match player goal best better bad worse first last next right left top bottom big small more less most least long short new old hot cold food water coffee tea sleep eat drink walk run move travel speak listen voice music song book page computer internet online offline device screen app android install test build fix work working problem issue thanks goodbye welcome friend today together beautiful easy hard fast slow smooth important different same true false only always never often sometimes every all some any many few two three four five six seven eight nine ten one hundred thousand happy sad excited tired busy free okay sure ready done perfect wonderful lovely smile laugh cry nice congratulations thankyou friendship friend weekend monday tuesday wednesday thursday friday saturday sunday january february march april may june july august september october november december malaysia singapore thailand india china japan korea america london school university teacher student office meeting money pay shop store buy sell price account login password privacy security code developer github release file folder image picture camera video phone device mobile app keyboard swipe gesture touch typing letters words sentence language english unicode emoji metta cetana mingala mingalaba kanda kandha ne";
    static String collapse(String input){StringBuilder b=new StringBuilder();for(char c:input.toLowerCase(Locale.ROOT).toCharArray()){if(c<'a'||c>'z')continue;if(b.length()==0||b.charAt(b.length()-1)!=c)b.append(c);}return b.toString();}
    // Extra passed keys are common in a swipe, skipped intended keys are not.
    static float distance(String path,String target){
        float[][] d=new float[path.length()+1][target.length()+1];for(int i=0;i<=path.length();i++)d[i][0]=i*.35f;for(int j=0;j<=target.length();j++)d[0][j]=j*1.2f;
        for(int i=1;i<=path.length();i++)for(int j=1;j<=target.length();j++)d[i][j]=Math.min(Math.min(d[i-1][j]+.35f,d[i][j-1]+1.2f),d[i-1][j-1]+(path.charAt(i-1)==target.charAt(j-1)?0:1.5f));
        return d[path.length()][target.length()];
    }
    static String[] rank(String raw){
        String p=collapse(raw);if(p.length()<2)return new String[0];if(p.length()>64)p=p.substring(0,64);
        final String path=p;ArrayList<String> candidates=new ArrayList<>();LinkedHashSet<String> words=new LinkedHashSet<>(Arrays.asList(COMMON.split(" ")));words.addAll(Dictionary.aliases());
        final Map<String,Float> score=new HashMap<>();
        for(String word:words){String t=collapse(word);if(t.length()<2||t.charAt(0)!=path.charAt(0)||t.charAt(t.length()-1)!=path.charAt(path.length()-1))continue;
            float s=distance(path,t)+.04f*Math.abs(path.length()-t.length());if(s<=Math.max(1.1f,path.length()*.36f)){score.put(word,s);candidates.add(word);}}
        candidates.sort((a,b)->Float.compare(score.get(a),score.get(b)));
        if(candidates.isEmpty())candidates.add(path);
        return candidates.subList(0,Math.min(3,candidates.size())).toArray(new String[0]);
    }
}
