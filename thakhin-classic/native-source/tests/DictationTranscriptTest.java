package org.thakhin.keyboard;
import java.util.Arrays;
import java.util.Collections;
public final class DictationTranscriptTest {
    private static int count;
    private static void eq(String expected,String actual){count++;if(!expected.equals(actual))throw new AssertionError("Expected "+expected+" got "+actual);}
    public static void main(String[] args){
        DictationTranscript t=new DictationTranscript();
        eq("",t.preview()); t.update(Arrays.asList("hel")); eq("hel",t.preview());
        t.update(Arrays.asList("hello world"));eq("hello world",t.preview());
        t.update(null);eq("hello world",t.preview());
        eq("hello world! ",t.finish(Arrays.asList("hello world!")));eq("",t.preview());
        eq("",t.finish(Arrays.asList("hello world!")));t.update(Arrays.asList("late"));eq("",t.preview());
        DictationTranscript my=new DictationTranscript();my.update(Arrays.asList("နေကောင်း"));my.update(Arrays.asList("နေကောင်းလား"));eq("နေကောင်းလား",my.preview());
        eq("နေကောင်းလား ",my.finish(Arrays.asList("နေကောင်းလား")));
        DictationTranscript canceled=new DictationTranscript();canceled.update(Arrays.asList("private"));canceled.cancel();eq("",canceled.preview());eq("",canceled.finish(Arrays.asList("private")));
        DictationTranscript noFinal=new DictationTranscript();noFinal.update(Arrays.asList("partial"));eq("",noFinal.finish(Collections.emptyList()));
        DictationTranscript noPartial=new DictationTranscript();eq("result ",noPartial.finish(Arrays.asList("",null," result ")));
        System.out.println("DictationTranscriptTest: "+count+" checks passed");
    }
}
