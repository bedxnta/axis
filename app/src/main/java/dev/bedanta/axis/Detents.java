package dev.bedanta.axis;

/** Crossings of five-degree marks with reversal hysteresis and a tick rate limit. */
final class Detents {
    static final int NONE=0,TICK=1,MAJOR=2,CARDINAL=3;
    private double previous=Double.NaN;
    private int mark;
    private long last;
    void reset(){previous=Double.NaN;last=0;}
    int sample(double angle,long now){
        if(Double.isNaN(previous)){
            previous=angle;mark=(int)Math.round(angle/5)*5;return NONE;
        }
        double delta=Angles.delta(angle,previous);
        previous=angle;
        if(Math.abs(delta)>45){reset();return NONE;}
        double offset=Angles.delta(angle,mark);
        int dir=offset>=0?1:-1;
        if(Math.abs(offset)<4.65)return NONE;
        int result=NONE;
        while(Math.abs(offset)>=4.65){
            mark=(mark+dir*5+360)%360;
            result=Math.max(result,mark%90==0?CARDINAL:mark%15==0?MAJOR:TICK);
            offset-=dir*5;
        }
        if(result!=CARDINAL && now-last<55)return NONE;
        last=now;
        return result;
    }
}
