package com.munirrahman.pet.mobile;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
public final class MainActivity extends Activity {
    boolean butterfly,blue,waiting; Garden garden; android.content.SharedPreferences prefs;
    @Override public void onCreate(Bundle state){super.onCreate(state); prefs=getSharedPreferences("pet",MODE_PRIVATE); butterfly=prefs.getBoolean("butterfly",false);blue=prefs.getBoolean("blue",false);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(48),dp(16),dp(24));root.setBackgroundColor(0xff102c25);
        TextView title=new TextView(this);title.setText("Munir Rahman's PET");title.setTextColor(0xffe5f8ed);title.setTextSize(26);root.addView(title);
        TextView sub=new TextView(this);sub.setText("CAT & BUTTERFLY  •  Eng.Munir Rahman");sub.setTextColor(0xffb9dfcc);root.addView(sub);
        garden=new Garden();root.addView(garden,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout row=new LinearLayout(this);root.addView(row);button(row,"Cat",()->select(false,false));button(row,"Orange",()->select(true,false));button(row,"Blue",()->select(true,true));
        Button start=new Button(this);start.setText("Show pet over other apps");root.addView(start);start.setOnClickListener(v->begin());
        Button stop=new Button(this);stop.setText("Stop floating pet");root.addView(stop);stop.setOnClickListener(v->{stopService(new Intent(this,PetService.class));Toast.makeText(this,"Floating pet stopped",Toast.LENGTH_SHORT).show();});
        Button about=new Button(this);about.setText("About");root.addView(about);about.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Munir Rahman's PET 2.0").setMessage("Developer & company: Eng.Munir Rahman\nPhone: +93711717893\nEmail: munirrahmanrahmani0@gmail.com\n\nOffline companion. No screen reading or touch tracking in other apps. The floating pet roams independently.").setPositiveButton("OK",null).show());
        setContentView(root);
    }
    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    void button(LinearLayout row,String text,Runnable r){Button b=new Button(this);b.setText(text);row.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->r.run());}
    void select(boolean b,boolean color){butterfly=b;blue=color;prefs.edit().putBoolean("butterfly",b).putBoolean("blue",color).apply();garden.invalidate(); if(PetService.running)launch();}
    void begin(){if(!Settings.canDrawOverlays(this)){waiting=true;try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}catch(ActivityNotFoundException e){waiting=false;Toast.makeText(this,"Open Settings and allow Appear on top",Toast.LENGTH_LONG).show();}return;} askNotification();}
    @Override protected void onResume(){super.onResume();if(waiting){waiting=false;if(Settings.canDrawOverlays(this))askNotification();}}
    void askNotification(){if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);}else launch();}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==10)launch();}
    void launch(){if(!Settings.canDrawOverlays(this))return;try{startForegroundService(new Intent(this,PetService.class).putExtra("butterfly",butterfly).putExtra("blue",blue));}catch(RuntimeException e){Toast.makeText(this,"Unable to start pet: "+e.getClass().getSimpleName(),Toast.LENGTH_LONG).show();}}
    final class Garden extends View {
        final PetArt art=new PetArt(MainActivity.this);float x,y,tx,ty,heading=1,t;long last;boolean touched;float happy;
        Garden(){super(MainActivity.this);setContentDescription("Touch to guide your selected pet");}
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){x=tx=w*.5f;y=ty=h*.48f;}
        @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN||e.getActionMasked()==MotionEvent.ACTION_MOVE){tx=e.getX();ty=e.getY();touched=true;happy=t+0.6f;return true;}return true;}
        @Override protected void onDraw(Canvas c){long n=SystemClock.uptimeMillis();float dt=last==0?.016f:Math.min(.04f,(n-last)/1000f);last=n;t+=dt;
            c.drawColor(0xff204c3b); if(!touched){tx=getWidth()*(.5f+.27f*(float)Math.sin(t*.65));ty=getHeight()*(.5f+.18f*(float)Math.cos(t*.83));}
            float dx=tx-x,dy=ty-y,d=(float)Math.hypot(dx,dy);float step=Math.min(d,dp(butterfly?155:95)*dt);if(d>1){x+=dx/d*step;y+=dy/d*step;if(butterfly)heading=(float)Math.toDegrees(Math.atan2(dy,dx))+90;else if(Math.abs(dx)>1)heading=dx>0?1:-1;}
            art.draw(c,butterfly,blue,x,y+(butterfly?(float)Math.sin(t*6)*dp(3):0),dp(112),heading,t,d>5,t<happy);if(isShown())postInvalidateOnAnimation();
        }
    }
}
