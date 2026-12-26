package dev.bedanta.axis;
class ScaleTest extends Face {
    int marks,labels;
    double first,last;
    void circle(double x,double y,double r,int color,double stroke){}
    void needle(double x,double y,double angle,int color){}
    void text(String s,double x,double y,double size,int color){
        if(Math.abs(Math.hypot(x-190,y-328)-108)<.001)labels++;
    }
    void line(double x,double y,double X,double Y,int color,double width){
        if(Math.abs(Math.hypot(X-190,Y-328)-151)>.001)return;
        double angle=Math.toDegrees(Math.atan2(X-190,328-Y));
        if(marks==0)first=angle;
        else assert Math.abs(Angles.delta(angle,last)-2)<2e-5;
        last=angle;marks++;
    }
    public static void main(String[] args){
        for(Palette palette:Palette.values())for(boolean level:new boolean[]{false,true})for(int h=0;h<360;h++){
            ScaleTest t=new ScaleTest();t.colors=palette;
            t.draw(level,h+.33,0,0,null,false,0);
            assert t.marks==180 && t.labels==(level?0:8);
            assert Math.abs(Angles.delta(t.first,t.last)-2)<2e-5;
        }
        Cues c=new Cues();
        for(int dir:new int[]{-1,1}){
            c.reset();int mask=0,count=0,other=0;
            for(int i=0;i<=3600;i++){
                int event=c.compass(Angles.bearing(30+dir*i*.1));
                if(event==Cues.ALIGN){
                    int quadrant=(int)Math.round(Angles.wrap(30+dir*i*.1)/90)%4;
                    mask|=1<<quadrant;count++;
                }
                if(event==Cues.OTHER)other++;
            }
            assert mask==15 && count==4 && other==356;
        }
        c.reset();
        assert c.leveller(0)==Cues.NONE;
        for(int i=1;i<=900;i++)assert c.leveller(i*.1)==Cues.NONE;
        for(int i=900;i>5;i--)assert c.leveller(i*.1)==Cues.NONE;
        assert c.leveller(.5)==Cues.ALIGN;
        assert c.leveller(.6)==Cues.NONE;
        assert c.leveller(.4)==Cues.NONE;
        assert c.leveller(1.2)==Cues.NONE;
        assert c.leveller(0)==Cues.ALIGN;
        System.out.println("2160 dial cases across three palettes, both compass directions, tilt and centre checks passed");
    }
}
