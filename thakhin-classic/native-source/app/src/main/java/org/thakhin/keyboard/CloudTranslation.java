package org.thakhin.keyboard;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.text.Html;
import org.json.JSONObject;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.net.ssl.HttpsURLConnection;

/** Explicit opt-in, one captured source phrase only. No key, input, result, or HTTP error is logged/persisted. */
final class CloudTranslation {
    private static String memoryKey="";
    static synchronized void setKey(String key){memoryKey=key==null?"":key.trim();}
    static synchronized String key(){return memoryKey;}
    static synchronized boolean hasKey(){return !memoryKey.isEmpty();}
    static final String ENDPOINT="https://translation.googleapis.com/language/translate/v2";
    static final class Result {
        final String text,error;
        Result(String t,String e){text=t;error=e;}
    }
    static Result translate(Context context,String source,String target,String key){
        if(key.isEmpty())return new Result(null,"Configure a Google Cloud key first");
        if(source.isEmpty()||source.length()>LiveTranslation.MAX_SOURCE)return new Result(null,"Source too long");
        HttpsURLConnection conn=null;
        try{
            conn=(HttpsURLConnection)new URL(ENDPOINT).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(5000);conn.setReadTimeout(8000);conn.setRequestMethod("POST");conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type","application/json; charset=UTF-8");
            conn.setRequestProperty("X-Goog-Api-Key",key);
            conn.setRequestProperty("X-Android-Package",context.getPackageName());
            PackageInfo p=context.getPackageManager().getPackageInfo(context.getPackageName(),PackageManager.GET_SIGNATURES);
            if(p.signatures!=null&&p.signatures.length>0){
                byte[] digest=MessageDigest.getInstance("SHA-1").digest(p.signatures[0].toByteArray());StringBuilder hex=new StringBuilder();
                for(byte b:digest)hex.append(String.format(java.util.Locale.ROOT,"%02X",b&255));conn.setRequestProperty("X-Android-Cert",hex.toString());
            }
            byte[] bytes=new JSONObject().put("q",source).put("target",target).put("format","text").toString().getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(bytes.length);try(OutputStream out=conn.getOutputStream()){out.write(bytes);}
            int code=conn.getResponseCode();
            if(code==401||code==403)return new Result(null,"Google key, API access or billing unavailable");
            if(code==429)return new Result(null,"Google quota reached");
            if(code<200||code>=300)return new Result(null,"Google translation unavailable");
            ByteArrayOutputStream body=new ByteArrayOutputStream();
            try(InputStream in=conn.getInputStream()){byte[] buffer=new byte[4096];int n;while((n=in.read(buffer))!=-1){if(body.size()+n>65536)return new Result(null,"Google response too large");body.write(buffer,0,n);}}
            String translated=new JSONObject(new String(body.toByteArray(),StandardCharsets.UTF_8)).getJSONObject("data").getJSONArray("translations").getJSONObject(0).getString("translatedText");
            // Decode Google's escaped HTML entities while preserving literal text.
            String plain=Html.fromHtml(translated.replace("<","&lt;").replace(">","&gt;"),Html.FROM_HTML_MODE_LEGACY).toString();
            return plain.isEmpty()?new Result(null,"No Google translation returned"):new Result(plain,null);
        }catch(Exception e){return new Result(null,"Google translation unavailable · check connection and key");}
        finally{if(conn!=null)conn.disconnect();}
    }
    private CloudTranslation(){}
}
