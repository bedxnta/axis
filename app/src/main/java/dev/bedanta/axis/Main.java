package dev.bedanta.axis;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.hardware.*;
import android.view.*;
import android.widget.*;
import static dev.bedanta.axis.Face.*;

public class Main extends Activity implements SensorEventListener {
    SensorManager manager;
    Sensor gravity, magnetic, rotation;
    final float[] g=new float[3],m=new float[3],matrix=new float[9];
    boolean level,held,relative,gotG,gotM;
    double x,y,zeroX,zeroY,heading;
    String status="WAITING FOR SENSOR";
    Button hold,zero,compass,leveller;
    TextView title;
    View dial;
    int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
    LinearLayout row(LinearLayout root,int height){
        LinearLayout r=new LinearLayout(this);
        r.setGravity(Gravity.CENTER);
        root.addView(r,-1,dp(height));
        return r;
    }
    Typeface ntype;
    final Heading filter=new Heading();
    View thumb;
    boolean sounds,haptics,foreground;
    float gain;
    HelpSheet sheet;
    Palette colors;
    String appearance;
    LinearLayout root;
    FrameLayout nav;
    ImageButton info,gear;
    final Instrument instrument=new Instrument();
    final java.util.Set<String> expanded=new java.util.HashSet<>();
    Palette resolveColors(){
        int mode=getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return Palette.resolve(appearance,mode==android.content.res.Configuration.UI_MODE_NIGHT_YES);
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration config){
        super.onConfigurationChanged(config);
        if(colors!=resolveColors())applyColors();
    }
    void bars(Window window){
        boolean light=colors==Palette.LIGHT;
        View decor=window.getDecorView();
        int flags=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility((decor.getSystemUiVisibility()&~flags)|(light?flags:0));
        window.setNavigationBarColor(colors.bg);
        window.setStatusBarColor(colors.bg);
        if(Build.VERSION.SDK_INT>=29){
            decor.setForceDarkAllowed(false);
            window.setNavigationBarContrastEnforced(false);
        }
    }
    void applyColors(){
        colors=resolveColors();
        instrument.colors=colors;
        root.setBackgroundColor(colors.bg);
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(colors.bg));
        bars(getWindow());
        title.setTextColor(colors.fg);
        styleHeaderIcon(info,"Help");
        styleHeaderIcon(gear,"Settings");
        nav.setBackground(pill(colors.rail,36));
        thumb.setBackground(pill(colors.fg,32));
        refresh();
        if(sheet!=null)populate(sheet);
    }
    void appearancePicker(LinearLayout box){
        note(box,"Appearance",17,colors.fg,14);
        LinearLayout options=row(box,62);
        for(String choice:new String[]{"System","Light","Dark","AMOLED"}){
            boolean selected=choice.equals(appearance);
            Button option=button(options,choice,()->{
                if(choice.equals(appearance))return;
                appearance=choice;
                getPreferences(0).edit().putString("appearance",choice).apply();
                applyColors();
            });
            ((LinearLayout.LayoutParams)option.getLayoutParams()).setMargins(dp(2),0,dp(2),0);
            option.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
            style(option,choice,selected?colors.fg:colors.control,selected?colors.bg:colors.fg,false);
            option.setSelected(selected);
            if(choice.equals("System"))option.setContentDescription("Follow system theme");
        }
    }
    GradientDrawable pill(int bg,int radius){
        GradientDrawable d=new GradientDrawable();
        d.setColor(bg);d.setCornerRadius(dp(radius));return d;
    }
    Effects fx;
    final Cues cues=new Cues();
    void feedback(View v,boolean hit){
        if(haptics)v.performHapticFeedback(hit?HapticFeedbackConstants.VIRTUAL_KEY:HapticFeedbackConstants.CLOCK_TICK);
        if(sounds&&(v==hold||v==zero))fx.play(fx.other,gain*.4f,1);
    }
    void cue(int event){
        if(event==Cues.NONE)return;
        if(event==Cues.ALIGN)feedback(dial,true);
        if(sounds){
            if(level)fx.play(fx.north,gain,1);
            else fx.compass(event==Cues.ALIGN,gain);
        }
    }
    void testSound(){
        if(!sounds){Toast.makeText(this,"Turn on Sound to preview",Toast.LENGTH_SHORT).show();return;}
        if(getSystemService(android.media.AudioManager.class).getStreamVolume(android.media.AudioManager.STREAM_MUSIC)==0){
            Toast.makeText(this,"Raise media volume to hear Axis",Toast.LENGTH_SHORT).show();return;
        }
        if(!fx.play(fx.other,gain,1)){
            Toast.makeText(this,"Sound unavailable. Try again.",Toast.LENGTH_SHORT).show();return;
        }
        HelpSheet source=sheet;
        dial.postDelayed(()->{if(foreground&&source!=null&&sheet==source&&sounds)fx.play(fx.north,gain,1);},320);
    }
    ImageButton headerIcon(LinearLayout top,String name,int margin,Runnable action){
        ImageButton icon=new ImageButton(this);
        icon.setContentDescription(name);
        icon.setTooltipText(name);
        icon.setSoundEffectsEnabled(false);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        icon.setPadding(dp(12),dp(12),dp(12),dp(12));
        icon.setOnClickListener(v->{feedback(v,false);action.run();});
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(dp(48),dp(48));
        params.setMarginStart(dp(margin));
        top.addView(icon,params);
        return icon;
    }
    void styleHeaderIcon(ImageButton icon,String name){
        icon.setImageDrawable(new Symbol(name,colors.fg,dp(24)));
        icon.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x427f7f7f),pill(colors.control,32),pill(colors.fg,32)));
    }
    Button button(LinearLayout row,String name,Runnable action){
        Button b=new Button(this);
        b.setText(name);b.setAllCaps(false);b.setTextSize(16);b.setLetterSpacing(0);
        b.setMinWidth(0);b.setMinimumWidth(0);b.setSingleLine();
        b.setGravity(Gravity.CENTER);
        b.setIncludeFontPadding(false);
        b.setHorizontallyScrolling(false);
        b.setAutoSizeTextTypeUniformWithConfiguration(12,16,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        b.setPadding(0,0,0,0);b.setStateListAnimator(null);b.setSoundEffectsEnabled(false);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(50),1);
        p.setMargins(dp(4),0,dp(4),0);row.addView(b,p);
        b.setOnClickListener(v->{
            if(!name.equals("Preview sound"))feedback(v,false);
            if(v!=compass&&v!=leveller)v.animate().scaleX(.94f).scaleY(.94f).setDuration(65).withEndAction(()->
                v.animate().scaleX(1).scaleY(1).setDuration(150).start()).start();
            action.run();
        });
        return b;
    }
    void style(Button b,String label,int bg,int fg,boolean icon){
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x427f7f7f),pill(bg,32),pill(colors.fg,32)));
        b.setTextColor(fg);
        b.setContentDescription(label);
        if(icon){
            android.text.SpannableString text=new android.text.SpannableString("\uFFFC"+label);
            text.setSpan(new InlineSymbol(label,fg,dp(19),dp(8)),0,1,
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            b.setText(text);
        }else b.setText(label);
    }
    void refresh(){
        info.setContentDescription(SheetContent.helpFor(level).title);
        title.setText(level?"Leveller":"Compass");
        style(compass,"Compass",0,level?colors.muted:colors.bg,true);
        style(leveller,"Leveller",0,level?colors.bg:colors.muted,true);
        compass.setSelected(!level);leveller.setSelected(level);
        style(hold,held?"Resume":"Hold",held?colors.accent:colors.control,held?0xffffffff:colors.fg,true);
        zero.setVisibility(level?View.VISIBLE:View.GONE);
        style(zero,relative?"Reset":"Set zero",colors.control,relative?colors.accent:colors.fg,true);
        availability();
        dial.invalidate();
    }
    void availability(){
        hold.setEnabled(status==null);hold.setAlpha(hold.isEnabled()?1:.4f);
        zero.setEnabled(status==null||relative);zero.setAlpha(zero.isEnabled()?1:.4f);
    }
    void mode(boolean next){
        if(next==level)return;
        level=next;
        thumb.animate().translationX(level?thumb.getWidth():0).setDuration(160)
             .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator()).start();
        listen();
        for(Button tab:new Button[]{compass,leveller}){
            tab.animate().alpha(.45f).setDuration(80).withEndAction(()->
                tab.animate().alpha(1).setDuration(130).start()).start();
        }
        for(View v:new View[]{title,dial}){
            v.animate().cancel();v.setTranslationX(dp(level?24:-24));v.setAlpha(.2f);
            v.animate().translationX(0).alpha(1).setDuration(160)
                .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        }
    }
    void note(LinearLayout box,String label,int size,int ink,int space){
        TextView t=new TextView(this);t.setText(label);t.setTextSize(size);t.setTextColor(ink);
        t.setPadding(0,dp(space),0,0);t.setLineSpacing(dp(2),1);
        if(size>20)t.setTypeface(ntype);
        box.addView(t,-1,-2);
    }
    LinearLayout group(LinearLayout parent){
        LinearLayout list=new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16),dp(4),dp(16),dp(4));
        list.setBackground(pill(colors.card,22));
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
        params.topMargin=dp(12);parent.addView(list,params);return list;
    }
    void divider(LinearLayout list){
        View line=new View(this);line.setBackgroundColor(colors.line);list.addView(line,-1,1);
    }
    void tip(LinearLayout list,String heading,String body){
        LinearLayout header=row(list,50);
        header.setSoundEffectsEnabled(false);header.setBackground(pill(0x00000000,10));
        TextView name=new TextView(this);name.setText(heading);name.setTextSize(16);name.setTextColor(colors.fg);
        header.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        TextView mark=new TextView(this);mark.setTypeface(Typeface.MONOSPACE);
        mark.setTextSize(20);mark.setTextColor(colors.accent);mark.setGravity(Gravity.CENTER);
        header.addView(mark,dp(28),-1);
        TextView detail=new TextView(this);detail.setText(body);detail.setTextSize(14);
        detail.setTextColor(colors.body);detail.setLineSpacing(dp(3),1);
        detail.setPadding(0,0,0,dp(14));list.addView(detail,-1,-2);
        Runnable sync=()->{
            boolean expanded=detail.getVisibility()==View.VISIBLE;
            mark.setText(expanded?"−":"+");
            header.setContentDescription(heading+(expanded?", expanded":", collapsed"));
        };
        detail.setVisibility(this.expanded.contains(heading)?View.VISIBLE:View.GONE);sync.run();
        header.setOnClickListener(v->{
            detail.setVisibility(detail.getVisibility()==View.GONE?View.VISIBLE:View.GONE);
            if(detail.getVisibility()==View.VISIBLE)expanded.add(heading);else expanded.remove(heading);
            sync.run();
        });
    }
    Switch setting(LinearLayout box,String key,boolean initial){
        Switch sw=new Switch(this);sw.setText(key.equals("Sound")?"Sound effects":"Haptic feedback");sw.setTextSize(16);sw.setTextColor(colors.fg);
        sw.setChecked(initial);sw.setSoundEffectsEnabled(false);sw.setHapticFeedbackEnabled(false);
        sw.setTrackTintList(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{colors.accent,colors.line}));
        sw.setThumbTintList(android.content.res.ColorStateList.valueOf(0xffffffff));
        if(key.equals("Haptics"))sw.setOnCheckedChangeListener((v,on)->{
            haptics=on;getPreferences(0).edit().putBoolean(key,on).apply();
            if(on)dial.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        });
        box.addView(sw,-1,dp(50));return sw;
    }
    private String versionLabel(){
        try{
            return "Axis v"+getPackageManager().getPackageInfo(getPackageName(),0).versionName;
        }catch(android.content.pm.PackageManager.NameNotFoundException ignored){
            return "Axis";
        }
    }
    private void footer(LinearLayout box){
        LinearLayout strip=row(box,48);
        TextView version=new TextView(this);
        version.setText(versionLabel());version.setTextSize(13);version.setTextColor(colors.muted);
        version.setTypeface(Typeface.MONOSPACE);
        strip.addView(version,-2,-2);
        TextView dot=new TextView(this);dot.setText("  ·  ");dot.setTextColor(colors.muted);
        dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        strip.addView(dot,-2,-2);
        TextView donate=new TextView(this);
        donate.setText("Donate");donate.setTextColor(colors.muted);donate.setTextSize(14);
        donate.setGravity(Gravity.CENTER);donate.setMinWidth(dp(54));
        donate.setPaintFlags(donate.getPaintFlags()|Paint.UNDERLINE_TEXT_FLAG);
        donate.setContentDescription("Donate on bedanta.space, opens browser");
        donate.setSoundEffectsEnabled(false);
        donate.setOnClickListener(v->{
            android.net.Uri url=android.net.Uri.parse("https://bedanta.space/#donate");
            try{
                startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,url));
            }catch(android.content.ActivityNotFoundException ex){
                Toast.makeText(this,"Open bedanta.space/#donate in a browser",Toast.LENGTH_LONG).show();
            }
        });
        strip.addView(donate,-2,-1);
    }
    void openSheet(SheetContent content){
        if(sheet!=null)return;
        HelpSheet d=new HelpSheet(this,content);
        sheet=d;
        expanded.clear();
        if(content.tips.length>0)expanded.add(content.tips[0].title);
        populate(d);
        d.setOnDismissListener(v->{
            sheet=null;cues.reset();
            if(foreground&&!held)listen();
        });
        Window w=d.getWindow();w.setGravity(Gravity.BOTTOM);
        w.setDimAmount(.68f);w.setWindowAnimations(android.R.style.Animation_InputMethod);
        w.setLayout(-1,-2);
        d.setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
        d.show();stopSensors();updateRate();
    }
    void populate(HelpSheet d){
        ScrollView scroll=d.scroll;
        int position=scroll.getScrollY();
        scroll.removeAllViews();
        bars(d.getWindow());
        d.background(pill(colors.sheet,28));
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24),0,dp(24),dp(20));scroll.addView(box);
        note(box,d.content.title,26,colors.fg,0);
        if(d.content==SheetContent.SETTINGS){
            note(box,"Applies to Compass and Leveller",14,colors.muted,4);
            sharedSettings(box);
        }else{
            LinearLayout guide=group(box);
            for(int i=0;i<d.content.tips.length;i++){
                if(i>0)divider(guide);
                SheetContent.Tip item=d.content.tips[i];
                tip(guide,item.title,item.text);
            }
        }
        Button done=button(row(box,64),"Done",d::dismiss);
        style(done,"Done",colors.fg,colors.bg,false);
        if(d.content==SheetContent.SETTINGS)footer(box);
        if(position>0)scroll.post(()->scroll.scrollTo(0,position));
    }
    private void sharedSettings(LinearLayout box){
        appearancePicker(box);
        note(box,"Feedback",19,colors.fg,18);
        LinearLayout settings=group(box);
        setting(settings,"Haptics",haptics);divider(settings);
        Switch soundSwitch=setting(settings,"Sound",sounds);
        LinearLayout audio=new LinearLayout(this);audio.setOrientation(LinearLayout.VERTICAL);
        settings.addView(audio,-1,-2);divider(audio);
        audio.setVisibility(sounds?View.VISIBLE:View.GONE);
        soundSwitch.setOnCheckedChangeListener((v,on)->{
            sounds=on;getPreferences(0).edit().putBoolean("Sound",on).apply();
            audio.setVisibility(on?View.VISIBLE:View.GONE);
            if(on)testSound();
        });
        LinearLayout controls=row(audio,54);
        TextView label=new TextView(this);
        label.setTextColor(colors.muted);label.setTextSize(14);
        label.setText("Sound volume  "+Math.round(gain*100)+"%");
        controls.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        Button test=button(controls,"Preview sound",this::testSound);
        test.setLayoutParams(new LinearLayout.LayoutParams(dp(94),dp(44)));
        style(test,"Preview",colors.control,colors.fg,false);
        test.setContentDescription("Preview sound");
        SeekBar volume=new SeekBar(this);volume.setMin(1);volume.setMax(100);
        volume.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(colors.line));
        volume.setProgress(Math.round(gain*100));volume.setProgressTintList(android.content.res.ColorStateList.valueOf(colors.accent));
        volume.setThumbTintList(android.content.res.ColorStateList.valueOf(colors.fg));
        volume.setContentDescription("Sound volume");
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar bar,int value,boolean user){
                gain=value/100f;label.setText("Sound volume  "+value+"%");
            }
            public void onStartTrackingTouch(SeekBar bar){}
            public void onStopTrackingTouch(SeekBar bar){
                getPreferences(0).edit().putInt("volume",bar.getProgress()).apply();
                if(sounds)testSound();
            }
        });
        audio.addView(volume,-1,dp(48));
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        appearance=getPreferences(0).getString("appearance","System");
        colors=resolveColors();
        fx=new Effects(this);
        setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
        ntype=Typeface.createFromAsset(getAssets(),"ntype82.otf");
        haptics=getPreferences(0).getBoolean("Haptics",true);
        gain=getPreferences(0).getInt("volume",65)/100f;
        sounds=getPreferences(0).getBoolean("Sound",true);
        manager=getSystemService(SensorManager.class);
        gravity=manager.getDefaultSensor(Sensor.TYPE_GRAVITY);
        if(gravity==null)gravity=manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        rotation=manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        magnetic=manager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(colors.bg);
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(dp(16)+i.getSystemWindowInsetLeft(),dp(6)+i.getSystemWindowInsetTop(),
                dp(16)+i.getSystemWindowInsetRight(),dp(14)+i.getSystemWindowInsetBottom());return i;
        });
        LinearLayout top=row(root,64);
        title=new TextView(this);
        title.setTypeface(ntype);title.setTextSize(32);title.setTextColor(colors.fg);title.setPadding(dp(7),0,0,0);
        top.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        title.setSingleLine();
        title.setAutoSizeTextTypeUniformWithConfiguration(18,32,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        info=headerIcon(top,"Help",0,()->openSheet(SheetContent.helpFor(level)));
        gear=headerIcon(top,"Settings",8,()->openSheet(SheetContent.SETTINGS));
        dial=new View(this){
            protected void onDraw(Canvas c){
                float scale=Math.min(getWidth()/380f,getHeight()/(level?550f:510f));
                c.translate((getWidth()-380*scale)/2,(getHeight()-(level?550:510)*scale)/2);
                c.scale(scale,scale);instrument.c=c;
                double slope=level&&status==null?Angles.slope(x,y,zeroX,zeroY):0;
                int shown=instrument.draw(level,heading,x-zeroX,y-zeroY,status,relative,slope);
                instrument.c=null;
                if(shown>=0 && !held && foreground && sheet==null)
                    cue(cues.compass(shown));
            }
        };
        root.addView(dial,new LinearLayout.LayoutParams(-1,0,1));
        dial.setOnTouchListener(new View.OnTouchListener(){
            float sx,sy;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getX();sy=e.getY();}
                if(e.getActionMasked()==MotionEvent.ACTION_UP){
                    float dx=e.getX()-sx;
                    if(Math.abs(dx)>dp(50)&&Math.abs(dx)>1.5*Math.abs(e.getY()-sy)&&level!=(dx<0)){
                        feedback(v,false);mode(dx<0);
                    }
                }
                return true;
            }
        });
        LinearLayout actions=row(root,80);
        hold=button(actions,"Hold",()->{
            if(held)listen();else if(status==null){held=true;stopSensors();refresh();}
        });
        zero=button(actions,"Set zero",()->{
            if(relative){zeroX=zeroY=0;relative=false;}
            else if(status==null){zeroX=x;zeroY=y;relative=true;}
            cues.reset();refresh();
        });
        // With zero gone, the first weighted button fills the whole row.
        ((LinearLayout.LayoutParams)hold.getLayoutParams()).setMargins(0,0,0,0);
        ((LinearLayout.LayoutParams)zero.getLayoutParams()).setMargins(dp(8),0,0,0);
        nav=new FrameLayout(this){
            protected void onMeasure(int widthSpec,int heightSpec){
                int half=(MeasureSpec.getSize(widthSpec)-getPaddingLeft()-getPaddingRight())/2;
                if(thumb.getLayoutParams().width!=half){
                    thumb.getLayoutParams().width=half;
                    thumb.setTranslationX(level?half:0);
                }
                super.onMeasure(widthSpec,heightSpec);
            }
        };nav.setBackground(pill(colors.rail,36));
        nav.setPadding(dp(5),dp(5),dp(5),dp(5));root.addView(nav,-1,dp(62));
        thumb=new View(this);thumb.setBackground(pill(colors.fg,32));nav.addView(thumb,0,-1);
        LinearLayout modes=new LinearLayout(this);modes.setGravity(Gravity.CENTER);
        nav.addView(modes,-1,-1);
        compass=button(modes,"Compass",()->mode(false));
        leveller=button(modes,"Leveller",()->mode(true));
        setContentView(root);applyColors();
    }
    protected void onDestroy(){if(sheet!=null)sheet.dismiss();fx.release();super.onDestroy();}
    float peak;
    Display screen(){return getWindowManager().getDefaultDisplay();}
    void preferPeak(Window w){
        WindowManager.LayoutParams params=w.getAttributes();
        if(params.preferredRefreshRate!=peak){
            params.preferredRefreshRate=peak;
            w.setAttributes(params);
        }
    }
    void updateRate(){
        Display display=screen();
        Display.Mode current=display.getMode();
        peak=current.getRefreshRate();
        for(Display.Mode m:display.getSupportedModes()){
            if(m.getPhysicalWidth()==current.getPhysicalWidth()&&m.getPhysicalHeight()==current.getPhysicalHeight())
                peak=Math.max(peak,m.getRefreshRate());
        }
        preferPeak(getWindow());
        if(Build.VERSION.SDK_INT>=35 && dial.getRequestedFrameRate()!=peak)dial.setRequestedFrameRate(peak);
        if(sheet!=null)preferPeak(sheet.getWindow());
    }
    final android.hardware.display.DisplayManager.DisplayListener rates=new android.hardware.display.DisplayManager.DisplayListener(){
        public void onDisplayAdded(int id){}
        public void onDisplayRemoved(int id){}
        public void onDisplayChanged(int id){if(foreground&&screen().getDisplayId()==id)updateRate();}
    };
    protected void onResume(){
        super.onResume();foreground=true;
        getSystemService(android.hardware.display.DisplayManager.class).registerDisplayListener(rates,null);
        updateRate();if(!held&&sheet==null)listen();
    }
    protected void onPause(){
        foreground=false;stopSensors();fx.pause();
        getSystemService(android.hardware.display.DisplayManager.class).unregisterDisplayListener(rates);
        super.onPause();
    }
    final float[] vector=new float[5];
    boolean fused,bad,queued;
    long sampleTime,lastGravity,lastMagnetic,lastDescription;
    // Ask for samples a little faster than the display. Android schedules the actual frames.
    boolean subscribe(Sensor sensor){
        return sensor!=null && manager.registerListener(this,sensor,5000,0);
    }
    void stopSensors(){
        manager.unregisterListener(this);
        fx.stopCompass();
        dial.removeCallbacks(frame);queued=false;
    }
    void listen(){
        stopSensors();
        held=gotG=gotM=bad=false;filter.reset();cues.reset();
        lastGravity=lastMagnetic=lastDescription=0;
        status="WAITING FOR SENSOR";
        fused=!level&&subscribe(rotation);
        if(!fused){
            if(!subscribe(gravity))status="GRAVITY UNAVAILABLE";
            else if(!level&&!subscribe(magnetic)){
                stopSensors();status="COMPASS UNAVAILABLE";
            }
        }
        refresh();
    }
    public void onAccuracyChanged(Sensor s,int accuracy){}
    public void onSensorChanged(SensorEvent e){
        if(held||!foreground||sheet!=null)return;
        if(fused){
            if(e.sensor!=rotation)return;
            System.arraycopy(e.values,0,vector,0,3);
            vector[3]=e.values.length>=4?e.values[3]:(float)Math.sqrt(Math.max(0,1-vector[0]*vector[0]-vector[1]*vector[1]-vector[2]*vector[2]));
            bad=e.accuracy==SensorManager.SENSOR_STATUS_UNRELIABLE;
        }else{
            boolean isG=e.sensor==gravity;
            if(!isG&&(level||e.sensor!=magnetic))return;
            float[] dst=isG?g:m;
            long prev=isG?lastGravity:lastMagnetic;
            float gain=Heading.gain(e.timestamp-prev,prev==0,isG&&e.sensor.getType()==Sensor.TYPE_GRAVITY?.012:.028);
            for(int i=0;i<3;i++)dst[i]+=gain*(e.values[i]-dst[i]);
            if(isG){gotG=true;lastGravity=e.timestamp;}
            else{gotM=true;lastMagnetic=e.timestamp;bad=e.accuracy==SensorManager.SENSOR_STATUS_UNRELIABLE;}
            if(!gotG||(!level&&!gotM))return;
        }
        sampleTime=e.timestamp;
        if(!queued){queued=true;dial.postOnAnimation(frame);}
    }
    final Runnable frame=this::present;
    void present(){
        queued=false;
        if(!foreground||held)return;
        String before=status;
        double prior=heading,oldX=x,oldY=y;
        status=null;
        if(fused)SensorManager.getRotationMatrixFromVector(matrix,vector);
        if(fused?matrix[8]<.10:g[2]<1)status="PLACE PHONE FACE UP";
        else if(level){
            x=Angles.tilt(g[0],g[1],g[2]);y=Angles.tilt(g[1],g[0],g[2]);
        }else if(bad||(!fused&&!SensorManager.getRotationMatrix(matrix,null,g,m)))
            status="CALIBRATE • MOVE IN A FIGURE 8";
        else heading=filter.update(Math.toDegrees(Math.atan2(matrix[1],matrix[4])),sampleTime);
        if(status!=null){filter.reset();cues.reset();fx.stopCompass();}
        boolean changed=before!=status;
        if(changed)availability();
        if(!changed && prior==heading && oldX==x && oldY==y)return;
        if(status==null){
            if(level)cue(cues.leveller(Angles.slope(x,y,zeroX,zeroY)));
            else if(sounds)fx.prepareCompass();
        }
        if(changed||sampleTime-lastDescription>150_000_000L){
            lastDescription=sampleTime;
            String description=status!=null?status:level?
                "X "+instrumentValue(x-zeroX)+" Y "+instrumentValue(y-zeroY):
                Angles.bearing(heading)+" degrees "+Angles.direction(heading);
            if(!description.equals(dial.getContentDescription()))dial.setContentDescription(description);
        }
        dial.invalidate();
    }
    double instrumentValue(double a){return Math.round(a*10)/10.;}
    static class Instrument extends Face{
        Canvas c;
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path=new Path();
        Instrument(){
            p.setTypeface(Typeface.MONOSPACE);p.setTextAlign(Paint.Align.CENTER);
            path.moveTo(0,-83);path.lineTo(-14,0);path.lineTo(14,0);path.close();
        }
        @Override void scaleMarks(boolean level,double heading){
            c.save();c.rotate((float)-heading,190,328);
            style(colors.tick,1);c.drawLines(MINOR,p);
            style(colors.fg,2);
            if(level)c.drawLines(MAJOR,p);
            else{
                c.drawLines(MAJOR,4,MAJOR.length-4,p);
                style(colors.accent,2);c.drawLines(MAJOR,0,4,p);
            }
            c.restore();
        }
        @Override void grid(boolean level){
            style(colors.line,2);p.setStrokeCap(Paint.Cap.ROUND);
            c.drawPoints(level?LEVEL_GRID:COMPASS_GRID,p);
            p.setStrokeCap(Paint.Cap.BUTT);
        }
        void style(int ink,double w){
            p.setColor(ink);p.setStrokeWidth((float)w);
            p.setStyle(w==0?Paint.Style.FILL:Paint.Style.STROKE);
        }
        void circle(double x,double y,double r,int ink,double w){
            style(ink,w);c.drawCircle((float)x,(float)y,(float)r,p);
        }
        void line(double x,double y,double X,double Y,int ink,double w){
            style(ink,w);c.drawLine((float)x,(float)y,(float)X,(float)Y,p);
        }
        void text(String s,double x,double y,double size,int ink){
            style(ink,0);p.setTextSize((float)size);
            c.drawText(s,(float)x,(float)y-(p.ascent()+p.descent())/2,p);
        }
        void needle(double x,double y,double a,int ink){
            style(ink,0);c.save();c.translate((float)x,(float)y);c.rotate((float)a);
            c.drawPath(path,p);c.restore();
        }
    }
}
