package dev.bedanta.axis;

/** One responsive circular filter, with a quiet region only at rest. */
final class Heading {
    private long last,progressTime;
    private double mean,display,progress;
    private int direction;
    private boolean moving;
    private final SlowTurn slow=new SlowTurn();
    void reset(){last=0;moving=false;slow.clear();}
    static float gain(long elapsed,boolean first,double tau){
        return first?1f:(float)(1-Math.exp(-Math.max(0,elapsed)*1e-9/tau));
    }
    double update(double value,long now){
        if(last==0 || now-last>500_000_000L){
            mean=display=Angles.wrap(value);
            moving=false;
            slow.clear();
            slow.add(mean,now);
        }else if(now>last){
            double error=Angles.delta(value,mean);
            double tau=Math.abs(error)>1.25?.014:moving?.025:.048;
            mean=Angles.wrap(mean+error*gain(now-last,false,tau));
            slow.add(mean,now);
            double gap=Angles.delta(mean,display);
            if(!moving && Math.abs(gap)>.85){
                moving=true;
                direction=gap>0?1:-1;
                progress=mean;
                progressTime=now;
            }
            if(slow.speed!=0 && Math.abs(gap)<.85){
                // Follow sustained, sub-degree motion without releasing the
                // stationary lock for a single noisy reading.
                moving=false;
                display=Angles.wrap(display+gap*gain(now-last,false,.125));
            }else if(moving){
                display=mean;
                // A per-frame threshold mistook slow, continuous turns for rest,
                // especially on a 120 Hz screen. Track cumulative travel instead.
                double advance=Angles.delta(mean,progress)*direction;
                if(advance>=.12 || advance<=-.85){
                    if(advance<0)direction=-direction;
                    progress=mean;
                    progressTime=now;
                }else if(now-progressTime>=350_000_000L)moving=false;
            }
        }
        last=Math.max(now,last);
        return display;
    }

    /** Estimate a signed slope from short time averages, independent of refresh rate. */
    private static final class SlowTurn {
        private static final int N=64;
        private static final long WINDOW=100_000_000L;
        private final double[] history=new double[N];
        private int count,head,samples;
        private long start;
        private double sum,base,speed;
        void clear(){count=head=samples=0;start=0;sum=speed=0;}
        void add(double angle,long time){
            if(start==0){start=time;base=angle;}
            if(time-start>=WINDOW){
                if(samples>0)record(Angles.wrap(base+sum/samples));
                start+=WINDOW*((time-start)/WINDOW);
                base=angle;sum=0;samples=0;
            }
            sum+=Angles.delta(angle,base);
            samples++;
            // A sudden change immediately hands control to the normal fast path.
            if(speed!=0 && Math.abs(Angles.delta(angle,history[(head+N-1)%N]))>.32)speed=0;
        }
        private void record(double point){
            history[head]=point;
            head=(head+1)%N;
            if(count<N)count++;
            speed=0;
            // Extend the observation window when the rotation is close to the
            // noise floor. At 10 evaluations/s this takes no per-frame allocation.
            for(int n=16;n<=count;n*=2){
                speed=estimate(n);
                if(speed!=0)break;
            }
        }
        private double estimate(int n){
            int begin=(head+N-n)%N;
            double first=history[begin];
            double sumY=0,sumYY=0,sumXY=0;
            double recent=0;
            for(int i=0;i<n;i++){
                double y=Angles.delta(history[(begin+i)%N],first);
                sumY+=y;sumYY+=y*y;sumXY+=(i-(n-1)*.5)*y;
                if(i>=n-6)recent+=y;
                else if(i>=n-12)recent-=y;
            }
            double sumXX=n*(n*n-1)/12.0;
            double rate=sumXY/sumXX*(1e9/WINDOW);
            if(Math.abs(rate)<.012 || Math.abs(rate)>.46)return 0;
            // Reject oscillation, steps and stale movement after a stop.
            double variance=sumYY-sumY*sumY/n;
            if(sumXY*sumXY < .82*sumXX*variance)return 0;
            if(recent/(6*rate)<.14)return 0;
            return rate;
        }
    }
}
