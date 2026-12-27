package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.*;
import android.net.Uri;
import android.util.AtomicFile;
import java.io.*;
/** Small private local images, selected by Android's document picker. */
final class LogoStore{
    private static File path(Context c,int id){return new File(c.getFilesDir(),"spacebar-"+ThemePalette.normalize(id)+".png");}
    static Bitmap read(Context c,int id){File f=path(c,id);if(f.exists()){Bitmap custom=BitmapFactory.decodeFile(f.getPath());if(custom!=null)return custom;}int n=ThemePalette.flagIndex(id);return n<0?null:FlagImages.bitmap(c,n);}
    static boolean has(Context c,int id){return path(c,id).exists();}
    static void clear(Context c,int id){new AtomicFile(path(c,id)).delete();}
    static void save(Context c,int id,Uri uri)throws IOException{
        BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
        try(InputStream in=c.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException("Cannot open image");BitmapFactory.decodeStream(in,null,o);}
        if(o.outWidth<=0||o.outHeight<=0||o.outWidth>32000||o.outHeight>32000)throw new IOException("Invalid image size");
        o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>500)o.inSampleSize*=2;o.inJustDecodeBounds=false;
        Bitmap bitmap;try(InputStream in=c.getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(in,null,o);}
        if(bitmap==null)throw new IOException("Unsupported image");
        AtomicFile f=new AtomicFile(path(c,id));FileOutputStream out=null;
        try{out=f.startWrite();if(!bitmap.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException("Image save failed");f.finishWrite(out);}
        catch(IOException|RuntimeException e){if(out!=null)f.failWrite(out);throw e;}finally{bitmap.recycle();}
    }
    static void draw(Canvas c,Bitmap bmp,float x,float y,float w,float h,Paint p){
        draw(c,bmp,x,y,w,h,p,.82f);
    }
    static void draw(Canvas c,Bitmap bmp,float x,float y,float w,float h,Paint p,float fraction){
        if(bmp==null||bmp.isRecycled())return;
        float scale=Math.min(w*fraction/bmp.getWidth(),h*fraction/bmp.getHeight());float bw=bmp.getWidth()*scale,bh=bmp.getHeight()*scale;
        p.setFilterBitmap(true);c.drawBitmap(bmp,null,new RectF(x+(w-bw)/2,y+(h-bh)/2,x+(w+bw)/2,y+(h+bh)/2),p);
    }
}
