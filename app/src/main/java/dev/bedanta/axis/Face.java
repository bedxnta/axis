package dev.bedanta.axis;


import static java.lang.Math.*;

abstract class Face {
    enum Palette {
        LIGHT(0xfffafaf8,0xff171717,0xff535353,0xffc9271c,0xffc7c7c3,0xff737370,
              0xffe4e4e1,0xffebebe8,0xffefefed,0xffffffff,0xff393939),
        DARK(0xff090909,0xfff4f3ef,0xffaaaaaa,0xffff4034,0xff414141,0xff818181,
             0xff252525,0xff191919,0xff141414,0xff282828,0xffd0d0d0),
        AMOLED(0xff000000,0xfff4f3ef,0xffaaaaaa,0xffff4034,0xff383838,0xff808080,
               0xff1b1b1b,0xff111111,0xff000000,0xff121212,0xffd0d0d0);
        final int bg,fg,muted,accent,line,tick,control,rail,sheet,card,body;
        Palette(int bg,int fg,int muted,int accent,int line,int tick,int control,
                int rail,int sheet,int card,int body){
            this.bg=bg;this.fg=fg;this.muted=muted;this.accent=accent;
            this.line=line;this.tick=tick;this.control=control;this.rail=rail;
            this.sheet=sheet;this.card=card;this.body=body;
        }
        static Palette resolve(String choice,boolean night){
            switch(choice){
                case "Light":return LIGHT;
                case "Dark":return DARK;
                case "AMOLED":return AMOLED;
                default:return night?DARK:LIGHT;
            }
        }
    }
    Palette colors=Palette.DARK;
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
        for(int i=0;i<a.length;i+=2)circle(a[i],a[i+1],1,colors.line,0);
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
                 !level&&i==0?colors.accent:major?colors.fg:colors.tick,major?2:1);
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
                    circle(left+i*pitch,y+j*pitch,.405*pitch,colors.fg,0);
            }
            left+=6*pitch;
        }
        // An eight-dot superscript, independent of the centred numeral grid.
        for(int i=0;i<360;i+=45)
            circle(left+pitch*(.25+.92*COS[i]),y+pitch*(.55+.92*SIN[i]),pitch*.275,colors.accent,0);
    }
    String decimal(double a){
        long tenths=round(abs(a)*10);
        return (tenths/10)+"."+(tenths%10);
    }
    String signed(double a){return (a<=-.05?"-":"+")+decimal(a)+"°";}
    // Return the exact integer used for the digits, or -1 without a live bearing.
    int draw(boolean level,double heading,double x,double y,String status,boolean relative,double slope){
        double cx=190,cy=328;
        boolean live=status==null;
        int h=Angles.bearing(heading);
        String value=!live?"---":level?decimal(slope):READOUT[h];
        digits(value,cx,26,value.length()>4?8:10);
        if(live)text(level?(slope<=.5?"LEVEL":"TILT"):Angles.direction(h),cx,119,20,colors.fg);
        // At a displayed cardinal bearing, align the needle, ring and index exactly.
        if(level||!live)heading=0;
        else if(h%90==0)heading=h;
        double sh=sin(toRadians(heading)),ch=cos(toRadians(heading));
        circle(cx,cy,156,colors.line,1);
        circle(cx,cy,127,colors.line,1);
        scaleMarks(level,heading);
        // Diagonal labels fall halfway between two evenly spaced ticks.
        if(!level&&live)for(int i=0;i<360;i+=45){
            double u=SIN[i]*ch-COS[i]*sh,v=-(COS[i]*ch+SIN[i]*sh);
                text(Angles.direction(i),cx+108*u,cy+108*v,i%90==0?19:12,i==0?colors.accent:i%90==0?colors.fg:colors.muted);
        }
        grid(level);
        if(level){
            for(int r:RINGS)circle(cx,cy,r,colors.line,1);
            line(cx-126,cy,cx+126,cy,colors.line,1);
            line(cx,cy-126,cx,cy+126,colors.line,1);
            circle(cx,cy,24,colors.fg,1.5);
            if(live){
                double k=min(12,102/max(.01,hypot(x,y)));
                double bx=cx+x*k,by=cy-y*k;
                circle(bx,by,18,colors.accent,0);
                circle(bx,by,4,colors.bg,0);
            }
        }else{
            line(cx,cy-163,cx,cy-144,colors.accent,4);
            circle(cx,cy,84,colors.line,1);
            if(live){
                needle(cx,cy,-heading,colors.accent);
                needle(cx,cy,180-heading,colors.fg);
                circle(cx,cy,10,colors.bg,0);
                circle(cx,cy,4,colors.fg,0);
            }
        }
        if(level&&live){
            text("X "+signed(x),105,523,16,colors.fg);
            text("Y "+signed(y),275,523,16,colors.fg);
        }
        if(!live)text(status,cx,119,13,colors.accent);
        return !level&&live?h:-1;
    }
}
