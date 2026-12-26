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
        int ink=active?colors.bg:colors.fg;
        if(active || y<720){
            g.setColor(new Color(active?colors.fg:colors.control));g.fillRoundRect(x,y,w,52,52,52);
        }
        g.setColor(new Color(ink));g.setFont(new Font("SansSerif",0,16));
        Rectangle2D bounds=g.getFont().createGlyphVector(g.getFontRenderContext(),s).getVisualBounds();
        ControlLayout layout=new ControlLayout();
        float icon=ControlLayout.iconWidth(s,19);
        layout.place(w-16,44,icon,8,(float)bounds.getMinX(),(float)bounds.getMinY(),
            (float)bounds.getMaxX(),(float)bounds.getMaxY());
        AffineTransform saved=g.getTransform();
        g.translate(x+w/2.,y+26);
        g.scale(layout.scale,layout.scale);
        g.drawString(s,layout.textX,layout.baseline);
        g.translate(layout.iconX,0);
        int i=0,base=0;
        if(s.equals("Hold")){
            for(int dx:new int[]{-3,3})line(i+dx,base-5,i+dx,base+5,ink,3);
        }else if(s.equals("Compass")){
            circle(i,base,8,ink,1.5);
            line(i-4,base+4,i+4,base-4,ink,2.5);
        }else if(s.equals("Leveller")){
            g.setStroke(new BasicStroke(1.5f));g.drawRoundRect(i-8,base-5,16,10,8,8);
            circle(i,base,2,ink,1.5);
        }else{
            circle(i,base,6,ink,1.5);
            for(int d:new int[]{-1,1}){
                line(i+d*4,base,i+d*9,base,ink,1.5);
                line(i,base+d*4,i,base+d*9,ink,1.5);
            }
        }
        g.setTransform(saved);
    }
    void screen(boolean level){
        g.setColor(new Color(colors.bg));g.fillRoundRect(0,0,412,820,38,38);
        g.setColor(new Color(colors.fg));g.setFont(ntype);
        g.drawString(level?"Leveller":"Compass",23,56);
        circle(316,42,24,colors.control,0);
        Path2D help=new Path2D.Double();
        help.moveTo(309.7,37.4);
        help.curveTo(309.7,30.45,322.3,30.45,322.3,37.1);
        help.curveTo(322.3,42.2,316,41.2,316,46);
        g.setStroke(new BasicStroke(2.4f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.setColor(new Color(colors.fg));g.draw(help);circle(316,51.35,1.75,colors.fg,0);
        circle(372,42,24,colors.control,0);
        Path2D cog=new Path2D.Double();
        for(int i=0;i<8;i++)for(int offset:new int[]{-16,-10,10,16}){
            double a=Math.toRadians(45*i+offset),r=Math.abs(offset)==16?7.8:10.4;
            double px=372+Math.sin(a)*r,py=42-Math.cos(a)*r;
            if(i==0&&offset==-16)cog.moveTo(px,py);else cog.lineTo(px,py);
        }
        cog.closePath();g.setStroke(new BasicStroke(1.8f));g.setColor(new Color(colors.fg));
        g.draw(cog);circle(372,42,3.2,colors.fg,1.8);
        g.translate(16,level?94:114);draw(level,270,2.4,-1.8,null,false,3);g.translate(-16,level?-94:-114);
        pill(16,662,level?186:380,"Hold",false);
        if(level)pill(210,662,186,"Set zero",false);
        g.setColor(new Color(colors.rail));g.fillRoundRect(16,734,380,62,62,62);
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
        if(args.length>0)p.colors=Palette.valueOf(args[0]);
        p.ntype=Font.createFont(Font.TRUETYPE_FONT,new File("app/src/main/assets/ntype82.otf")).deriveFont(32f);
        System.out.println(p.ntype.getFontName());Graphics2D g=p.g=img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x303030));g.fillRect(0,0,888,864);
        g.translate(22,22);p.screen(false);g.translate(432,0);p.screen(true);
        ImageIO.write(img,"png",new File("Axis-1.1.png"));
    }
}
