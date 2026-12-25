package dev.bedanta.axis;

class CardinalTest {
    public static void main(String[] args){
        int samples=0;
        for(int target=0;target<360;target+=90)for(int direction:new int[]{-1,1}){
            Cues cues=new Cues();
            int hits=0;
            for(int i=-1000;i<=1000;i++){
                double a=Angles.wrap(target+direction*i/100.0);
                int signal=cues.compass(a,20000+i*10);
                int shown=Angles.bearing(a);
                if(signal==Cues.ALIGN){
                    assert shown==target;
                    hits++;
                }
                if(Math.abs(Angles.delta(shown,target))==1)assert signal==Cues.NONE;
                samples++;
            }
            assert hits==1;
            cues.reset();
            assert cues.compass(Angles.wrap(target-10*direction),1000)==Cues.NONE;
            assert cues.compass(Angles.wrap(target-direction),1400)==Cues.NONE;
            assert cues.compass(Angles.wrap(target+direction),1600)==Cues.NONE;
            assert cues.compass(target,1900)==Cues.ALIGN;
            assert cues.compass(target+direction,2200)==Cues.NONE;
            assert cues.compass(target,2500)==Cues.NONE;
            cues.reset();
            assert cues.compass(Angles.wrap(target+direction),2800)==Cues.NONE;
            assert cues.compass(target,3200)==Cues.ALIGN;
        }
        System.out.println(samples+" samples passed, including skipped bearings, adjacent readings and repeat suppression.");
    }
}
