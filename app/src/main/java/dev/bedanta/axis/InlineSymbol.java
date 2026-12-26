package dev.bedanta.axis;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.style.ReplacementSpan;

/** Only the icon occupies this span. Android measures and draws the label normally. */
final class InlineSymbol extends ReplacementSpan {
    private final Symbol symbol;
    private final int width,gap;

    InlineSymbol(String name,int color,int size,int spacing){
        symbol=new Symbol(name,color,size);
        width=Math.round(ControlLayout.iconWidth(name,size));
        gap=spacing;
    }
    @Override public int getSize(Paint paint,CharSequence text,int start,int end,
                                 Paint.FontMetricsInt metrics){
        if(metrics!=null)paint.getFontMetricsInt(metrics);
        return width+gap;
    }
    @Override public void draw(Canvas canvas,CharSequence text,int start,int end,
                               float x,int top,int baseline,int bottom,Paint paint){
        canvas.save();
        canvas.translate(x+(width-symbol.size)/2f,(top+bottom-symbol.size)/2f);
        symbol.draw(canvas);
        canvas.restore();
    }
}
