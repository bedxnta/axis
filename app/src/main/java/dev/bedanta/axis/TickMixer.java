package dev.bedanta.axis;

/** Mix stereo PCM from displayed bearings into the next audio block.
 * Mixing lets the short click overlap a cardinal tail without cutting either off.
 */
final class TickMixer {
    static final int RATE=48000;
    private final int[] ring;
    private int cursor,spacing;
    TickMixer(int longest){
        ring=new int[longest+RATE/5];  // headroom for several changes in one audio block
    }
    synchronized void add(short[] clip,float volume){
        int index=(cursor+spacing)%ring.length;
        for(short sample:clip){
            ring[index]+=Math.round(sample*volume);
            if(++index==ring.length)index=0;
        }
        // Separate transients if two frames arrive in the same audio buffer.
        spacing=Math.min(spacing+288,RATE/5);
    }
    synchronized void read(short[] block){
        for(int i=0;i<block.length;i++){
            int value=ring[cursor];
            block[i]=(short)Math.max(Short.MIN_VALUE,Math.min(Short.MAX_VALUE,value));
            ring[cursor]=0;
            if(++cursor==ring.length)cursor=0;
        }
        spacing=Math.max(0,spacing-block.length);
    }
}
