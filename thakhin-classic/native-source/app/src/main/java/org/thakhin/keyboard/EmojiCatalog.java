package org.thakhin.keyboard;
import java.io.*;
import java.util.*;
/** Unicode emoji text sequences, stored locally. */
final class EmojiCatalog{
    static final int PAGE_SIZE=30;
    final ArrayList<String> names=new ArrayList<>();
    final ArrayList<ArrayList<String>> groups=new ArrayList<>();
    EmojiCatalog(Reader reader)throws IOException{
        try(BufferedReader in=new BufferedReader(reader)){String line,previous="";while((line=in.readLine())!=null){
            if(line.isEmpty()||line.startsWith("#"))continue;String[] x=line.split("\t",2);if(x.length!=2)continue;
            if(!x[0].equals(previous)){names.add(x[0]);groups.add(new ArrayList<>());previous=x[0];}groups.get(groups.size()-1).add(x[1]);
        }}
    }
    int pages(int group){return (groups.get(group).size()+PAGE_SIZE-1)/PAGE_SIZE;}
    java.util.List<String> page(int group,int page){ArrayList<String> all=groups.get(group);int start=Math.max(0,Math.min(pages(group)-1,page))*PAGE_SIZE;return all.subList(start,Math.min(start+PAGE_SIZE,all.size()));}
}
