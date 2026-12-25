package dev.bedanta.axis;

/** One responsive circular filter, with a quiet region only at rest. */
final class Heading {
    private long last;
    private double mean,display;
    private boolean moving;
    void reset(){last=0;moving=false;}
    static float gain(long elapsed,boolean first,double tau){
        return first?1f:(float)(1-Math.exp(-Math.max(0,elapsed)*1e-9/tau));
    }
    double update(double value,long now){
        if(last==0 || now-last>500_000_000L){
            mean=display=Angles.wrap(value);
            moving=false;
        }else if(now>last){
            double error=Angles.delta(value,mean);
            double tau=moving||Math.abs(error)>1.25?.014:.048;
            mean=Angles.wrap(mean+error*gain(now-last,false,tau));
            double gap=Angles.delta(mean,display);
            if(Math.abs(gap)>.85)moving=true;
            if(moving){
                display=mean;
                if(Math.abs(gap)<.045)moving=false;
            }
        }
        last=Math.max(now,last);
        return display;
    }
}