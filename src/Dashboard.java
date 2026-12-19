package de.ttn.ridelab;
import de.ttn.ui.AppInfo;
import de.ttn.ui.SystemFrame;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public final class Dashboard extends de.ttn.radtacho.Tacho {
    int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    GradientDrawable surface(int top,int bottom,int edge,int radius){
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{top,bottom});
        g.setCornerRadius(dp(radius));g.setStroke(dp(1),edge);return g;
    }
    void skin(View v,android.graphics.drawable.Drawable background){
        int l=v.getPaddingLeft(),r=v.getPaddingRight(),t=v.getPaddingTop(),b=v.getPaddingBottom();
        v.setBackground(background);v.setPadding(l,t,r,b);
    }
    interface Changed{void update();}
    void watch(TextView v,Changed action){
        v.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int c,int f){}
            public void onTextChanged(CharSequence s,int a,int b,int c){action.update();}
            public void afterTextChanged(Editable e){}
        });
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        LinearLayout root=(LinearLayout)((ViewGroup)findViewById(android.R.id.content)).getChildAt(0);
        decorate(root);
        root.setBackgroundColor(Ocean.BG);


        LinearLayout status=(LinearLayout)root.getChildAt(0);
        TextView sky=(TextView)status.getChildAt(1);
        Changed fix=()->{
            boolean ok=sky.getText().toString().endsWith(Lang.text("3D-Fix"));
            if(Boolean.valueOf(ok).equals(status.getTag()))return;
            status.setTag(ok);
            skin(status,ok?surface(0xff17443f,0xff122e35,0xff25605a,16):surface(0xff332d23,0xff20262b,0xff564630,16));
            sky.setTextColor(ok?Ocean.MINT:Ocean.GOLD);
        };
        for(int i=0;i<status.getChildCount();i++){
            TextView t=(TextView)status.getChildAt(i);
            t.setTextColor(i==2?Ocean.SUB:Ocean.TEXT);
            t.setTextSize(i==2?12:14);
        }
        fix.update();watch(sky,fix);
        ScrollView scroll=(ScrollView)root.getChildAt(1);
        LinearLayout content=(LinearLayout)scroll.getChildAt(0);
        LinearLayout drive=(LinearLayout)content.getChildAt(0);
        View hero=drive.getChildAt(0);
        skin(hero,Ocean.card(this,true));
        LinearLayout speedColumn=(LinearLayout)((LinearLayout)hero).getChildAt(0);
        TextView speed=(TextView)speedColumn.getChildAt(0);
        speed.setTextColor(Ocean.MINT);speed.setTypeface(Typeface.DEFAULT_BOLD);speed.setLetterSpacing(-.04f);
        TextView unit=(TextView)speedColumn.getChildAt(1);
        unit.setTextColor(Ocean.SUB);unit.setTextSize(17);
        LinearLayout grade=(LinearLayout)drive.getChildAt(2);
        ((TextView)grade.getChildAt(1)).setTextColor(Ocean.GOLD);
        TextView totals=(TextView)((LinearLayout)drive.getChildAt(3)).getChildAt(1);
        totals.setTextColor(Ocean.MINT);
        boolean de=Lang.locale()==Locale.GERMANY;
        addRunControls(root, hero, content, de);
        prepareMapExport(content, de);
        
        final View[] sections={drive,drive.getChildAt(3),content.getChildAt(1),content.getChildAt(3)};
        // Keep navigation targets bound to their original views before reordering cards.
        String gradeTitle=Lang.text("Steigung in Fahrtrichtung");
        for(int i=1;i<drive.getChildCount();i++){
            View card=drive.getChildAt(i);
            if(hasTitle(card,gradeTitle)){
                if(i!=1){
                    drive.removeViewAt(i);
                    drive.addView(card,1);
                }
                break;
            }
        }
        Ocean.Nav nav=new Ocean.Nav(this,
            de?new String[]{"Tacho","Profil","Karte","Testläufe"}:new String[]{"Speed","Profile","Map","Runs"},
            new String[]{"speed","hill","map","bars"},index->{
                int dest=index==0?0:Math.max(0,offset(sections[index],content)-dp(4));
                scroll.smoothScrollTo(0,dest);
            });
        scroll.getViewTreeObserver().addOnScrollChangedListener(()->{
            int y=scroll.getScrollY();
            int index=0;
            for(int i=1;i<sections.length;i++){
                int pos=offset(sections[i],content);
                if(pos<=y+dp(18)||(i==3&&!scroll.canScrollVertically(1)&&y>0))index=i;
            }
            nav.show(index);
        });
        LinearLayout brand=Ocean.brand(this,"TTN RideLab","speed");
        ((LinearLayout.LayoutParams)brand.getChildAt(1).getLayoutParams()).width=0;
        ((LinearLayout.LayoutParams)brand.getChildAt(1).getLayoutParams()).weight=1;
        Button info=AppInfo.icon(this,()->AppInfo.show(this,"https://github.com/starbase64/TTN-RideLab",()->UpdateCheck.check(this,de)));
        info.setText(de?"ⓘ  App-Info":"ⓘ  App info");
        info.setAllCaps(false);
        info.setTextSize(16);
        info.setPadding(dp(10),0,dp(10),0);
        brand.addView(info,-2,dp(48));
        root.addView(brand,0,new LinearLayout.LayoutParams(-1,-2));
        ride = new RideRecording(this, de);
        root.addView(ride.button,3,new LinearLayout.LayoutParams(-1,-2));
        root.addView(nav,new LinearLayout.LayoutParams(-1,-2));
        scroll.setVerticalScrollBarEnabled(false);
        SystemFrame.install(this);
        showFirstRunGuide(de);
    }
    private android.webkit.WebView findMap(View view){
        if(view instanceof android.webkit.WebView)return (android.webkit.WebView)view;
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){
                android.webkit.WebView map=findMap(group.getChildAt(i));
                if(map!=null)return map;
            }
        }
        return null;
    }

    private void prepareMapExport(View content,boolean de){
        Button original=findButton(content,Lang.text("Bildexport"));
        android.webkit.WebView map=findMap(content);
        if(original==null||map==null)return;
        LinearLayout row=(LinearLayout)original.getParent();
        int slot=row.indexOfChild(original);
        Button export=new Button(this);
        export.setText(original.getText());
        export.setAllCaps(false);
        Ocean.action(export,0);
        row.addView(export,slot,original.getLayoutParams());
        original.setVisibility(View.GONE);
        export.setOnClickListener(v->{
            export.setEnabled(false);
            awaitMap(map,original,export,de,android.os.SystemClock.uptimeMillis()+8000);
        });
    }

    private void awaitMap(android.webkit.WebView map,Button original,Button export,boolean de,long deadline){
        map.evaluateJavascript("typeof exportState==='function'?exportState():'loading'",state->{
            if(isDestroyed()||isFinishing())return;
            if("\"ready\"".equals(state)){
                map.postVisualStateCallback(0,new android.webkit.WebView.VisualStateCallback(){
                    public void onComplete(long id){
                        export.setEnabled(true);
                        if(!isDestroyed()&&!isFinishing())original.performClick();
                    }
                });
            }else if("\"empty\"".equals(state)){
                export.setEnabled(true);
                original.performClick();
            }else if("\"error\"".equals(state)||android.os.SystemClock.uptimeMillis()>=deadline){
                export.setEnabled(true);
                Toast.makeText(this,de?"Karte konnte nicht geladen werden. Bitte erneut versuchen.":"Map could not load. Please try again.",Toast.LENGTH_LONG).show();
            }else map.postDelayed(()->awaitMap(map,original,export,de,deadline),150);
        });
    }

    private boolean hasTitle(View view,String title){
        if(view instanceof TextView)return title.contentEquals(((TextView)view).getText());
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){
                if(hasTitle(group.getChildAt(i),title))return true;
            }
        }
        return false;
    }

    private void showFirstRunGuide(boolean de){
        android.content.SharedPreferences prefs=getSharedPreferences("introduction",MODE_PRIVATE);
        if(prefs.getBoolean("seen",false))return;
        String guide=de
            ? "Fahrt starten zeichnet deine GPS-Strecke auf. Mit Fahrt stoppen kannst du sie als CSV speichern.\n\n"
              + "Test starten beginnt einen Beschleunigungs- oder Bremstest. Test stoppen beendet die Messung. Stoppen & speichern führt beide Schritte aus. Test zurücksetzen bereitet den nächsten Lauf vor.\n\n"
              + "Unten wechselst du zwischen Tacho, Profil, Karte und Testläufen. Mit Laden öffnest du einen gespeicherten Test. Auf Updates prüfen findest du am Seitenende."
            : "Start ride records your GPS route. Tap Stop ride to save it as a CSV.\n\n"
              + "Start test begins an acceleration or braking test. Stop test ends the measurement. Stop & save does both. Reset test prepares the next run.\n\n"
              + "Use the bottom bar to switch between Speed, Profile, Map and Runs. Tap Load to open a saved test. Check for updates is at the end of the page.";
        new android.app.AlertDialog.Builder(this)
            .setTitle(de?"Willkommen bei TTN RideLab":"Welcome to TTN RideLab")
            .setMessage(guide)
            .setPositiveButton(de?"Los geht’s":"Get started",(dialog,which)->prefs.edit().putBoolean("seen",true).apply())
            .setOnCancelListener(dialog->prefs.edit().putBoolean("seen",true).apply())
            .show();
    }
    private RideRecording ride;
    @Override public void onDestroy(){
        if(ride!=null)ride.close();
        super.onDestroy();
    }
    @Override public void onActivityResult(int request,int result,android.content.Intent data){
        if(request==RideRecording.EXPORT && ride!=null){
            if(result==RESULT_OK && data!=null && data.getData()!=null)ride.export(data.getData());
            return;
        }
        super.onActivityResult(request,result,data);
    }
    private Button findButton(View view,String caption){
        if(view instanceof Button && caption.equalsIgnoreCase(((Button)view).getText().toString()))
            return (Button)view;
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){
                Button found=findButton(group.getChildAt(i),caption);
                if(found!=null)return found;
            }
        }
        return null;
    }
    private void addRunControls(LinearLayout root,View hero,View runs,boolean de){
        Button test=findButton(hero,"Start");
        Button original=findButton(runs,Lang.text("Speichern"));
        if(test==null||original==null)return;
        LinearLayout row=(LinearLayout)original.getParent();
        LinearLayout panel=new LinearLayout(this);
        root.addView(panel,1,new LinearLayout.LayoutParams(-1,-2));
        test.setVisibility(View.GONE);
        Button control=new Button(this);
        control.setAllCaps(false);
        panel.addView(control,new LinearLayout.LayoutParams(0,-2,1));

        // Keep the original save listener, including its folder and permission handling.
        row.removeView(original);
        Button save=new Button(this);
        save.setAllCaps(false);
        panel.addView(save,new LinearLayout.LayoutParams(0,-2,1));
        Ocean.action(save,1);
        Changed update=()->{
            String caption=test.getText().toString();
            boolean active=caption.equalsIgnoreCase(Lang.text("Stopp"));
            boolean finished=caption.equalsIgnoreCase("Reset");
            control.setText(active?(de?"Test stoppen":"Stop test"):finished?
                (de?"Test zurücksetzen":"Reset test"):(de?"Test starten":"Start test"));
            Ocean.action(control,active||finished?2:1);
            save.setText(active?(de?"Stoppen & speichern":"Stop & save"):Lang.text("Speichern"));
            save.setEnabled(active||finished);
            save.setAlpha(save.isEnabled()?1f:.5f);
        };
        control.setOnClickListener(v->test.performClick());
        save.setOnClickListener(v->{
            if(test.getText().toString().equalsIgnoreCase(Lang.text("Stopp")))test.performClick();
            if(test.getText().toString().equalsIgnoreCase("Reset"))original.performClick();
        });
        watch(test,update);update.update();
    }
    private int offset(View child,ViewGroup ancestor){
        Rect r=new Rect();child.getDrawingRect(r);ancestor.offsetDescendantRectToMyCoords(child,r);return r.top;
    }
    private void decorate(View view){
        if(view instanceof android.webkit.WebView)return;
        if(view instanceof Button){
            Button b=(Button)view;
            Changed update=()->{
                String caption=b.getText().toString();
                boolean stop=caption.equalsIgnoreCase(Lang.text("Stopp"));
                boolean start=caption.equalsIgnoreCase("Start")||caption.equalsIgnoreCase(Lang.text("Speichern"));
                Ocean.action(b,stop||caption.equalsIgnoreCase("Reset")?2:start?1:0);
                if(caption.contains("▾")||caption.contains("▴"))b.setTextSize(12);
            };
            update.update();watch(b,update);return;
        }
        if(view instanceof TextView){
            TextView t=(TextView)view;
            float size=t.getTextSize()/getResources().getDisplayMetrics().scaledDensity;
            t.setTextColor(size<15?Ocean.SUB:Ocean.TEXT);
            if(size>=16)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            return;
        }
        if(!(view instanceof ViewGroup))return;
        ViewGroup group=(ViewGroup)view;
        if(group.getBackground() instanceof GradientDrawable){
            skin(group,Ocean.card(this,false));
            group.setElevation(0);
        }
        for(int i=0;i<group.getChildCount();i++){
            View child=group.getChildAt(i);
            if(child.getClass().getName().equals("de.ttn.radtacho.RideProfile")){
                try{
                    java.lang.reflect.Field field=child.getClass().getDeclaredField("points");field.setAccessible(true);
                    @SuppressWarnings("unchecked") List<double[]> points=(List<double[]>)field.get(child);
                    Terrain chart=new Terrain(this,points);
                    ViewGroup.LayoutParams lp=child.getLayoutParams();
                    group.removeViewAt(i);
                    FrameLayout frame=new FrameLayout(this);group.addView(frame,i,lp);
                    frame.addView(child);child.setAlpha(0f);frame.addView(chart);
                    frame.getViewTreeObserver().addOnPreDrawListener(()->{chart.refresh();return true;});
                }catch(ReflectiveOperationException ignored){}
            }else decorate(child);
        }
    }
}
