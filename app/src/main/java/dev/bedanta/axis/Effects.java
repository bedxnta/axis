package dev.bedanta.axis;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.SoundPool;
import java.io.IOException;
import java.util.HashSet;

final class Effects {
    private final SoundPool pool=new SoundPool.Builder().setMaxStreams(2)
        .setAudioAttributes(new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
    private final HashSet<Integer> loaded=new HashSet<>();
    final int north,other;
    Effects(Context context){
        pool.setOnLoadCompleteListener((p,id,status)->{if(status==0)loaded.add(id);});
        north=load(context,"direction_north");other=load(context,"direction_other");
    }
    private int load(Context context,String name){
        try(AssetFileDescriptor file=context.getAssets().openFd(name+".ogg")){
            return pool.load(file,1);
        }catch(IOException ex){
            android.util.Log.e("Axis","Cannot load "+name,ex);return 0;
        }
    }
    boolean play(int id,float volume,float speed){
        return loaded.contains(id)&&pool.play(id,volume,volume,id==other?1:2,0,speed)!=0;
    }
    void pause(){pool.autoPause();}
    void release(){pool.release();}
}
