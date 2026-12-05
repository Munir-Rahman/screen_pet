package com.munirrahman.pet.mobile;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
public final class PetService extends Service {
    static volatile boolean running; private static final int ID=217;private static final String CHANNEL="pet_overlay";
    WindowManager wm; WindowManager.LayoutParams lp; PetView view; Handler handler=new Handler(Looper.getMainLooper()); boolean butterfly,blue; float x,y,t,heading=1; int size; long last; float targetX,targetY; long nextTarget; java.util.Random random=new java.util.Random();
    @Override public IBinder onBind(Intent i){return null;}
    @Override public int onStartCommand(Intent i,int flags,int startId){if(i!=null && "STOP".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
        if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
        butterfly=i!=null&&i.getBooleanExtra("butterfly",false);blue=i!=null&&i.getBooleanExtra("blue",false);
        NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Floating pet",NotificationManager.IMPORTANCE_LOW));
        PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,PetService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        Notification notification=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_gallery).setContentTitle("Munir Rahman's PET").setContentText("Floating "+(butterfly?"butterfly":"cat")+" is active").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Stop pet",stop).build()).build();
        try{startForeground(ID,notification);if(view==null){wm=getSystemService(WindowManager.class);size=(int)(92*getResources().getDisplayMetrics().density);lp=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.LEFT;lp.alpha=.72f; x=20;y=100;lp.x=(int)x;lp.y=(int)y;view=new PetView();wm.addView(view,lp);last=SystemClock.uptimeMillis();handler.post(tick);}running=true;}catch(RuntimeException ex){stopSelf();}return START_NOT_STICKY;
    }
    final Runnable tick=new Runnable(){@Override public void run(){if(view==null)return;if(!Settings.canDrawOverlays(PetService.this)){stopSelf();return;}long now=SystemClock.uptimeMillis();float dt=Math.min(.06f,(now-last)/1000f);last=now;t+=dt;
        android.graphics.Point display=new android.graphics.Point();wm.getDefaultDisplay().getRealSize(display);int maxX=Math.max(0,display.x-size),maxY=Math.max(0,display.y-size-60);
        if(now>=nextTarget){targetX=random.nextFloat()*maxX;targetY=butterfly?random.nextFloat()*maxY:maxY;nextTarget=now+2500+random.nextInt(3500);}
        float dx=targetX-x,dy=targetY-y,d=(float)Math.hypot(dx,dy);float speed=(butterfly?125:70)*getResources().getDisplayMetrics().density;float step=Math.min(d,speed*dt);if(d>1){x+=dx/d*step;y+=dy/d*step;if(butterfly)heading=(float)Math.toDegrees(Math.atan2(dy,dx))+90;else if(Math.abs(dx)>1)heading=dx>0?1:-1;}
        x=Math.max(0,Math.min(maxX,x));y=Math.max(0,Math.min(maxY,y));lp.x=(int)x;lp.y=(int)Math.max(0,Math.min(maxY,y+(butterfly?Math.sin(t*5)*4:0)));view.moving=d>4;
        try{wm.updateViewLayout(view,lp);view.invalidate();}catch(RuntimeException ex){stopSelf();return;}handler.postDelayed(this,40);
    }};
    final class PetView extends View{final PetArt art=new PetArt(PetService.this);boolean moving;PetView(){super(PetService.this);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}@Override protected void onDraw(Canvas c){art.draw(c,butterfly,blue,getWidth()/2f,getHeight()/2f,size*.96f,heading,t,moving,false);}}
    @Override public void onDestroy(){running=false;handler.removeCallbacksAndMessages(null);if(view!=null&&wm!=null){try{wm.removeView(view);}catch(RuntimeException ignored){}view=null;}stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
