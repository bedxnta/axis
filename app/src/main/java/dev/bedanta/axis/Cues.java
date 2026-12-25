package dev.bedanta.axis;

final class Cues {
    static final int NONE=0,OTHER=1,ALIGN=2;
    final Detents steps=new Detents();
    boolean aligned=true;
    long last;
    int previous=-1;
    void reset(){
        steps.reset();aligned=true;last=0;previous=-1;
    }
    int compass(double angle,long time){
        int step=steps.sample(angle,time);
        // Use exactly the same rounding and wrap as the three-digit readout.
        int shown=Angles.bearing(angle);
        int distance=Math.min(shown%90,90-shown%90);
        if(previous<0)aligned=distance==0;
        previous=shown;
        if(distance>5)aligned=false;
        if(!aligned&&distance==0){
            aligned=true;
            last=time;
            return ALIGN;
        }
        if(step!=0&&step!=Detents.CARDINAL&&distance>2&&time-last>=155){
            last=time;
            return OTHER;
        }
        return NONE;
    }
    int leveller(double tilt){
        // Rearm outside the centre ring so hand tremor cannot repeat the tone.
        if(tilt>=1.1)aligned=false;
        if(!aligned&&tilt<=.5){
            aligned=true;
            return ALIGN;
        }
        return NONE;
    }
}
