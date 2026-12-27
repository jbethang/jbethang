package org.thakhin.keyboard;
import java.io.*;
import java.nio.file.Files;
public final class TranslateCaptureStoreTest {
    private static int checks;
    private static void check(boolean value){checks++;if(!value)throw new AssertionError("capture storage assertion "+checks);}
    public static void main(String[] args)throws Exception{
        File root=Files.createTempDirectory("thakhin-capture-test").toFile();
        try{
            String name=TranslateCaptureStore.newName();check(TranslateCaptureStore.validName(name));check(!name.equals(TranslateCaptureStore.newName()));
            for(String invalid:new String[]{null,"../secret.jpg","/tmp/file.jpg","abc.jpg","foo/00112233445566778899aabbccddeeff.jpg","00112233445566778899aabbccddeeff.png"}){
                check(!TranslateCaptureStore.validName(invalid));try{TranslateCaptureStore.file(root,invalid);throw new AssertionError("Invalid path allowed");}catch(IOException expected){checks++;}
            }
            long now=System.currentTimeMillis();File stale=TranslateCaptureStore.file(root,name);check(stale.createNewFile());check(root.getCanonicalFile().equals(stale.getParentFile()));check(stale.setLastModified(now-31L*60*1000));
            File recent=TranslateCaptureStore.file(root,TranslateCaptureStore.newName());check(recent.createNewFile());
            File unrelated=new File(root,"unrelated.jpg");check(unrelated.createNewFile());check(unrelated.setLastModified(now-31L*60*1000));
            TranslateCaptureStore.prune(root,now);check(!stale.exists());check(recent.exists());check(unrelated.exists());
        }finally{for(File f:root.listFiles())f.delete();root.delete();}
        System.out.println("TranslateCaptureStoreTest: "+checks+" checks passed");
    }
}
