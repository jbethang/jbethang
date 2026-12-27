package org.thakhin.keyboard;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/** Non-exported, grant-only provider for one temporary captured JPEG. No filesystem enumeration. */
public final class TranslateCaptureProvider extends ContentProvider {
    static File directory(Context c){return new File(c.getCacheDir(),"translate-camera");}
    static String authority(Context c){return c.getPackageName()+".translate.images";}
    static Uri create(Context c) throws IOException{
        File d=directory(c);if(!d.exists()&&!d.mkdirs())throw new IOException("Capture directory unavailable");
        TranslateCaptureStore.prune(d,System.currentTimeMillis());
        String name=TranslateCaptureStore.newName();File f=TranslateCaptureStore.file(d,name);
        if(!f.createNewFile())throw new IOException("Capture file unavailable");
        return new Uri.Builder().scheme("content").authority(authority(c)).appendPath("capture").appendPath(name).build();
    }
    static boolean ours(Context c,Uri uri){return uri!=null&&"content".equals(uri.getScheme())&&authority(c).equals(uri.getAuthority());}
    static File captureFile(Context c,Uri uri)throws IOException{
        if(!ours(c,uri)||uri.getPathSegments().size()!=2||!"capture".equals(uri.getPathSegments().get(0)))throw new IOException("Invalid URI");
        File f=TranslateCaptureStore.file(directory(c),uri.getPathSegments().get(1));
        if(!f.isFile())throw new IOException("Missing capture");return f;
    }
    static void remove(Context c,Uri uri){if(!ours(c,uri))return;try{c.revokeUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION|android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION);captureFile(c,uri).delete();}catch(Exception ignored){}}
    @Override public boolean onCreate(){TranslateCaptureStore.prune(directory(getContext()),System.currentTimeMillis());return true;}
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
        try{
            if(!"r".equals(mode)&&!"w".equals(mode)&&!"wt".equals(mode)&&!"rw".equals(mode)&&!"rwt".equals(mode))throw new IOException("Mode unavailable");
            // Android enforces URI-specific read/write grants before invoking this provider.
            return ParcelFileDescriptor.open(captureFile(getContext(),uri),ParcelFileDescriptor.parseMode(mode));
        }catch(IOException|IllegalArgumentException e){throw new FileNotFoundException("Capture unavailable");}
    }
    @Override public String getType(Uri uri){try{captureFile(getContext(),uri);return "image/jpeg";}catch(IOException e){return null;}}
    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort){
        final File f;try{f=captureFile(getContext(),uri);}catch(IOException e){return null;}
        String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;
        MatrixCursor out=new MatrixCursor(cols);Object[] row=new Object[cols.length];
        for(int i=0;i<cols.length;i++){
            if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))row[i]="Thakhin capture.jpg";
            else if(OpenableColumns.SIZE.equals(cols[i]))row[i]=f.length();
        }out.addRow(row);return out;
    }
    @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
    @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
}
