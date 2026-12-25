package dev.bedanta.axis;

import android.graphics.*;
import android.graphics.drawable.Drawable;

final class Symbol extends Drawable {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final String name;
    Symbol(String name,int ink,int size){
        this.name=name;
        setBounds(0,0,size,size);
        p.setColor(ink);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    }
    public void draw(Canvas c){
        c.save();c.translate(getBounds().left,getBounds().top);
        c.scale(getBounds().width()/24f,getBounds().height()/24f);
        Path path=new Path();
        switch(name){
            case "Compass":
                c.drawCircle(12,12,10,p);
                path.moveTo(17,7);path.lineTo(14,14);path.lineTo(7,17);path.lineTo(10,10);path.close();
                c.drawPath(path,p);break;
            case "Leveller":
                c.drawRoundRect(1.5f,6,22.5f,18,5,5,p);
                c.drawCircle(12,12,3,p);break;
            case "Hold":
                p.setStrokeWidth(3.5f);c.drawLine(8,6,8,18,p);c.drawLine(16,6,16,18,p);break;
            case "Resume":
                path.moveTo(6,4);path.lineTo(19,12);path.lineTo(6,20);path.close();
                p.setStyle(Paint.Style.FILL);c.drawPath(path,p);break;
            case "Reset":
                c.drawArc(4,4,20,20,-135,285,false,p);
                c.drawLine(6,2,6,7,p);c.drawLine(6,7,11,7,p);break;
            default:
                c.drawCircle(12,12,7,p);
                c.drawLine(12,1,12,7,p);c.drawLine(12,17,12,23,p);
                c.drawLine(1,12,7,12,p);c.drawLine(17,12,23,12,p);
        }
        c.restore();
    }
    public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    public void setAlpha(int a){p.setAlpha(a);}
    public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
}
