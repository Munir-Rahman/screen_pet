package com.munirrahman.pet.mobile;
import android.content.Context;
import android.graphics.*;
import java.io.IOException;
import java.io.InputStream;
final class PetArt {
    final Bitmap cat, wings;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    PetArt(Context c) { cat=load(c,"cat.png"); wings=load(c,"wings.png"); }
    private Bitmap load(Context c,String name) { try(InputStream i=c.getAssets().open(name)) { return BitmapFactory.decodeStream(i); } catch(IOException e){throw new IllegalStateException(e);} }
    void draw(Canvas c, boolean butterfly, boolean blue, float x,float y,float size,float direction,float time,boolean moving,boolean happy) {
        c.save(); c.translate(x,y);
        if(butterfly){ c.rotate(direction); int f=(int)(time*15)%12; p.setFilterBitmap(true); c.drawBitmap(wings,new Rect(f*32,blue?32:0,f*32+32,blue?64:32),new RectF(-size/2,-size/2,size/2,size/2),p); }
        else { if(direction<0)c.scale(-1,1); int row=happy?7:moving?1:((int)(time/8)%3==2?3:0); int f=(int)(time*(moving?9:3))%4; p.setFilterBitmap(false); float h=size*44/56; c.drawBitmap(cat,new Rect(f*28,row*22,f*28+28,row*22+22),new RectF(-size/2,-h/2,size/2,h/2),p); }
        c.restore();
    }
}
