package org.thakhin.keyboard;
public final class EthnicFlagsTest {
    public static void main(String[] args){
        for(int n=0;n<EthnicFlags.COUNT;n++){
            String s=EthnicFlags.character(n);
            if(s.length()!=1||s.charAt(0)!=0xe100+n||EthnicFlags.index(s.charAt(0))!=n||EthnicFlags.fileIndex(EthnicFlags.FILES[n])!=n)throw new AssertionError(n);
            if(!EthnicFlags.mime(n).startsWith("image/"))throw new AssertionError();
            String text=EthnicFlags.text(n);if(!text.endsWith(EthnicFlags.MY[n])||text.indexOf(s)>=0||text.codePoints().noneMatch(cp->cp>=0x1f000))throw new AssertionError("text-only flag "+n);
        }
        if(EthnicFlags.fileIndex("../kachin.jpg")>=0||EthnicFlags.index((char)0xe108)>=0||EthnicFlags.index('x')>=0)throw new AssertionError();
        if(!EthnicFlags.localEditor("a","a",EthnicFlags.EDITOR_MARKER)||EthnicFlags.localEditor("a","b",EthnicFlags.EDITOR_MARKER)||EthnicFlags.localEditor("a","a","")||EthnicFlags.localEditor(null,null,null))throw new AssertionError();
        System.out.println("EthnicFlagsTest passed: 8 stable mappings, 8 image MIME types, local-only editor gating and traversal rejection.");
    }
}
