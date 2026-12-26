package dev.bedanta.axis;

/** Geometry relative to the centre of the pill, shared by Android and the preview. */
final class ControlLayout {
    float iconX,textX,baseline,scale;

    // Visible width in the 24-unit Symbol viewport, including the stroke.
    static float iconWidth(String label,float size){
        float units;
        switch(label){
            case "Hold":units=11.5f;break;
            case "Resume":units=12;break;
            case "Reset":units=19.8f;break;
            case "Compass":units=21.8f;break;
            case "Leveller":units=22.8f;break;
            default:units=23.8f;
        }
        return units*size/24;
    }

    void place(float available,float height,float iconWidth,float gap,
               float left,float top,float right,float bottom){
        float width=iconWidth+gap+right-left;
        scale=Math.min(1f,Math.min(available/Math.max(1,width),height/Math.max(1,bottom-top)));
        iconX=(iconWidth-width)/2;
        textX=width/2-right;
        baseline=-(top+bottom)/2;
    }
}
