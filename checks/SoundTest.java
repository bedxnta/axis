package dev.bedanta.axis;
class SoundTest {
    public static void main(String[] args){
        Detents d=new Detents();
        for(int dir:new int[]{1,-1}){
            d.reset();
            int[] counts=new int[4];
            for(int i=0;i<=3600;i++){
                counts[d.sample(Angles.wrap(dir*i*.1),1000+i*5)]++;
            }
            assert counts[1]==48 && counts[2]==20 && counts[3]==4;
            for(int i=1;i<=3000;i++)assert d.sample(Angles.wrap(Math.sin(i)*.8),20000+i*10)==0;
        }
        d.reset();assert d.sample(358,1000)==0;
        assert d.sample(359,1010)==0;
        System.out.println("Both directions: 48 light, 20 accented and 4 cardinal events per full turn. No stationary chatter.");
    }
}
