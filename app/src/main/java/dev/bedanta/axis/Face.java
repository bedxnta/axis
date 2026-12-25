package dev.bedanta.axis;


import static java.lang.Math.*;

abstract class Face {
    static final int WHITE=0xfff4f3ef, GREY=0xffa6a6a6, RED=0xffff3d30, LINE=0xff414141, BLACK=0xff090909;
    static final String[] FONT={"3e5149453e","00427f4000","4261514946","2141454b31","1814127f10","2745454539","3c4a494930","0171090503","3649494936","064949291e","0808080808","0000606000"};
    static final int[][] COLUMNS=new int[FONT.length][5];
    static final double[] SIN=new double[360],COS=new double[360];
    static final int[] RINGS={32,73,104};
    static final String[] READOUT=new String[360];
    static {
        for(int i=0;i<360;i++){
            SIN[i]=sin(toRadians(i));COS[i]=cos(toRadians(i));
            READOUT[i]=(i<10?"00":i<100?"0":"")+i;
        }
        for(int i=0;i<FONT.length;i++)for(int j=0;j<5;j++)
            COLUMNS[i][j]=Integer.parseInt(FONT[i].substring(2*j,2*j+2),16);
    }
    // Immutable geometry shared by Android and the desktop checks.
    static final float[] MAJOR=marks(true),MINOR=marks(false);
    static final float[] COMPASS_GRID=points(40),LEVEL_GRID=points(74);
    private static float[] marks(boolean major){
        float[] out=new float[(major?36:144)*4];
        int k=0,r=major?132:143;
        for(int i=0;i<360;i+=2)if((i%10==0)==major){
            out[k++]=(float)(190+r*SIN[i]);out[k++]=(float)(328-r*COS[i]);
            out[k++]=(float)(190+151*SIN[i]);out[k++]=(float)(328-151*COS[i]);
        }
        return out;
    }
    private static float[] points(int limit){
        float[] out=new float[17*17*2];int k=0;
        for(int i=-8;i<=8;i++)for(int j=-8;j<=8;j++)if(i*i+j*j<limit){
            out[k++]=190+i*14;out[k++]=328+j*14;
        }
        return java.util.Arrays.copyOf(out,k);
    }
    void grid(boolean level){
        float[] a=level?LEVEL_GRID:COMPASS_GRID;
        for(int i=0;i<a.length;i+=2)circle(a[i],a[i+1],1,LINE,0);
    }
    void scaleMarks(boolean level,double heading){
        double c=cos(toRadians(heading)),s=sin(toRadians(heading));
        int big=0,small=0;
        for(int i=0;i<180;i++){
            boolean major=i%5==0;
            float[] a=major?MAJOR:MINOR;
            int k=major?big:small;
            if(major)big+=4;else small+=4;
            double x=a[k]-190,y=a[k+1]-328,X=a[k+2]-190,Y=a[k+3]-328;
            line(190+x*c+y*s,328+y*c-x*s,190+X*c+Y*s,328+Y*c-X*s,
                 !level&&i==0?RED:major?WHITE:0xff747474,major?2:1);
        }
    }
    abstract void circle(double x,double y,double r,int color,double stroke);
    abstract void line(double x,double y,double X,double Y,int color,double width);
    abstract void text(String s,double x,double y,double size,int color);
    abstract void needle(double x,double y,double angle,int color);
    void digits(String s,double center,double y,double pitch){
        double left=center-(s.length()*6-2)*pitch/2;
        for(int n=0;n<s.length();n++){
            char c=s.charAt(n);
            int[] bits=COLUMNS["0123456789-.".indexOf(c)];
            for(int i=0;i<5;i++){
                int column=bits[i];
                for(int j=0;j<7;j++) if((column&(1<<j))!=0)
                    circle(left+i*pitch,y+j*pitch,.405*pitch,WHITE,0);
            }
            left+=6*pitch;
        }
        // An eight-dot superscript, independent of the centred numeral grid.
        for(int i=0;i<360;i+=45)
            circle(left+pitch*(.25+.92*COS[i]),y+pitch*(.55+.92*SIN[i]),pitch*.275,RED,0);
    }
    String decimal(double a){
        long tenths=round(abs(a)*10);
        return (tenths/10)+"."+(tenths%10);
    }
    String signed(double a){return (a<=-.05?"-":"+")+decimal(a)+"°";}
    void draw(boolean level,double heading,double x,double y,String status,boolean relative,double slope){
        double cx=190,cy=328;
        boolean live=status==null;
        int h=Angles.bearing(heading);
        String value=!live?"---":level?decimal(slope):READOUT[h];
        digits(value,cx,26,value.length()>4?8:10);
        if(live)text(level?(slope<=.5?"LEVEL":"TILT"):Angles.direction(h),cx,119,20,WHITE);
        // At a displayed cardinal bearing, align the needle, ring and index exactly.
        if(level||!live)heading=0;
        else if(h%90==0)heading=h;
        double sh=sin(toRadians(heading)),ch=cos(toRadians(heading));
        circle(cx,cy,156,LINE,1);
        circle(cx,cy,127,LINE,1);
        scaleMarks(level,heading);
        // Diagonal labels fall halfway between two evenly spaced ticks.
        if(!level&&live)for(int i=0;i<360;i+=45){
            double u=SIN[i]*ch-COS[i]*sh,v=-(COS[i]*ch+SIN[i]*sh);
                text(Angles.direction(i),cx+108*u,cy+108*v,i%90==0?19:12,i==0?RED:i%90==0?WHITE:GREY);
        }
        grid(level);
        if(level){
            for(int r:RINGS)circle(cx,cy,r,LINE,1);
            line(cx-126,cy,cx+126,cy,LINE,1);
            line(cx,cy-126,cx,cy+126,LINE,1);
            circle(cx,cy,24,WHITE,1.5);
            if(live){
                double k=min(12,102/max(.01,hypot(x,y)));
                double bx=cx+x*k,by=cy-y*k;
                circle(bx,by,18,RED,0);
                circle(bx,by,4,BLACK,0);
            }
        }else{
            line(cx,cy-163,cx,cy-144,RED,4);
            circle(cx,cy,84,LINE,1);
            if(live){
                needle(cx,cy,-heading,RED);
                needle(cx,cy,180-heading,WHITE);
                circle(cx,cy,10,BLACK,0);
                circle(cx,cy,4,WHITE,0);
            }
        }
        if(level&&live){
            text("X "+signed(x),105,523,16,WHITE);
            text("Y "+signed(y),275,523,16,WHITE);
        }
        if(!live)text(status,cx,119,13,RED);
    }
}
