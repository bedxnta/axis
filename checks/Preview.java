package dev.bedanta.axis;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

public class Preview extends Face {
    Graphics2D g;
    void circle(double x,double y,double r,int ink,double w){
        Shape s=new Ellipse2D.Double(x-r,y-r,r*2,r*2);g.setColor(new Color(ink));
        if(w==0)g.fill(s);else{g.setStroke(new BasicStroke((float)w));g.draw(s);}
    }
    void line(double x,double y,double a,double b,int ink,double w){
        g.setColor(new Color(ink));g.setStroke(new BasicStroke((float)w));g.draw(new Line2D.Double(x,y,a,b));
    }
    void text(String s,double x,double y,double size,int ink){
        g.setColor(new Color(ink));g.setFont(new Font("Monospaced",0,(int)size));
        g.drawString(s,(float)(x-g.getFontMetrics().stringWidth(s)/2.),(float)(y+size*.34));
    }
    void needle(double x,double y,double a,int ink){
        AffineTransform old=g.getTransform();
        g.translate(x,y);g.rotate(Math.toRadians(a));g.setColor(new Color(ink));
        g.fillPolygon(new int[]{0,-14,14},new int[]{-83,0,0},3);g.setTransform(old);
    }
    Font ntype;
    void pill(int x,int y,int w,String s,boolean active){
        int ink=active?BLACK:WHITE;
        if(active || y<720){
            g.setColor(new Color(active?WHITE:0x252525));g.fillRoundRect(x,y,w,52,52,52);
        }
        g.setColor(new Color(ink));g.setFont(new Font("SansSerif",0,16));
        int mid=x+w/2, base=y+26;
        int left=mid-g.getFontMetrics().stringWidth(s)/2;
        if(s.equals("?")){g.drawString(s,left,base+6);return;}
        g.drawString(s,left+14,base+6);
        int i=left-7;
        if(s.equals("Hold")){
            for(int dx:new int[]{-3,3})line(i+dx,base-5,i+dx,base+5,ink,3);
        }else if(s.equals("Compass")){
            circle(i,base,8,ink,1.5);
            line(i-4,base+4,i+4,base-4,ink,2.5);
        }else if(s.equals("Leveller")){
            g.setStroke(new BasicStroke(1.5f));g.drawRoundRect(i-9,base-5,18,10,8,8);
            circle(i,base,2,ink,1.5);
        }else{
            circle(i,base,6,ink,1.5);
            for(int d:new int[]{-1,1}){
                line(i+d*4,base,i+d*9,base,ink,1.5);
                line(i,base+d*4,i,base+d*9,ink,1.5);
            }
        }
    }
    void screen(boolean level){
        g.setColor(new Color(BLACK));g.fillRoundRect(0,0,412,820,38,38);
        g.setColor(new Color(WHITE));g.setFont(ntype);
        g.drawString(level?"Leveller":"Compass",23,56);
        pill(348,16,48,"?",false);
        g.translate(16,level?94:114);draw(level,270,2.4,-1.8,null,false,3);g.translate(-16,level?-94:-114);
        pill(16,662,level?186:380,"Hold",false);
        if(level)pill(210,662,186,"Set zero",false);
        g.setColor(new Color(0x191919));g.fillRoundRect(16,734,380,62,62,62);
        pill(21,739,185,"Compass",!level);pill(206,739,185,"Leveller",level);
    }
    static void testHeading(){
        for(int hz:new int[]{25,50,60,90,100,120,144,200}){
            Heading f=new Heading();
            long step=1000000000L/hz,t=step;
            double a=f.update(359.6,t);
            for(int i=1;i<=hz*30;i++){
                double raw=359.6+.55*Math.sin(i*.1)+.24*Math.cos(i*.23);
                assert f.update(Angles.wrap(raw),t+=step)==a;
            }
            for(int i=0;i<hz;i++)a=f.update(Angles.wrap(359.6+30.0*(i+1)/hz),t+=step);
            assert Math.abs(Angles.delta(a,29.6))<5;
            for(int i=0;i<hz;i++)a=f.update(29.6,t+=step);
            assert Math.abs(Angles.delta(a,29.6))<.86;
            for(int i=0;i<hz;i++)a=f.update(Angles.wrap(29.6-31.0*(i+1)/hz),t+=step);
            assert Math.abs(Angles.delta(a,358.6))<5;
            f.reset();assert f.update(180,t+=step)==180;
            System.out.println(hz+" Hz: stationary, forward, settle, reverse, reset passed");
        }
    }
    public static void main(String[] args)throws Exception{
        assert Angles.delta(1,359)==2; assert Math.abs(Angles.slope(30,30,0,0)-45)<.0001; assert Angles.slope(30,30,30,30)<.0001;
        assert Angles.delta(359,1)==-2;
        assert Angles.bearing(359.8)==0;
        assert Angles.direction(270).equals("W");
        assert Angles.direction(42).equals("NE");
        assert Angles.tilt(0,0,9.81)==0;
        assert Math.abs(Angles.tilt(-1,0,1)+45)<1e-6;
        BufferedImage img=new BufferedImage(888,864,BufferedImage.TYPE_INT_RGB);
        testHeading();
        Preview p=new Preview();
        p.ntype=Font.createFont(Font.TRUETYPE_FONT,new File("app/src/main/assets/ntype82.otf")).deriveFont(32f);
        System.out.println(p.ntype.getFontName());Graphics2D g=p.g=img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x303030));g.fillRect(0,0,888,864);
        g.translate(22,22);p.screen(false);g.translate(432,0);p.screen(true);
        ImageIO.write(img,"png",new File("Axis-1.0.png"));
    }
}

