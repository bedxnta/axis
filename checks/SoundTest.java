package dev.bedanta.axis;

import java.nio.*;
import java.nio.file.*;

class SoundTest {
    static short[] read(String name)throws Exception{
        byte[] data=Files.readAllBytes(Paths.get("app/src/main/assets/direction_"+name+".pcm"));
        short[] pcm=new short[data.length/2];
        ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(pcm);
        return pcm;
    }
    static void check(short[] regular,short[] cardinal,int hz){
        TickMixer mixer=new TickMixer(Math.max(regular.length,cardinal.length));
        int samples=TickMixer.RATE*2;
        int[] expected=new int[samples*4];
        short[] block=new short[480];
        Cues c=new Cues();
        c.compass(252);
        int emitted=0;
        for(int start=0;start<expected.length;start+=block.length){
            if(start<3*samples && start*hz>=emitted*samples){
                int shown=(253+emitted)%360;
                int event=c.compass(shown);
                assert event!=Cues.NONE;
                short[] clip=event==Cues.ALIGN?cardinal:regular;
                float gain=.65f;
                mixer.add(clip,gain);
                for(int i=0;i<clip.length;i++)expected[start+i]+=Math.round(clip[i]*gain);
                emitted++;
            }
            mixer.read(block);
            for(int i=0;i<block.length;i++)assert block[i]==expected[start+i];
        }
        assert emitted==3*hz;
    }
    public static void main(String[] args)throws Exception{
        short[] tick=read("other"),accent=read("north");
        assert tick.length>0 && accent.length>tick.length;
        for(int hz:new int[]{1,2,10,30,60,90,120,144,200})check(tick,accent,hz);
        TickMixer mixer=new TickMixer(accent.length);
        short[] result=new short[480];
        mixer.add(tick,1f);mixer.add(tick,1f);mixer.read(result);
        int peak=0,second=0;
        for(int i=0;i<192;i++){
            peak=Math.max(peak,Math.abs(result[i]));
            second=Math.max(second,Math.abs(result[288+i]));
        }
        assert peak>1000 && second>1000;
        System.out.println("PCM output matched both recordings at 1-200 updates/s, including overlapping ticks");
    }
}
