package cn.star.pair;
import android.app.*;
import android.app.job.*;
import android.content.*;

public class UpdateJob extends JobService {
 private volatile JobParameters active;
 public boolean onStartJob(JobParameters params){
  active=params;
  new Thread(()->{
   try{
    Updates.Release release=Updates.latest(this);
    NotificationManager manager=getSystemService(NotificationManager.class);
    if(release!=null && active==params && manager.areNotificationsEnabled()){
     Intent launch=new Intent(this,Main.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP);
     PendingIntent open=PendingIntent.getActivity(this,0,launch,PendingIntent.FLAG_IMMUTABLE);
     manager.notify(7,new Notification.Builder(this,"versions")
       .setSmallIcon(android.R.drawable.stat_sys_download_done).setOnlyAlertOnce(true)
       .setContentTitle("星愿衣橱有新版本").setContentText("请家长点击查看并确认更新")
       .setAutoCancel(true).setContentIntent(open).build());
    }
   }catch(Exception ignored){}finally{if(active==params)jobFinished(params,false);}
  }).start();return true;
 }
 public boolean onStopJob(JobParameters params){active=null;return false;}
}
