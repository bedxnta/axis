package dev.bedanta.axis;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.SoundPool;
import android.os.SystemClock;
import android.util.Log;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashSet;

final class Effects {
    private static final AudioAttributes OUTPUT=new AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
    private final SoundPool pool=new SoundPool.Builder().setMaxStreams(16)
        .setAudioAttributes(OUTPUT).build();
    private final HashSet<Integer> loaded=new HashSet<>();
    final int north,other;
    private final short[] accent,regular;
    private CompassOutput output;
    private volatile boolean unavailable;

    Effects(Context context){
        pool.setOnLoadCompleteListener((p,id,status)->{if(status==0)loaded.add(id);});
        north=load(context,"direction_north.ogg");
        other=load(context,"direction_other.ogg");
        accent=pcm(context,"direction_north.pcm");
        regular=pcm(context,"direction_other.pcm");
        unavailable=accent==null || regular==null;
    }
    private int load(Context context,String name){
        try(AssetFileDescriptor file=context.getAssets().openFd(name)){
            return pool.load(file,1);
        }catch(IOException ex){
            Log.e("Axis","Cannot load "+name,ex);return 0;
        }
    }
    private static short[] pcm(Context context,String name){
        try(DataInputStream in=new DataInputStream(context.getAssets().open(name))){
            int size=in.available();
            if(size<=0||size>TickMixer.RATE*4||size%4!=0)throw new IOException("Invalid PCM length");
            byte[] data=new byte[size];
            in.readFully(data);
            short[] samples=new short[size/2];
            ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(samples);
            return samples;
        }catch(IOException ex){
            Log.w("Axis","Using SoundPool for "+name,ex);return null;
        }
    }
    // Called only for live compass movement with sound enabled. A still phone
    // releases the stream. No audio session is kept alive in the background.
    void prepareCompass(){
        if(unavailable)return;
        if(output==null||output.closed){
            output=new CompassOutput();
            output.start();
        }
        output.activeUntil=SystemClock.elapsedRealtime()+4000;
    }
    void compass(boolean cardinal,float gain){
        float volume=gain;
        CompassOutput out=output;
        if(out!=null && out.ready && !out.closed){
            out.mixer.add(cardinal?accent:regular,volume);
        }else{
            // While the stream starts, or on devices without a compatible
            // output, use the original recordings through the preview pool.
            play(cardinal?north:other,volume,1);
        }
    }
    void stopCompass(){
        if(output!=null){output.closed=true;output=null;}
    }
    boolean play(int id,float volume,float speed){
        return loaded.contains(id)&&pool.play(id,volume,volume,id==north?2:1,0,speed)!=0;
    }
    void pause(){stopCompass();pool.autoPause();}
    void release(){stopCompass();pool.release();}

    /** Keep the route open between slow ticks. All blocking work runs here. */
    private final class CompassOutput extends Thread {
        final TickMixer mixer=new TickMixer(Math.max(accent.length,regular.length));
        volatile boolean closed,ready;
        volatile long activeUntil=SystemClock.elapsedRealtime()+4000;
        CompassOutput(){super("Axis compass audio");}
        @Override public void run(){
            AudioTrack track=null;
            try{
                if(closed)return;
                android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
                int rate=TickMixer.RATE,channels=AudioFormat.CHANNEL_OUT_STEREO;
                int format=AudioFormat.ENCODING_PCM_16BIT;
                int min=AudioTrack.getMinBufferSize(rate,channels,format);
                if(min<=0)throw new IllegalStateException("PCM output unavailable");
                track=new AudioTrack.Builder().setAudioAttributes(OUTPUT)
                    .setAudioFormat(new AudioFormat.Builder().setSampleRate(rate)
                        .setEncoding(format).setChannelMask(channels).build())
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                    .setBufferSizeInBytes(Math.max(min,4*rate/100)).build();
                if(track.getState()!=AudioTrack.STATE_INITIALIZED)throw new IllegalStateException("Audio init failed");
                short[] block=new short[480]; // 5 ms, stereo
                track.play();
                ready=true;
                while(!closed && SystemClock.elapsedRealtime()<activeUntil){
                    mixer.read(block);
                    for(int off=0;off<block.length && !closed;){
                        int written=track.write(block,off,block.length-off,AudioTrack.WRITE_BLOCKING);
                        if(written<=0)throw new IllegalStateException("Audio write failed: "+written);
                        off+=written;
                    }
                }
            }catch(RuntimeException ex){
                unavailable=true;
                Log.w("Axis","Switching compass to SoundPool",ex);
            }finally{
                closed=true;
                ready=false;
                if(track!=null)track.release();
            }
        }
    }
}
