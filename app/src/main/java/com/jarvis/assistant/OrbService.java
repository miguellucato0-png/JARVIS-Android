package com.jarvis.assistant;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OrbService extends Service {
    private WindowManager wm; private View bubble; private boolean expanded=false;
    @Override public void onCreate(){ super.onCreate(); startForegroundNotice(); wm=(WindowManager)getSystemService(WINDOW_SERVICE); showBubble(); }
    private void startForegroundNotice(){
        String id="jarvis_overlay"; if(Build.VERSION.SDK_INT>=26){ NotificationChannel c=new NotificationChannel(id,"JARVIS em execução",NotificationManager.IMPORTANCE_LOW); ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c); }
        Intent open=new Intent(this,MainActivity.class); PendingIntent pi=PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,id):new Notification.Builder(this);
        b.setContentTitle("JARVIS ativo").setContentText("Toque para abrir o assistente.").setSmallIcon(android.R.drawable.ic_dialog_info).setContentIntent(pi).setOngoing(true);
        startForeground(77,b.build());
    }
    private GradientDrawable shape(int color,int stroke){ GradientDrawable d=new GradientDrawable(); d.setShape(GradientDrawable.OVAL); d.setColor(color); d.setStroke(4,stroke); return d; }
    private WindowManager.LayoutParams params(int w,int h){ int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE; return new WindowManager.LayoutParams(w,h,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT); }
    private void showBubble(){
        TextView orb=new TextView(this); orb.setText("◉"); orb.setTextSize(30); orb.setTextColor(Color.rgb(90,230,255)); orb.setGravity(Gravity.CENTER); orb.setBackground(shape(Color.rgb(8,31,52),Color.rgb(55,205,255))); bubble=orb;
        WindowManager.LayoutParams p=params(76,76); p.gravity=Gravity.TOP|Gravity.END; p.x=18; p.y=240;
        orb.setOnTouchListener(new View.OnTouchListener(){ float sx,sy; int ox,oy; boolean moved;
            public boolean onTouch(View v,MotionEvent e){ if(e.getAction()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=p.x;oy=p.y;moved=false;return true;} if(e.getAction()==MotionEvent.ACTION_MOVE){int dx=(int)(e.getRawX()-sx),dy=(int)(e.getRawY()-sy);if(Math.abs(dx)+Math.abs(dy)>8)moved=true;p.x=ox-dx;p.y=oy+dy;wm.updateViewLayout(bubble,p);return true;} if(e.getAction()==MotionEvent.ACTION_UP){if(!moved) openAssistant();return true;}return true; }});
        wm.addView(bubble,p);
    }
    private void openAssistant(){ Intent i=new Intent(this,MainActivity.class); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP); startActivity(i); }
    @Override public int onStartCommand(Intent i,int flags,int startId){ return START_STICKY; }
    @Override public void onDestroy(){ if(wm!=null&&bubble!=null)try{wm.removeView(bubble);}catch(Exception ignored){} super.onDestroy(); }
    @Override public IBinder onBind(Intent i){return null;}
}
