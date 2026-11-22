package com.farr.fakewhatsapp;

import android.os.Handler;
import android.os.Looper;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

/** Supabase REST + Auth; never include service_role in the client. */
public final class Api {
 public interface Callback { void done(JSONArray rows, JSONObject object, String error); }
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private String token="";
 public void setToken(String value){token=value==null?"":value;}
 public void request(String method,String route,JSONObject data,Callback callback){
  IO.execute(()->{
   JSONArray rows=null;JSONObject obj=null;String error=null;
   try {
    if(BuildConfig.SUPABASE_URL.isEmpty()||BuildConfig.SUPABASE_KEY.isEmpty()) throw new Exception("Configura SUPABASE_URL y SUPABASE_KEY en gradle.properties (ver README)");
    URL url=new URL(BuildConfig.SUPABASE_URL+route);
    HttpURLConnection c=(HttpURLConnection)url.openConnection();c.setRequestMethod(method);c.setConnectTimeout(12000);c.setReadTimeout(12000);
    c.setRequestProperty("apikey",BuildConfig.SUPABASE_KEY);
    c.setRequestProperty("Authorization","Bearer "+(token.isEmpty()?BuildConfig.SUPABASE_KEY:token));
    c.setRequestProperty("Content-Type","application/json");
    c.setRequestProperty("Prefer","return=representation,resolution=merge-duplicates");
    if(data!=null){c.setDoOutput(true);try(OutputStream out=c.getOutputStream()){out.write(data.toString().getBytes(StandardCharsets.UTF_8));}}
    int code=c.getResponseCode();InputStream in=code<400?c.getInputStream():c.getErrorStream();
    String body="";if(in!=null){try(BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){String line;StringBuilder sb=new StringBuilder();while((line=r.readLine())!=null)sb.append(line);body=sb.toString();}}
    if(code>=400)throw new Exception("HTTP "+code+": "+body);
    if(body.startsWith("["))rows=new JSONArray(body);else if(body.startsWith("{"))obj=new JSONObject(body);else rows=new JSONArray();
    c.disconnect();
   }catch(Exception e){error=e.getMessage();}
   JSONArray resultRows=rows;JSONObject resultObj=obj;String resultError=error;
   MAIN.post(()->callback.done(resultRows,resultObj,resultError));
  });
 }
 public static String encode(String value){try{return java.net.URLEncoder.encode(value,"UTF-8");}catch(Exception e){return value;}}
}
