package org.thakhin.keyboard;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ImageSpan;
import android.widget.EditText;
import java.io.InputStream;

final class FlagImages {
    static Bitmap bitmap(Context c,int n){
        try(InputStream in=c.getAssets().open("ethnic-flags/"+EthnicFlags.FILES[n])){return BitmapFactory.decodeStream(in);}catch(Exception e){return null;}
    }
    private static final class LocalSpan extends ImageSpan {
        LocalSpan(Drawable d){super(d,ALIGN_BOTTOM);}
    }
    static void attach(EditText edit){
        edit.setPrivateImeOptions(EthnicFlags.EDITOR_MARKER);
        final Bitmap[] images=new Bitmap[EthnicFlags.COUNT];
        edit.addTextChangedListener(new TextWatcher(){
            boolean updating;
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(Editable e){
                if(updating)return;updating=true;
                try{
                    for(LocalSpan span:e.getSpans(0,e.length(),LocalSpan.class))e.removeSpan(span);
                    int height=Math.round(edit.getTextSize()*1.5f);
                    for(int i=0;i<e.length();i++){
                        int n=EthnicFlags.index(e.charAt(i));if(n<0)continue;
                        if(images[n]==null)images[n]=bitmap(edit.getContext(),n);Bitmap b=images[n];if(b==null)continue;
                        Drawable d=new BitmapDrawable(edit.getResources(),b);d.setBounds(0,0,Math.max(1,height*b.getWidth()/b.getHeight()),height);
                        e.setSpan(new LocalSpan(d),i,i+1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                }finally{updating=false;}
            }
        });
    }
}
