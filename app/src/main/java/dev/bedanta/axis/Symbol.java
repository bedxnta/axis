package dev.bedanta.axis;

import android.graphics.*;
import android.graphics.drawable.Drawable;

final class Symbol extends Drawable {
    private static final int[] TOOTH={-16,-10,10,16};
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final String name;
    final int size;
    Symbol(String name,int ink,int size){
        this.name=name;this.size=size;
        setBounds(0,0,size,size);
        p.setColor(ink);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    }
    public void draw(Canvas c){
        c.save();c.translate(getBounds().left,getBounds().top);
        c.scale(getBounds().width()/24f,getBounds().height()/24f);
        Path path=new Path();
        switch(name){
            case "Help":
                // Match the gear's visible height, independent of system font size.
                // The previous frame filled the dot using this same paint.
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(2.4f);
                path.moveTo(5.7f,7.4f);
                path.cubicTo(5.7f,.45f,18.3f,.45f,18.3f,7.1f);
                path.cubicTo(18.3f,12.2f,12,11.2f,12,16);
                c.drawPath(path,p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(12,21.35f,1.75f,p);break;
            case "Settings":
                for(int i=0;i<8;i++){
                    for(int j=0;j<4;j++){
                        double a=Math.toRadians(i*45+TOOTH[j]);
                        float r=j==0||j==3?7.8f:10.4f;
                        float x=12+r*(float)Math.sin(a), y=12-r*(float)Math.cos(a);
                        if(i==0&&j==0)path.moveTo(x,y);else path.lineTo(x,y);
                    }
                }
                path.close();c.drawPath(path,p);c.drawCircle(12,12,3.2f,p);break;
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
                path.moveTo(6,4);path.lineTo(18,12);path.lineTo(6,20);path.close();
                p.setStyle(Paint.Style.FILL);c.drawPath(path,p);break;
            case "Reset":
                c.drawArc(3,3,21,21,-135,285,false,p);
                c.drawLine(5.6f,3,5.6f,8,p);c.drawLine(5.6f,8,10.6f,8,p);break;
            default:
                c.drawCircle(12,12,7,p);
                c.drawLine(12,1,12,7,p);c.drawLine(12,17,12,23,p);
                c.drawLine(1,12,7,12,p);c.drawLine(17,12,23,12,p);
        }
        c.restore();
    }
    public int getIntrinsicWidth(){return size;}
    public int getIntrinsicHeight(){return size;}
    public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    public void setAlpha(int a){p.setAlpha(a);}
    public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
}
