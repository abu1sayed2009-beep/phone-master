package com.phonemaster.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, content, nav;
    boolean dark=true;
    int bg, card, fg, muted, accent;
    Handler handler=new Handler();
    Runnable liveTask;
    String page="Home";
    public void onCreate(Bundle b){super.onCreate(b); show("Home");}
    void colors(){bg=dark?Color.rgb(10,13,22):Color.rgb(244,246,250);card=dark?Color.rgb(23,29,43):Color.WHITE;fg=dark?Color.WHITE:Color.rgb(25,31,44);muted=dark?0xffaab4c7:0xff687386;accent=0xff7c8cff;}
    TextView text(String s,int size, int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    void show(String p){page=p;colors();root=new LinearLayout(this);root.setOrientation(1);root.setPadding(20,22,20,14);root.setBackgroundColor(bg);setContentView(root);
      TextView brand=text("PHONE MASTER",13,accent);brand.setTypeface(null,Typeface.BOLD);root.addView(brand);
      TextView heading=text(p,29,fg);heading.setTypeface(null,Typeface.BOLD);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=12;root.addView(heading,hp);
      ScrollView scroll=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(1);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,0,1);cp.topMargin=16;root.addView(scroll,cp);scroll.addView(content);
      if(p.equals("Home")) home(); else if(p.equals("Device")) device(); else if(p.equals("Hardware")) hardware(); else if(p.equals("Battery")) battery(); else if(p.equals("Display")) display(); else if(p.equals("Sensors")) sensors(); else if(p.equals("Live Monitor")) live(); else if(p.equals("Device Test")) tests(); else if(p.equals("Report")) report();
      nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);String[] items={"Home","Device","Hardware","Battery","More"};for(String item:items){Button b=button(item);b.setTextSize(11);b.setPadding(7,10,7,10);nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{if(item.equals("More")) more();else show(item);});}root.addView(nav);
    }
    Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(fg);b.setAllCaps(false);return b;}
    void section(String title,String value){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(16,14,16,14);box.setBackgroundColor(card);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=10;content.addView(box,lp);TextView a=text(title,12,muted);box.addView(a);TextView v=text(value,17,fg);v.setTypeface(null,Typeface.BOLD);LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-1,-2);vp.topMargin=5;box.addView(v,vp);}
    void action(String s,Runnable r){Button b=button(s);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(card));b.setOnClickListener(v->r.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=8;content.addView(b,lp);}
    String safe(String s){return s==null||s.trim().isEmpty()?"Unavailable":s;}
    void home(){section("DEVICE MODEL",Build.MANUFACTURER+" "+Build.MODEL);section("ANDROID VERSION","Android "+Build.VERSION.RELEASE+" • API "+Build.VERSION.SDK_INT);section("DEVICE",""+Build.DEVICE);section("BUILD",""+Build.DISPLAY);action("Live Monitor",()->show("Live Monitor"));action("Device Test",()->show("Device Test"));action("Full Device Report",()->show("Report"));action("Display & Sensors",()->show("Display"));}
    void device(){section("Manufacturer",Build.MANUFACTURER);section("Brand",Build.BRAND);section("Model",Build.MODEL);section("Device",Build.DEVICE);section("Product",Build.PRODUCT);section("Android",Build.VERSION.RELEASE);section("SDK",String.valueOf(Build.VERSION.SDK_INT));section("Security patch",safe(Build.VERSION.SECURITY_PATCH));section("Build ID",Build.ID);}
    void hardware(){section("Processor",safe(System.getProperty("os.arch")));section("CPU cores",String.valueOf(Runtime.getRuntime().availableProcessors()));section("Supported ABIs",Arrays.toString(Build.SUPPORTED_ABIS));section("Total RAM","Approx. "+(Runtime.getRuntime().totalMemory()/1024/1024)+" MB runtime heap");section("Java VM",System.getProperty("java.vm.name"));}
    void battery(){Intent i=registerReceiver(null,new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));if(i==null){section("Battery","Unavailable");return;}int level=i.getIntExtra("level",-1),scale=i.getIntExtra("scale",100);int pct=level<0? -1:level*100/scale;int temp=i.getIntExtra("temperature",-1);int volt=i.getIntExtra("voltage",-1);int status=i.getIntExtra("status",-1);section("Charge level",pct<0?"Unavailable":pct+"%");section("Temperature",temp<0?"Unavailable":(temp/10.0)+" °C");section("Voltage",volt<0?"Unavailable":volt+" mV");section("Charging status",status==2?"Charging":status==5?"Full":status==3?"Discharging":"Not charging / Unknown");section("Technology",safe(i.getStringExtra("technology")));section("Battery health","Not exposed by this Android device/API");}
    void display(){android.util.DisplayMetrics m=new android.util.DisplayMetrics();getWindowManager().getDefaultDisplay().getRealMetrics(m);section("Resolution",m.widthPixels+" × "+m.heightPixels);section("Density",m.densityDpi+" dpi");section("Scale",m.density+"x");section("Refresh rate",getWindowManager().getDefaultDisplay().getRefreshRate()+" Hz");section("Brightness","System setting not read in this version");section("Sensors","Open Sensors to view available hardware.");action("View Sensors",()->show("Sensors"));}
    void sensors(){SensorManager sm=(SensorManager)getSystemService(SENSOR_SERVICE);List<Sensor> list=sm.getSensorList(Sensor.TYPE_ALL);section("Available sensors",String.valueOf(list.size()));for(Sensor s:list)section(s.getName(),s.getVendor()+" • version "+s.getVersion());}
    void live(){TextView live=text("",19,fg);content.addView(live);liveTask=new Runnable(){public void run(){if(!page.equals("Live Monitor"))return;Intent i=registerReceiver(null,new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));int level=i==null?-1:i.getIntExtra("level",-1);long max=Runtime.getRuntime().maxMemory()/1024/1024,used=(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1024/1024;live.setText("LIVE DEVICE STATUS\n\nBattery: "+level+"%\n\nApp memory used: "+used+" MB\nApp memory limit: "+max+" MB\n\nCPU cores: "+Runtime.getRuntime().availableProcessors()+"\n\nUpdated: "+new Date());handler.postDelayed(this,2000);}};handler.post(liveTask);}
    void tests(){section("Display test","Open a full-screen color test.");action("Start screen color test",()->{final Dialog d=new Dialog(this,android.R.style.Theme_Black_NoTitleBar_Fullscreen);TextView v=text("Tap to change color • Back to exit",20,Color.WHITE);v.setGravity(Gravity.CENTER);final int[] c={0xffe53935,0xff43a047,0xff1e88e5,Color.WHITE,Color.BLACK};final int[] n={0};v.setBackgroundColor(c[0]);v.setOnClickListener(w->{n[0]=(n[0]+1)%c.length;v.setBackgroundColor(c[n[0]]);v.setTextColor(n[0]==3?Color.BLACK:Color.WHITE);});d.setContentView(v);d.show();});action("Sensor availability",()->show("Sensors"));section("Touch test","Use the screen color test and tap different areas to check touch response.");}
    void report(){String r="PHONE MASTER DEVICE REPORT\nGenerated: "+new Date()+"\nManufacturer: "+Build.MANUFACTURER+"\nBrand: "+Build.BRAND+"\nModel: "+Build.MODEL+"\nDevice: "+Build.DEVICE+"\nAndroid: "+Build.VERSION.RELEASE+"\nSDK: "+Build.VERSION.SDK_INT+"\nSecurity patch: "+Build.VERSION.SECURITY_PATCH+"\nCPU architecture: "+System.getProperty("os.arch")+"\nCPU cores: "+Runtime.getRuntime().availableProcessors()+"\nABIs: "+Arrays.toString(Build.SUPPORTED_ABIS);section("Report preview",r);action("Share / Export report",()->{Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/plain");send.putExtra(Intent.EXTRA_SUBJECT,"Phone Master Device Report");send.putExtra(Intent.EXTRA_TEXT,r);startActivity(Intent.createChooser(send,"Export device report"));});}
    void more(){show("More");action("Display",()->show("Display"));action("Sensors",()->show("Sensors"));action("Live Monitor",()->show("Live Monitor"));action("Device Test",()->show("Device Test"));action("Report",()->show("Report"));action(dark?"Switch to Light Theme":"Switch to Dark Theme",()->{dark=!dark;show("More");});section("About","PHONE MASTER • Version 1.0\nDevice information utility");}
    protected void onDestroy(){super.onDestroy();if(liveTask!=null)handler.removeCallbacks(liveTask);}
}
