package dev.bedanta.axis;

class Angles {
    static double wrap(double a){return (a%360+360)%360;}
    static double delta(double a,double b){return wrap(a-b+180)-180;}
    static double tilt(double x,double y,double z){
        return Math.toDegrees(Math.atan2(x,Math.hypot(y,z)));
    }
    static double slope(double x,double y,double refX,double refY){
        double a=Math.sin(Math.toRadians(x)), b=Math.sin(Math.toRadians(y));
        double c=Math.sin(Math.toRadians(refX)), d=Math.sin(Math.toRadians(refY));
        double dot=a*c+b*d+Math.sqrt(Math.max(0,1-a*a-b*b)*Math.max(0,1-c*c-d*d));
        return Math.toDegrees(Math.acos(Math.min(1,Math.max(-1,dot))));
    }
    static int bearing(double d){return (int)Math.round(wrap(d))%360;}
    static final String[] LABELS={"N","NE","E","SE","S","SW","W","NW"};
    static String direction(double d){
        return LABELS[(int)(wrap(d+22.5)/45)%8];
    }
}

