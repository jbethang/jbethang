package org.thakhin.keyboard;

import java.io.*;
import java.util.*;

/** Local English spelling candidates. Nothing is learned or uploaded. */
final class EnglishSpelling {
    private final HashSet<String> known=new HashSet<>();
    private final ArrayList<String> ordered=new ArrayList<>();
    private final Map<String,Integer> priority=new HashMap<>();
    private static final Map<String,String> TYPOS=new HashMap<>();
    private static final String COMMON=
        "keyboard kill key keep kind know knowledge known king kids kitchen kit kiss kick killed killing killer "+
        "hello help helpful helping hell held health healthy he her here hers hey hi him his how happy have has had "+
        "the to and of a in is it you that for I on with are be this was not we at or as your from by an they "+
        "will my all can if there so no one about up out what when who which where why do does did just like love "+
        "good morning afternoon evening night beautiful thanks thank welcome sorry please yes okay ok fine nice great "+
        "today tomorrow yesterday now later soon then before after always never sometimes again first last next "+
        "people person man woman men women child children family friend friends work working home school class "+
        "time day days week weeks month months year years hour hours minutes second seconds "+
        "want wanted need needed feel feeling think thinking thought believe understand understanding remember "+
        "make made making take took taking give gave given get got getting go went gone going come came coming "+
        "see saw seen seeing look looking find found finding read reading write writing written learn learning "+
        "say said tell told speak speaking talk talking listen listening hear heard ask asked answer answered "+
        "use used useful using type typing keyboard keys word words spelling spell correct correction autocorrect "+
        "wrong right true false update updated version download install app application phone computer laptop "+
        "message messages email contact call calling send sent receive received link website internet online offline "+
        "English Myanmar Burmese language languages translate translation text voice sound music song picture photo image "+
        "theme themes settings menu clipboard emoji smile smiling laughing laugh heart hearts love loved loving "+
        "football team teams game games play playing player players win winning lose losing match matches score goal "+
        "Arsenal Chelsea Liverpool Manchester city united league champion champions chelsea football "+
        "hello world thank you congratulations birthday celebration celebrate welcome goodbye goodnight morning "+
        "night nice meet meeting hello help please waiting wait arrive arrived travel traveling trip place location "+
        "water food rice coffee tea breakfast lunch dinner meal eat eating drink drinking hungry thirsty "+
        "money price cost free paid buy bought pay paid payment bank account cash card order orders choose choice "+
        "happy sad angry excited surprise tired sleep sleepy wake awake feel fine better best worse worst "+
        "small big large larger little long short high low new old young easy difficult possible impossible "+
        "red blue green black white yellow orange purple pink grey gray brown color colors dark light bright "+
        "open close closed start started finish finished stop stopped continue next back forward left right "+
        "change changed select selected click press button tap touch swipe slide screen size height width "+
        "connect connected connection network service security secure password private public source code github system "+
        "developer development software hardware android iphone mac windows linux python java javascript html css "+
        "because between through without within together different same other another every everyone everything "+
        "something somebody anything anybody nothing nobody someone anyone also really very much many more most "+
        "few less least enough still even only such own each both some any let could would should must might may "+
        "while until though although since during under over around behind inside outside above below near far "+
        "here there these those their them themselves itself ourselves ourselves himself herself our ours yours "+
        "mine your yourself we us she herself he they me myself him himself its it's dont don't cannot can't "+
        "service question questions problem problems issue issues support business project projects number numbers "+
        "account information important necessary experience education university college people world country countries "+
        "city town village street road car bus train plane airport hotel restaurant community church fellowship "+
        "happy happiness peace health strength stronger simple normal example language word sentence sentences "+
        "correct correctly spelling automatically automatic suggestion suggestions prediction predicted predict "+
        "receive receiving received believe believed friend friendly friends definitely beautiful beautiful "+
        "separate different difference government environment tomorrow yesterday business address important "+
        "available account amount about able access accident according across action activity actually add address "+
        "after again against age agree air allow almost alone along already although among another answer anyone "+
        "apply area arm arrive art away baby bad ball base basic become bed been begin behind being below better "+
        "big bit body book born box break bring brother build building business buy center certain chance check "+
        "child church clear close common company complete control cook country course cut deal decide deep develop "+
        "die door down draw dream drive drop early earth education effect end enough example eye face fact fall "+
        "fast father fear field fire floor follow form front full future general girl glass group grow hand hard "+
        "head hear help history hold hope human idea imagine include interest job join keep kind land late lead "+
        "learn leave life line list live local lose matter member mind minute moment money move name natural "+
        "near necessary news north note number office often once order own page paper part past person pick "+
        "plan point policy power present price probably product provide question quickly quite race reach reason "+
        "record report rest result return road room rule run save seat serve set show side sign sit six slow "+
        "social stand state stay street study sure table teach team test thing top town train turn usually "+
        "value view visit walk watch way week well west whole wife woman wonder work writer wrong yet";
    static {
        String pairs="teh:the hte:the adn:and nad:and taht:that thta:that thier:their ther:there "+
          "recieve:receive recieved:received recieving:receiving beleive:believe freind:friend freinds:friends "+
          "definately:definitely definitly:definitely definetly:definitely seperate:separate seperately:separately "+
          "wierd:weird wich:which becuase:because becase:because becaus:because beacuse:because "+
          "helllo:hello helo:hello hlelo:hello hellow:hello hllo:hello wrold:world wolrd:world "+
          "langauge:language langauges:languages keybaord:keyboard keybord:keyboard keyboad:keyboard "+
          "tomorow:tomorrow tommorrow:tomorrow yesturday:yesterday yestarday:yesterday "+
          "thnak:thank tahnk:thank thnaks:thanks thnking:thinking thankyou:thankyou "+
          "adress:address addres:address mesage:message messgae:message messege:message "+
          "speling:spelling speeling:spelling spellling:spelling corect:correct corection:correction "+
          "sugestion:suggestion sugestions:suggestions sugest:suggest writting:writing writen:written "+
          "realy:really relly:really happyness:happiness happly:happy "+
          "beautifull:beautiful beatiful:beautiful beautful:beautiful "+
          "congradulations:congratulations congrats:congrats congratulatons:congratulations "+
          "goverment:government enviroment:environment buisness:business bussiness:business "+
          "neccessary:necessary neccesary:necessary necesary:necessary avaliable:available availble:available "+
          "diffrent:different differnt:different diffrence:difference imortant:important "+
          "experiance:experience experince:experience exampel:example exmaple:example "+
          "comunication:communication comming:coming runing:running begining:beginning "+
          "untill:until alway:always alredy:already allready:already almsot:almost "+
          "woudl:would coulnd:could coudl:could shoudl:should shoud:should caould:could "+
          "whcih:which wher:where whne:when waht:what tihs:this thsi:this "+
          "contry:country coutnry:country poeple:people peopel:people peple:people "+
          "reccomend:recommend recomend:recommend recomended:recommended "+
          "occured:occurred occuring:occurring ocurred:occurred "+
          "foriegn:foreign sucess:success succes:success sucessful:successful "+
          "probelm:problem problme:problem problemm:problem "+
          "togather:together togther:together anothr:another everthing:everything "+
          "somthing:something somehting:something nothign:nothing anythign:anything "+
          "tahn:than tahnks:thanks godo:good gud:good "+
          "aplication:application applciation:application instlal:install updtae:update upadte:update "+
          "downlaod:download dwonload:download offlien:offline onlien:online internte:internet "+
          "trasnlate:translate translaton:translation settigns:settings clibpoard:clipboard "+
          "comptuer:computer compuer:computer phnoe:phone passwrod:password "+
          "dont:don't cant:can't wont:won't isnt:isn't arent:aren't wasnt:wasn't werent:weren't "+
          "doesnt:doesn't didnt:didn't couldnt:couldn't wouldnt:wouldn't shouldnt:shouldn't";
        for(String p:pairs.split(" ")){String[] a=p.split(":");if(a.length==2&&!a[0].equals(a[1]))TYPOS.put(a[0],a[1]);}
    }
    EnglishSpelling(Reader source) throws IOException{
        int rank=0;for(String raw:COMMON.split(" ")){String w=raw.toLowerCase(Locale.ROOT);if(!priority.containsKey(w)){priority.put(w,rank++);known.add(w);}}
        try(BufferedReader reader=new BufferedReader(source)){String line;while((line=reader.readLine())!=null){String w=line.trim().toLowerCase(Locale.ROOT);if(w.matches("[a-z]{1,32}"))known.add(w);}}
        known.addAll(TYPOS.values());
        ordered.addAll(known);Collections.sort(ordered);
    }
    int size(){return known.size();}
    boolean isKnown(String s){return s!=null&&known.contains(s.toLowerCase(Locale.ROOT));}
    private int rank(String s){return priority.getOrDefault(s,100000+s.length()*10);}
    private static boolean token(String s){return s!=null&&s.matches("[A-Za-z]{1,32}");}
    private String caseLike(String word,String input){
        if(input.length()>1&&input.equals(input.toUpperCase(Locale.ROOT)))return word.toUpperCase(Locale.ROOT);
        if(Character.isUpperCase(input.charAt(0)))return word.substring(0,1).toUpperCase(Locale.ROOT)+word.substring(1);
        return word.equals("i")?"I":word;
    }
    private Comparator<String> order(){return Comparator.comparingInt(this::rank).thenComparing(Comparator.naturalOrder());}
    private List<String> prefix(String t,int n){
        int i=Collections.binarySearch(ordered,t);if(i<0)i=-i-1;
        ArrayList<String> matches=new ArrayList<>();for(;i<ordered.size()&&ordered.get(i).startsWith(t);i++){String w=ordered.get(i);if(!w.equals(t))matches.add(w);}
        matches.sort(order());if(matches.size()>n)return new ArrayList<>(matches.subList(0,n));return matches;
    }
    private List<String> edits(String t){
        HashSet<String> edits=new HashSet<>();if(t.length()<3||t.length()>24)return new ArrayList<>();
        for(int i=0;i<t.length();i++){
            add(edits,t.substring(0,i)+t.substring(i+1));
            if(i+1<t.length())add(edits,t.substring(0,i)+t.charAt(i+1)+t.charAt(i)+t.substring(i+2));
            for(char c='a';c<='z';c++)if(t.charAt(i)!=c)add(edits,t.substring(0,i)+c+t.substring(i+1));
        }
        for(int i=0;i<=t.length();i++)for(char c='a';c<='z';c++)add(edits,t.substring(0,i)+c+t.substring(i));
        edits.remove(t);ArrayList<String> list=new ArrayList<>(edits);list.sort(order());return list;
    }
    private void add(Set<String> edits,String w){if(known.contains(w))edits.add(w);}
    String autoCorrect(String input){
        if(!token(input)||input.length()<3||input.equals(input.toUpperCase(Locale.ROOT)))return null;
        if(!input.equals(input.toLowerCase(Locale.ROOT))&&!input.substring(1).equals(input.substring(1).toLowerCase(Locale.ROOT)))return null;
        String t=input.toLowerCase(Locale.ROOT),explicit=TYPOS.get(t);
        // Listed contractions are deliberate; ordinary known words are never replaced.
        if(explicit!=null&&(!known.contains(t)||explicit.indexOf('\'')>=0))return caseLike(explicit,input);
        return null;
    }
    List<String> suggestions(String input,int limit){
        if(!token(input)||limit<1)return Collections.emptyList();
        String t=input.toLowerCase(Locale.ROOT);LinkedHashSet<String> out=new LinkedHashSet<>();
        String correction=autoCorrect(input);if(correction!=null)out.add(correction);
        // A direct prefix is more useful than correcting an unfinished word.
        for(String p:prefix(t,limit))out.add(caseLike(p,input));
        if(!known.contains(t)&&t.length()>=3)for(String e:edits(t)){if(out.size()>=limit)break;out.add(caseLike(e,input));}
        out.remove(input);ArrayList<String> list=new ArrayList<>(out);return list.size()>limit?new ArrayList<>(list.subList(0,limit)):list;
    }
    static String[] emoji(String input,List<String> words){
        if(input==null||input.isEmpty())return new String[0];String t=input.toLowerCase(Locale.ROOT);
        if(t.equals("hel")||t.equals("hell")||t.equals("hello")||t.equals("hi")||t.equals("hey"))return new String[]{"👋","🤗"};
        if(t.equals("love")||t.equals("lov")||t.equals("heart"))return new String[]{"❤️","🥰"};
        if(t.equals("happy")||t.equals("happ")||t.equals("smile"))return new String[]{"😊","😁"};
        if(t.equals("sad")||t.equals("cry")||t.equals("crying"))return new String[]{"😢","😭"};
        if(t.equals("thank")||t.equals("thanks")||t.equals("thx"))return new String[]{"🙏","❤️"};
        if(t.equals("laugh")||t.equals("lol")||t.equals("haha"))return new String[]{"😂","🤣"};
        if(t.equals("birthday")||t.equals("birthd"))return new String[]{"🎂","🎉"};
        if(t.equals("football")||t.equals("footba"))return new String[]{"⚽","🏆"};
        if(t.equals("coffee")||t.equals("coff"))return new String[]{"☕","🤎"};
        return new String[0];
    }
    static String[] next(String previous){
        if(previous==null)return new String[0];switch(previous.toLowerCase(Locale.ROOT)){
        case "how":return new String[]{"are","much","many"};case "are":return new String[]{"you","we","they"};
        case "thank":return new String[]{"you","everyone","God"};case "good":return new String[]{"morning","night","luck"};
        case "i":return new String[]{"am","have","will"};case "you":return new String[]{"are","can","will"};
        case "hello":return new String[]{"everyone","there","friend"};case "happy":return new String[]{"birthday","new","day"};
        case "see":return new String[]{"you","the","it"};case "please":return new String[]{"help","send","wait"};
        case "love":return new String[]{"you","it","them"};case "nice":return new String[]{"to","work","day"};
        case "keyboard":return new String[]{"app","settings","update"};default:return new String[0];}
    }
}
