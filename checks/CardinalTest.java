package dev.bedanta.axis;

class CardinalTest {
    public static void main(String[] args){
        Cues c=new Cues();
        int changes=0;
        for(int from=0;from<360;from++)for(int to=0;to<360;to++){
            c.reset();
            assert c.compass(from)==Cues.NONE;
            int expected=from==to?Cues.NONE:to%90==0?Cues.ALIGN:Cues.OTHER;
            assert c.compass(to)==expected : from+" -> "+to;
            assert c.compass(to)==Cues.NONE;
            changes++;
        }
        c.reset();
        int[] numbers={252,252,253,253,252,253,359,0,1,0,359,0,90,180,270,271};
        int[] events ={0,0,1,0,1,1,1,2,1,2,1,2,2,2,2,1};
        for(int i=0;i<numbers.length;i++)assert c.compass(numbers[i])==events[i];
        assert c.compass(-1)==Cues.NONE;
        assert c.compass(253)==Cues.NONE;
        System.out.println(changes+" bearing pairs plus reversals, adjacent readings, wrap and restart passed");
    }
}
