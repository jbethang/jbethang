package org.thakhin.keyboard;
import java.util.List;
/** Per-session, ephemeral transcript. Interim hypotheses replace the preview, not the editor. */
final class DictationTranscript {
    private String preview="";
    private boolean ended=false;
    String preview(){return preview;}
    void update(List<String> alternatives){if(!ended){String next=best(alternatives);if(!next.isEmpty())preview=next;}}
    String finish(List<String> alternatives){
        if(ended)return "";
        ended=true;preview="";
        String text=best(alternatives);return text.isEmpty()?"":text+" ";
    }
    void cancel(){ended=true;preview="";}
    private static String best(List<String> alternatives){
        if(alternatives==null)return "";
        for(String text:alternatives)if(text!=null&&!text.trim().isEmpty())return text.trim();
        return "";
    }
}
