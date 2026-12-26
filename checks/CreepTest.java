package dev.bedanta.axis;

import java.util.Random;

/** Use the actual digits passed to the dial to check the feedback decisions. */
class CreepTest extends Face {
    private String digits;
    private final Heading filter=new Heading();
    private final Cues cues=new Cues();
    private int previous=-1,clicks=0;
    void circle(double x,double y,double r,int color,double width){}
    void needle(double x,double y,double angle,int color){}
    void text(String s,double x,double y,double size,int color){}
    void line(double x,double y,double x1,double y1,int color,double width){}
    void scaleMarks(boolean level,double heading){}
    void grid(boolean level){}
    void digits(String text,double x,double y,double pitch){digits=text;}

    void frame(double raw,long nanos){
        double angle=filter.update(raw,nanos);
        int actual=draw(false,angle,0,0,null,false,0);
        int displayed=Integer.parseInt(digits);
        int event=cues.compass(actual);
        assert actual==displayed;
        if(displayed==previous||previous<0)assert event==Cues.NONE;
        else{
            assert event==(displayed%90==0?Cues.ALIGN:Cues.OTHER);
            clicks++;
        }
        previous=displayed;
    }
    static void sweep(int hz,double speed,double noise){
        CreepTest t=new CreepTest();
        Random r=new Random(42);
        int seconds=Math.min(60,(int)Math.ceil(360/Math.max(1,Math.abs(speed))));
        for(int i=0;i<=hz*seconds;i++){
            double sec=i/(double)hz;
            double jitter=noise*(.45*Math.sin(2*Math.PI*sec*1.8)+.55*(2*r.nextDouble()-1));
            t.frame(Angles.wrap(252+sec*speed+jitter),1000000000L+Math.round(sec*1e9));
        }
        if(speed==0)assert t.clicks==0:"stationary ticks "+t.clicks;
        else assert t.clicks>0:hz+"Hz, speed "+speed;
    }
    public static void main(String[] args){
        int runs=0;
        for(int hz:new int[]{25,60,90,120,144,200}){
            for(int dir:new int[]{1,-1}){
                for(double speed:new double[]{.02,.05,.1,.2,.3,.4,.5,1,2,4,6,12,30,90,180}){
                    sweep(hz,speed*dir,0);sweep(hz,speed*dir,.05);runs+=2;
                }
            }
            for(double jitter:new double[]{.02,.05,.12,.24,.5}){sweep(hz,0,jitter);runs++;}
        }
        CreepTest t=new CreepTest();
        for(int i=0;i<=6000;i++){
            double s=i*.01;
            t.frame(252+.1*Math.min(Math.min(s,60-s),10),1000000000L+i*10000000L);
            if(i==3000)assert t.clicks==1 && t.previous==253;
        }
        assert t.clicks==2 && t.previous==252;
        assert t.draw(true,0,0,0,null,false,0)==-1;
        assert t.draw(false,0,0,0,"WAITING",false,0)==-1;
        System.out.println(runs+" motion and rest checks matched actual digits. 252 to 253, wait, reverse passed.");
    }
}
