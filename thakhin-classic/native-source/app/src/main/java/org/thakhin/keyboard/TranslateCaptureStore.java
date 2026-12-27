package org.thakhin.keyboard;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

/** File name and expiry rules for user-initiated camera capture, never gallery scanning. */
final class TranslateCaptureStore {
    private static final long TTL=30*60*1000L;
    static String newName(){return UUID.randomUUID().toString().replace("-","")+".jpg";}
    static boolean validName(String name){return name!=null&&name.matches("[a-f0-9]{32}\\.jpg");}
    static File file(File directory,String name) throws IOException {
        if(!validName(name))throw new IOException("Invalid capture");
        File root=directory.getCanonicalFile(),f=new File(root,name).getCanonicalFile();
        if(!root.equals(f.getParentFile()))throw new IOException("Invalid capture path");
        return f;
    }
    static void prune(File directory,long now){
        File[] files=directory.listFiles();if(files==null)return;
        for(File f:files)if(validName(f.getName())&&f.isFile()&&now-f.lastModified()>TTL)f.delete();
    }
    private TranslateCaptureStore(){}
}
