package dev.bedanta.axis;
import com.android.layoutlib.bridge.Bridge;
import com.android.layoutlib.bridge.android.BridgeContext;
import com.android.ide.common.rendering.api.*;
import android.content.res.Configuration;
import android.util.DisplayMetrics;
import android.widget.*;
import android.graphics.*;
import android.view.*;
import java.util.*;
import java.io.*;
import org.xmlpull.v1.XmlPullParser;
/** Smoke test of Axis controls with Android Studio Layoutlib on Windows.
 * Uses Main.button and Main.style with native Android measurement and drawing.
 * Only framework scalar resources are loaded. This is not a full device theme.
 */
public class RenderCheck {
 static class Call extends LayoutlibCallback {
     public Object loadView(String s,Class[] k,Object[] o)throws Exception{return Class.forName(s).getConstructor(k).newInstance(o);}
     public ResourceReference resolveResourceId(int id){return Bridge.resolveResourceId(id);}
     public int getOrGenerateResourceId(ResourceReference r){return 0;}
     public ILayoutPullParser getParser(ResourceValue v){return null;}
     public AdapterBinding getAdapterBinding(Object v,Map<String,String> m){return null;}
     public ActionBarCallback getActionBarCallback(){return null;}
     public XmlPullParser createXmlParserForPsiFile(String s){return null;}
     public XmlPullParser createXmlParserForFile(String s){return null;}
     public XmlPullParser createXmlParser(){return new org.kxml2.io.KXmlParser();}
     public String getApplicationId(){return "dev.bedanta.axis";}
 }
 public static void main(String[] args){
   try{run(args); System.exit(0);}catch(Throwable t){t.printStackTrace();System.exit(1);}
 }
 static void run(String[] args)throws Exception{
   String lib=args[0],d=lib+"/data/";
   Map<String,String> p=new HashMap<>();
   Properties props=new Properties();try(InputStream f=new FileInputStream(lib+"/build.prop")){props.load(f);}
   for(String key:props.stringPropertyNames())p.put(key,props.getProperty(key));
   Bridge bridge=new Bridge();
   ILayoutLog log=new ILayoutLog(){
    public void error(String tag,String s,Throwable t,Object a,Object b){System.err.println(s);if(t!=null)t.printStackTrace();}
    public void error(String tag,String s,Object a,Object b){System.err.println(s);}
   };
   if(!bridge.init(p,new File(d+"fonts"),d+"win/lib64",args[3],d+"hyphen-data",
           new String[]{d+"keyboards/Generic.kcm"},new HashMap<>(),log))throw new Error("init");
   System.out.println("Bridge ready");
   Bridge.getLock().lock();
   if(android.os.Looper.myLooper()==null)android.os.Looper.prepareMainLooper();
   DisplayMetrics dm=new DisplayMetrics();dm.setToDefaults();
   dm.widthPixels=1260;dm.heightPixels=2800;dm.density=dm.scaledDensity=3f;dm.densityDpi=480;dm.xdpi=dm.ydpi=480;
   Configuration config=new Configuration();config.setToDefaults();config.setLocale(Locale.US);config.screenWidthDp=420;config.screenHeightDp=933;config.densityDpi=480;config.fontScale=1f;config.orientation=1;
   AssetRepository assets=new AssetRepository();
   Map<String,String> vals=new HashMap<>();
   var db=javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder();
   for(File file:new File(args[1]).listFiles()){
      if(!file.getName().matches("(config.*|dimens.*|bools|integers|strings|colors.*)\\.xml"))continue;
      var nodes=db.parse(file).getDocumentElement().getChildNodes();
      for(int i=0;i<nodes.getLength();i++)if(nodes.item(i) instanceof org.w3c.dom.Element e)
        vals.put(e.getTagName()+"/"+e.getAttribute("name"),e.getTextContent().trim());
   }
   vals.put("integer/config_overrideHasPermanentMenuKey","2");
   RenderResources resources=new RenderResources(){
     public ResourceValue getResolvedResource(ResourceReference ref){
        String v=vals.get(ref.getResourceType().getName()+"/"+ref.getName());
        if(v==null)return null;
        while(v.startsWith("@")&&vals.containsKey(v.substring(1)))v=vals.get(v.substring(1));
        return new ResourceValueImpl(ref,v,null);
     }
     public ResourceValue getUnresolvedResource(ResourceReference r){return getResolvedResource(r);}
     public ResourceValue resolveResValue(ResourceValue v){return v;}
   };
   BridgeContext ctx=new BridgeContext("Axis",dm,resources,assets,new Call(),config,36,false);
   java.lang.reflect.Field context=com.android.layoutlib.bridge.impl.RenderAction.class.getDeclaredField("sCurrentContext");
   context.setAccessible(true);context.set(null,ctx);
   ctx.initResources(assets);
   System.out.println("Context ready");
   Main app=new Main(){
       {attachBaseContext(ctx);}
       @Override public android.content.res.Resources.Theme getTheme(){return ctx.getTheme();}
       @Override public Object getSystemService(String s){return ctx.getSystemService(s);}
   };
   for(Face.Palette palette:Face.Palette.values()){
       app.colors=palette;
       Bitmap bmp=Bitmap.createBitmap(1260,1140,Bitmap.Config.ARGB_8888);
       Canvas canvas=new Canvas(bmp);
       canvas.drawColor(palette.bg);
       check(app,ctx,canvas,"Hold",48,25,1164,150,palette.control,palette.fg,true);
       check(app,ctx,canvas,"Compass",63,230,567,156,palette.fg,palette.bg,true);
       check(app,ctx,canvas,"Leveller",630,230,567,156,palette.rail,palette.muted,true);
       check(app,ctx,canvas,"Hold",48,444,570,150,palette.control,palette.fg,true);
       check(app,ctx,canvas,"Set zero",642,444,570,150,palette.control,palette.fg,true);
       check(app,ctx,canvas,"Resume",48,625,570,150,palette.accent,0xffffffff,true);
       check(app,ctx,canvas,"Reset",642,625,570,150,palette.control,palette.accent,true);
       int help=header(app,ctx,canvas,"Help",48);
       int gear=header(app,ctx,canvas,"Settings",1068);
       if(Math.abs(help-gear)>2)throw new AssertionError("Mismatched Help and Settings");
       check(app,ctx,canvas,"Done",213,810,570,144,palette.fg,palette.bg,false);
       check(app,ctx,canvas,"Preview",795,810,258,144,palette.control,palette.fg,false);
       int index=0;
       for(String label:new String[]{"System","Light","Dark","AMOLED"}){
           check(app,ctx,canvas,label,48+285*index++,980,250,150,palette.control,palette.fg,false);
       }
       try(FileOutputStream f=new FileOutputStream(new File(args[2],"buttons-"+palette+".png"))){bmp.compress(Bitmap.CompressFormat.PNG,100,f);}
   }
   if(failures==0)System.out.println("All button rendering checks passed");
   if(failures>0)throw new AssertionError(failures+" buttons missing or off centre");
 }
 static int failures;
 static int header(Main app,BridgeContext ctx,Canvas output,String name,int x){
   LinearLayout row=new LinearLayout(ctx);
   ImageButton button=app.headerIcon(row,name,0,()->{});
   app.styleHeaderIcon(button,name);
   int exact=View.MeasureSpec.makeMeasureSpec(144,View.MeasureSpec.EXACTLY);
   row.measure(exact,exact);
   row.layout(0,0,144,144);
   if(button.getWidth()!=144 || button.getHeight()!=144)throw new AssertionError("Tap target");
   Bitmap bmp=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);
   row.draw(new Canvas(bmp));
   Bitmap repeat=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);
   Canvas repeatCanvas=new Canvas(repeat);
   for(int i=2;i<=60;i++){
       repeat.eraseColor(Color.TRANSPARENT);
       button.invalidate();
       row.draw(repeatCanvas);
       if(!bmp.sameAs(repeat))throw new AssertionError(name+" changed on draw "+i);
   }
   if(name.equals("Help") && bmp.getPixel(72,60)!=app.colors.control)
       throw new AssertionError("Question mark curve is filled");
   output.drawBitmap(bmp,x,810,null);
   int left=144,right=0,top=144,bottom=0;
   for(int y=0;y<144;y++)for(int i=0;i<144;i++){
       if(bmp.getPixel(i,y)!=app.colors.fg)continue;
       left=Math.min(i,left);right=Math.max(i,right);top=Math.min(y,top);bottom=Math.max(y,bottom);
   }
   int height=bottom-top+1;
   System.out.println(app.colors+" "+name+" height "+height+"px, width "+(right-left+1)+"px");
   if(height<60 || Math.abs(left+right-143)>3 || Math.abs(top+bottom-143)>3)failures++;
   return height;
 }
 static void check(Main app,BridgeContext ctx, Canvas output,String label,int x,int y,int w,int h,int fill,int fg,boolean icon){
   LinearLayout row=new LinearLayout(ctx);
   Button b=app.button(row,label,()->{});
   // Theme.Material supplies CENTER for Button. Layoutlib's minimal resource
   // configuration only loads framework values, so supply that default explicitly.
   b.setGravity(Gravity.CENTER);
   if(h==150 && !icon)b.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   app.style(b,label,fill,fg,icon);
   b.setLayoutParams(new LinearLayout.LayoutParams(w,h));
   row.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
   row.layout(0,0,w,h);b.onPreDraw();
   Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
   Canvas c=new Canvas(bmp);row.draw(c);
   output.drawBitmap(bmp,x,y,null);
   int left=w,right=0,top=h,bottom=0,area=0;
   for(int py=0;py<h;py++)for(int px=0;px<w;px++){
       if(bmp.getPixel(px,py)!=fg)continue;
       area++;left=Math.min(px,left);right=Math.max(px,right);top=Math.min(py,top);bottom=Math.max(py,bottom);
   }
   float dx=(left+right+1-w)/2f,dy=(top+bottom+1-h)/2f;
   if(Math.abs(b.getScrollX())>1 || area<45 || Math.abs(dx)>6 || Math.abs(dy)>7 || (icon&&right-left<b.getPaint().measureText(label)+25))failures++;
   System.out.printf("%s %s scroll %d bounds %d x %d offset %.1f,%.1f pixels %d%n",app.colors,label,b.getScrollX(),right-left+1,bottom-top+1,dx,dy,area);
 }
}
