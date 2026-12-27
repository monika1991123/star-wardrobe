package cn.star.pair;
import android.app.*;
import android.app.job.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.widget.Toast;
import java.net.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.Arrays;
import org.json.JSONObject;

final class Updates {
 static final String ROOT="https://raw.githubusercontent.com/monika1991123/star-wardrobe/main/download/";
 final Main a;
 boolean busy,settings;
 Updates(Main activity){a=activity;}
 static class Release {
  final int code; final String digest;
  Release(JSONObject obj)throws Exception{
   code=obj.getInt("versionCode");digest=obj.getString("sha256");
   if(code<1||!digest.matches("[0-9a-f]{64}"))throw new IOException();
  }
 }
 static void fetch(String path,OutputStream target,int limit)throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL(ROOT+path).openConnection();
  c.setConnectTimeout(8000);c.setReadTimeout(15000);c.setInstanceFollowRedirects(false);
  c.setUseCaches(false);
  try{
   if(c.getResponseCode()!=200)throw new IOException();
   try(InputStream in=c.getInputStream()){
    byte[] buf=new byte[8192];int n;
    while((n=in.read(buf))!=-1){
     if((limit-=n)<0)throw new IOException();
     target.write(buf,0,n);
    }
   }
  }finally{c.disconnect();}
 }
 static PackageInfo installed(Context c)throws Exception{
  return c.getPackageManager().getPackageInfo(c.getPackageName(),PackageManager.GET_SIGNATURES);
 }
 static Release latest(Context c)throws Exception{
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  fetch("latest.json",out,4096);
  Release r=new Release(new JSONObject(out.toString("UTF-8")));
  return r.code>installed(c).versionCode?r:null;
 }
 void init(){
  try{
   NotificationManager nm=a.getSystemService(NotificationManager.class);
   nm.createNotificationChannel(new NotificationChannel("versions","游戏更新",NotificationManager.IMPORTANCE_DEFAULT));
   JobScheduler jobs=a.getSystemService(JobScheduler.class);
   if(jobs.getPendingJob(77)==null)jobs.schedule(new JobInfo.Builder(77,new ComponentName(a,UpdateJob.class))
    .setPeriodic(12*60*60*1000L).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).build());
   if(android.os.Build.VERSION.SDK_INT>=33 && !nm.areNotificationsEnabled()){
    android.content.SharedPreferences prefs=a.getPreferences(0);
    if(!prefs.getBoolean("asked",false)){
     prefs.edit().putBoolean("asked",true).apply();
     a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},4);
    }
   }
  }catch(Exception ignored){}
  check(false);
 }
 void toast(String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
 void check(boolean manual){
  if(busy)return;busy=true;
  if(manual)toast("正在检查 GitHub 上的新版本…");
  new Thread(()->{
   try{
    Release r=latest(a);String name=installed(a).versionName;
    a.runOnUiThread(()->{
     busy=false;if(a.isDestroyed()||a.isFinishing())return;
     if(r==null){if(manual)toast("已是最新版本 "+name);return;}
     new AlertDialog.Builder(a).setTitle("星愿衣橱有新版本")
      .setMessage("当前版本 "+name+"。请家长确认是否从 GitHub 下载并覆盖安装，保留本机进度。")
      .setNegativeButton("稍后",null).setPositiveButton("更新",(d,i)->download(r)).show();
    });
   }catch(Exception e){a.runOnUiThread(()->{busy=false;if(manual)toast("无法连接更新源，请检查网络后再试");});}
  }).start();
 }
 void download(Release r){
  if(busy)return;busy=true;toast("正在下载和验证安装包…");
  new Thread(()->{
   File f=ApkProvider.file(a);
   try{
    MessageDigest md=MessageDigest.getInstance("SHA-256");
    try(OutputStream os=new java.security.DigestOutputStream(new FileOutputStream(f),md)){
     fetch("Star-"+r.code+".apk",os,64*1024*1024);
    }
    StringBuilder hex=new StringBuilder();
    for(byte b:md.digest())hex.append(String.format("%02x",b&255));
    if(!r.digest.equals(hex.toString()))throw new IOException();
    PackageInfo apk=a.getPackageManager().getPackageArchiveInfo(f.getPath(),PackageManager.GET_SIGNATURES);
    PackageInfo old=installed(a);
    if(apk==null||!old.packageName.equals(apk.packageName)||apk.versionCode!=r.code||
       apk.versionCode<=old.versionCode||old.signatures==null||old.signatures.length!=1||
       !Arrays.equals(old.signatures,apk.signatures))throw new IOException();
    a.runOnUiThread(()->{busy=false;if(!a.isDestroyed()&&!a.isFinishing())install();});
   }catch(Exception e){f.delete();a.runOnUiThread(()->{busy=false;toast("下载或验证失败，未安装。请稍后再试");});}
  }).start();
 }
 void resume(){
  if(settings){settings=false;if(a.getPackageManager().canRequestPackageInstalls())install();else toast("未授权安装，已取消");}
 }
 void install(){
  try{
   if(!a.getPackageManager().canRequestPackageInstalls()){
    settings=true;
    a.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())));
    return;
   }
   a.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(ApkProvider.URI,"application/vnd.android.package-archive")
     .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
  }catch(Exception e){settings=false;toast("无法打开系统安装器，请检查安装权限");}
 }
}
