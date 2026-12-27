package org.thakhin.keyboard;
import java.util.Objects;
public final class LiveTranslationTest {
    private static int count;
    private static void eq(Object expect,Object actual){count++;if(!Objects.equals(expect,actual))throw new AssertionError("Expected "+expect+", got "+actual);}
    private static void type(LiveTranslation t,String text){for(int i=0;i<text.length();i++)eq(true,t.add(text.substring(i,i+1),false,false));}
    public static void main(String[] args){
        eq(24,LiveTranslation.LANG_CODES.length);eq(24,LiveTranslation.LANG_ENGLISH.length);
        for(int i=0;i<24;i++)if(LiveTranslation.lookup("နေကောင်းလား",i)==null)throw new AssertionError("Missing greeting for "+LiveTranslation.menuName(i));
        eq("¿Cómo estás?",LiveTranslation.lookup("နေကောင်းလား",17));
        eq("Bạn khỏe không?",LiveTranslation.lookup("နေကောင်းလား",23));
        eq(null,LiveTranslation.lookup("Happy birthday.",23));
        eq("Adakah anda sihat?",LiveTranslation.lookup("နေကောင်းလား",2));
        eq("你好吗？",LiveTranslation.lookup("နေကောင်းလား",3));
        eq("你好嗎？",LiveTranslation.lookup("နေကောင်းလား",4));
        eq("สบายดีไหม",LiveTranslation.lookup("နေကောင်းလား",5));
        eq("كيف حالك؟",LiveTranslation.lookup("နေကောင်းလား",6));
        eq("お元気ですか？",LiveTranslation.lookup("နေကောင်းလား",7));
        eq("Kumusta ka?",LiveTranslation.lookup("နေကောင်းလား",8));
        eq("आप कैसे हैं?",LiveTranslation.lookup("နေကောင်းလား",9));
        eq("Apa kabar?",LiveTranslation.lookup("နေကောင်းလား",10));
        eq("តើអ្នកសុខសប្បាយទេ?",LiveTranslation.lookup("နေကောင်းလား",11));
        eq("잘 지내세요?",LiveTranslation.lookup("နေကောင်းလား",12));
        eq("How are you?",LiveTranslation.lookup("နေကောင်းလား။",1));
        eq("နေကောင်းလား",LiveTranslation.lookup("HOW ARE YOU?",0));
        eq(null,LiveTranslation.lookup("a phrase not in this dictionary",2));
        eq(null,LiveTranslation.lookup("What time is it?",12));
        for(int i=0;i<40;i++){eq(ToolPhrases.PAIRS[i][1],LiveTranslation.lookup(ToolPhrases.PAIRS[i][0],1));eq(ToolPhrases.PAIRS[i][0],LiveTranslation.lookup(ToolPhrases.PAIRS[i][1],0));}
        LiveTranslation s=new LiveTranslation();s.setTarget(2);
        eq(true,s.add("ေ",true,false));eq("◌ေ",s.sourceDisplay());eq(true,s.add("န",true,false));eq("နေ",s.source());
        for(String key:new String[]{"ေ","က","ာ","င","်","း","လ","ာ","း"})eq(true,s.add(key,true,false));eq("နေကောင်းလား",s.source());eq("Adakah anda sihat?",s.preview());s.setTarget(3);eq("你好吗？",s.take());eq("",s.take());eq("",s.source());
        LiveTranslation c=new LiveTranslation();type(c,"Unknown");long older=c.revision();eq(false,c.maySend(older));c.setCloud(true);long valid=c.revision();eq(true,c.reserve(valid));c.cloudPending(valid);eq("Google translation…",c.status());
        c.add("!",false,false);c.cloudResult(valid,"stale",null);eq("",c.preview());
        long latest=c.revision();eq(true,c.reserve(latest));c.cloudResult(latest,"new translation",null);eq("new translation",c.preview());eq("new translation",c.take());eq("",c.take());eq(false,c.reserve(latest));
        LiveTranslation d=new LiveTranslation();type(d,"unknown");d.setCloud(true);for(int i=0;i<12;i++)eq(true,d.reserve(d.revision()));eq(false,d.reserve(d.revision()));d.close();eq("",d.source());
        LiveTranslation cap=new LiveTranslation();eq(true,cap.add(String.join("",java.util.Collections.nCopies(320,"x")),false,false));eq(false,cap.add("x",false,false));cap.setCloud(true);for(int i=0;i<7;i++)eq(true,cap.reserve(cap.revision()));eq(false,cap.reserve(cap.revision()));cap.setCloud(false);eq(false,cap.maySend(cap.revision()));
        System.out.println("LiveTranslationTest: "+count+" checks passed");
    }
}
