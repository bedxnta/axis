package dev.bedanta.axis;

/** Use the integer returned by Face.draw. There is no speed or timing threshold. */
final class Cues {
    static final int NONE=0,OTHER=1,ALIGN=2;
    private int previous=-1;
    private boolean aligned=true;
    void reset(){previous=-1;aligned=true;}
    int compass(int shown){
        if(shown==previous)return NONE;
        int from=previous;
        previous=shown;
        if(from<0 || shown<0)return NONE;
        return shown%90==0 ? ALIGN : OTHER;
    }
    int leveller(double tilt){
        if(tilt>=1.1)aligned=false;
        if(!aligned&&tilt<=.5){
            aligned=true;
            return ALIGN;
        }
        return NONE;
    }
}
