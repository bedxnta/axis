package dev.bedanta.axis;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;

class ControlTest {
    public static void main(String[] args){
        FontRenderContext context=new FontRenderContext(null,true,true);
        int cases=0;
        for(String label:new String[]{"Hold","Resume","Set zero","Reset","Compass","Leveller"})
        for(int width:new int[]{120,150,186,189,380,388})
        for(float density:new float[]{1,2.625f,3,3.5f})
        for(float fontScale:new float[]{.85f,1,1.3f,2}){
            Font font=new Font("SansSerif",Font.PLAIN,Math.round(16*density*fontScale));
            Rectangle2D r=font.createGlyphVector(context,label).getVisualBounds();
            float l=(float)r.getMinX(),t=(float)r.getMinY(),right=(float)r.getMaxX(),b=(float)r.getMaxY();
            float icon=ControlLayout.iconWidth(label,Math.round(19*density));
            float available=(width-16)*density;
            ControlLayout box=new ControlLayout();
            box.place(available,42*density,icon,8*density,l,t,right,b);
            float leftEdge=box.iconX-icon/2;
            float rightEdge=box.textX+right;
            assert Math.abs(leftEdge+rightEdge)<.001;
            assert Math.abs(2*box.baseline+t+b)<.001;
            assert Math.abs(box.textX+l-(box.iconX+icon/2)-8*density)<.001;
            assert (rightEdge-leftEdge)*box.scale<=available+.001;
            assert (b-t)*box.scale<=42*density+.001;
            cases++;
        }
        System.out.println(cases+" centred button layouts passed");
    }
}
