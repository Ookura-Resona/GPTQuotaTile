from pathlib import Path
def s(name,body,ext='',impl='',imports='',kind='class'):
    pkg,cn=name.rsplit('.',1)
    if pkg.find('.')<0:pkg='android.'+pkg
    f=Path('stubs')/pkg.replace('.','/')/(cn+'.java');f.parent.mkdir(parents=True,exist_ok=True)
    f.write_text(f'package {pkg};\n{imports}\npublic {kind} {cn} '+ ('extends '+ext if ext else '') + (' implements '+impl if impl else '')+' {\n'+body+'\n}\n')
s('com.peeks.quotatile.R','public static final class drawable {public static final int launcher=0x7f010000,meter=0x7f010001;}')
s('os.Build','public static class VERSION {public static int SDK_INT=35;}')
s('os.IBinder','',kind='interface')
s('os.Bundle','public java.util.HashMap<String,Object> vals=new java.util.HashMap<>();public void putBinder(String key,IBinder val){vals.put(key,val);} public void putInt(String key,int val){vals.put(key,val);}')
s('net.Uri','public String s; public static Uri parse(String s){Uri u=new Uri();u.s=s;return u;}')
s('content.ComponentName','public String pkg;public Class<?> cls;public ComponentName(Context c, Class<?> cls){this.cls=cls;} public String getPackageName(){return pkg;}')
s('android.content.pm.PackageManager','')
s('content.Intent','''public static final String ACTION_VIEW="android.intent.action.VIEW",CATEGORY_BROWSABLE="android.intent.category.BROWSABLE";
public static final int FLAG_ACTIVITY_NEW_TASK=0x10000000, FLAG_ACTIVITY_NO_ANIMATION=0x10000, FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS=0x800000;
public String action,pkg,category; public android.net.Uri uri; public int flags;public Class<?> cls;public android.os.Bundle extras;
public Intent(String a,android.net.Uri u){action=a;uri=u;}
public Intent(Context c,Class<?> cl){cls=cl;}
public Intent addFlags(int f){flags|=f;return this;}
public Intent addCategory(String s){category=s;return this;}
public Intent setPackage(String p){pkg=p;return this;}
public Intent putExtras(android.os.Bundle e){extras=e;return this;}
public static String defaultBrowser;
public ComponentName resolveActivity(android.content.pm.PackageManager pm){if(defaultBrowser==null)return null; ComponentName c=new ComponentName(null,null); c.pkg=defaultBrowser; return c;}
''')
s('util.DisplayMetrics','public int heightPixels=2100;public float density=2.75f;')
s('android.content.res.Resources','public android.util.DisplayMetrics metrics=new android.util.DisplayMetrics();public android.util.DisplayMetrics getDisplayMetrics(){return metrics;}')
s('content.Context','''public android.app.StatusBarManager manager=new android.app.StatusBarManager();
public android.content.res.Resources res=new android.content.res.Resources(); public android.content.res.Resources getResources(){return res;}
public android.content.pm.PackageManager getPackageManager(){return null;}
public <T> T getSystemService(Class<T> cl){return cl.cast(manager);}
public java.util.concurrent.Executor getMainExecutor(){return Runnable::run;}
public android.content.Intent started;
public void startActivity(android.content.Intent intent){started=intent;}''')
s('app.Activity','''protected void onCreate(android.os.Bundle saved){} protected void onActivityResult(int request,int result,android.content.Intent data){}
public android.view.View root; public void setContentView(android.view.View v){root=v;}
public boolean finished=false;public void finish(){finished=true;}
public int attempts=0,failures=0,requestCode=0;
public void startActivityForResult(android.content.Intent i,int n){if(++attempts<=failures)throw new RuntimeException();started=i;requestCode=n;}''','android.content.Context')
s('app.StatusBarManager','''public int result=2,calls=0;public android.content.ComponentName component;
public void requestAddTileService(android.content.ComponentName c,CharSequence label,android.graphics.drawable.Icon icon,java.util.concurrent.Executor e,java.util.function.Consumer<Integer> callback){calls++;component=c;if(result<0)throw new IllegalStateException();e.execute(()->callback.accept(result));}''')
s('app.PendingIntent','''public static final int FLAG_IMMUTABLE=0x4000000,FLAG_UPDATE_CURRENT=0x8000000; public android.content.Intent launch;public int flags;
public static PendingIntent getActivity(android.content.Context c,int r,android.content.Intent i,int f){PendingIntent p=new PendingIntent();p.launch=i;p.flags=f;return p;}''')
s('android.service.quicksettings.Tile','''public static final int STATE_INACTIVE=1;public CharSequence subtitle,label,description;public int state;public boolean updated;
public void setState(int state){this.state=state;}
public void setLabel(CharSequence x){label=x;}public void setSubtitle(CharSequence x){subtitle=x;}
public void setContentDescription(CharSequence x){description=x;}public void updateTile(){updated=true;}''')
s('android.service.quicksettings.TileService','''public Tile tile=new Tile();public boolean locked;public Runnable pendingUnlock;public android.app.PendingIntent pending;
public void onClick(){}public void onStartListening(){}public Tile getQsTile(){return tile;}public boolean isLocked(){return locked;}
public void unlockAndRun(Runnable r){pendingUnlock=r;}
public void startActivityAndCollapse(android.content.Intent i){started=i;}
public void startActivityAndCollapse(android.app.PendingIntent p){pending=p;started=p.launch;}''','android.content.Context')
s('graphics.Typeface','public static final Typeface DEFAULT_BOLD=new Typeface();')
s('android.graphics.drawable.Drawable','')
s('android.graphics.drawable.Icon','public static Icon createWithResource(android.content.Context c,int id){return new Icon();}')
s('android.graphics.drawable.GradientDrawable','public void setColor(int c){}public void setCornerRadius(float r){}','Drawable')
s('view.Gravity','public static final int CENTER=17;')
s('view.View','''public View(android.content.Context c){} public interface OnClickListener{void onClick(View v);}
int id;public int getId(){return id;}public void setId(int id){this.id=id;}public OnClickListener click; public void setOnClickListener(OnClickListener l){click=l;}
public void setPadding(int l,int t,int r,int b){}public void setBackground(android.graphics.drawable.Drawable d){}public void setBackgroundColor(int c){}public void setFitsSystemWindows(boolean f){}''')
s('view.ViewGroup','''public static class LayoutParams{public LayoutParams(int w,int h){}}public static class MarginLayoutParams extends LayoutParams{public MarginLayoutParams(int w,int h){super(w,h);}public int topMargin;}
public ViewGroup(android.content.Context c){super(c);}public java.util.List<View> children=new java.util.ArrayList<>();
public void addView(View v,int w,int h){children.add(v);}public void addView(View v,LayoutParams p){children.add(v);}''','View')
s('widget.ScrollView','public ScrollView(android.content.Context c){super(c);}','android.view.ViewGroup')
s('widget.LinearLayout','public static final int VERTICAL=1;public static class LayoutParams extends MarginLayoutParams{public LayoutParams(int w,int h){super(w,h);}} public LinearLayout(android.content.Context c){super(c);}public void setOrientation(int n){}','android.view.ViewGroup')
s('widget.TextView','''public TextView(android.content.Context c){super(c);}public CharSequence text; public void setText(CharSequence t){text=t;}public void setTextSize(float x){}
public void setTextColor(int c){}public void setTypeface(android.graphics.Typeface t){}public void setLineSpacing(float a,float b){}public void setAllCaps(boolean b){}public void setGravity(int g){}''','android.view.View')
s('widget.Button','public Button(android.content.Context c){super(c);}','TextView')
s('widget.ImageView','public ImageView(android.content.Context c){super(c);}public void setImageResource(int id){}','android.view.View')
s('widget.Toast','''public static final int LENGTH_LONG=1;public static String shown;public CharSequence value;public static Toast makeText(android.content.Context c,CharSequence s,int d){Toast t=new Toast();t.value=s;return t;}public void show(){shown=value.toString();}''')
