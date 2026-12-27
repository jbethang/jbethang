package org.thakhin.keyboard;

import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

public final class FlagStickerProvider extends ContentProvider {
    static Uri uri(Context c,int n){return new Uri.Builder().scheme("content").authority(c.getPackageName()+".flags").appendPath(EthnicFlags.FILES[n]).build();}
    private int index(Uri u){if(u==null||!"content".equals(u.getScheme())||!(getContext().getPackageName()+".flags").equals(u.getAuthority())||u.getPathSegments().size()!=1||u.getQuery()!=null||u.getFragment()!=null)return -1;return EthnicFlags.fileIndex(u.getLastPathSegment());}
    @Override public boolean onCreate(){return true;}
    @Override public String getType(Uri u){int n=index(u);return n<0?null:EthnicFlags.mime(n);}
    @Override public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException {
        int n=index(u);if(n<0||!"r".equals(mode))throw new FileNotFoundException("Sticker unavailable");
        try {
            InputStream in=getContext().getAssets().open("ethnic-flags/"+EthnicFlags.FILES[n]);
            ParcelFileDescriptor[] pipe=ParcelFileDescriptor.createPipe();
            new Thread(()->{try(InputStream source=in;OutputStream out=new ParcelFileDescriptor.AutoCloseOutputStream(pipe[1])){byte[] bytes=new byte[8192];for(int len;(len=source.read(bytes))!=-1;)out.write(bytes,0,len);}catch(IOException ignored){}},"thakhin-sticker").start();
            return pipe[0];
        }catch(IOException e){throw new FileNotFoundException("Sticker unavailable");}
    }
    @Override public Cursor query(Uri u,String[] p,String selection,String[] args,String sort){
        int n=index(u);if(n<0)return null;String[] cols=p==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:p;
        Long size=null;try(AssetFileDescriptor fd=getContext().getAssets().openFd("ethnic-flags/"+EthnicFlags.FILES[n])){size=fd.getLength();}catch(IOException ignored){}
        MatrixCursor out=new MatrixCursor(cols);Object[] row=new Object[cols.length];for(int i=0;i<cols.length;i++){if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))row[i]=EthnicFlags.FILES[n];else if(OpenableColumns.SIZE.equals(cols[i]))row[i]=size;}out.addRow(row);return out;
    }
    @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
    @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
}
