package de.ttn.ridelab;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.util.TypedValue;

final class Ocean {
    static final int BG=0xff08121c, CARD=0xff112130, LINE=0xff253848, TEXT=0xfff1f7fc,
        SUB=0xffa4bbcf, MINT=0xff57e7c7, GOLD=0xffffc068, BLUE=0xff67c9ff, RED=0xffff9799;
    static int dp(Context c,int d){return Math.round(c.getResources().getDisplayMetrics().density*d);}
    static GradientDrawable bg(Context c,int top,int bottom,int edge,int r){
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{top,bottom});
        g.setCornerRadius(dp(c,r));g.setStroke(dp(c,1),edge);return g;
    }
    static GradientDrawable card(Context c,boolean hero){
        return hero?bg(c,0xff133a40,0xff102534,0xff255055,19):bg(c,CARD,CARD,LINE,18);
    }
    static void action(Button b,int type){
        Context c=b.getContext();
        int fill=type==2?0xff492630:type==1?0xff194740:0xff1a3346;
        int edge=type==2?0xff8a424d:type==1?0xff28665c:0xff2a485c;
        b.setBackgroundTintList(null);b.setAllCaps(false);b.setStateListAnimator(null);
        b.setTextColor(type==2?RED:type==1?MINT:TEXT);b.setTextSize(14);
        b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(dp(c,48));b.setMinimumHeight(dp(c,48));
        b.setBackground(new InsetDrawable(new RippleDrawable(ColorStateList.valueOf(0x3357e7c7),bg(c,fill,fill,edge,13),null),dp(c,2),dp(c,3),dp(c,2),dp(c,3)));
        b.setPadding(dp(c,5),dp(c,7),dp(c,5),dp(c,7));
    }
    static LinearLayout brand(Context c,String name,String mark){
        LinearLayout l=new LinearLayout(c);l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(dp(c,6),dp(c,5),dp(c,6),dp(c,5));
        l.addView(new Glyph(c,mark,MINT),new LinearLayout.LayoutParams(dp(c,35),dp(c,32)));
        TextView t=new TextView(c);t.setText(name);t.setTextSize(21);t.setLetterSpacing(-.025f);t.setTypeface(Typeface.DEFAULT_BOLD);t.setTextColor(TEXT);t.setPadding(dp(c,9),0,0,0);
        l.addView(t,new LinearLayout.LayoutParams(-1,-2));return l;
    }
    interface Pick {void select(int index);}
    static class Nav extends LinearLayout{
        int active=-1;
        Nav(Context c,String[] labels,String[] icons,Pick pick){
            super(c);setBackgroundColor(0xff101f2c);setPadding(0,dp(c,5),0,dp(c,6));
            for(int i=0;i<labels.length;i++){
                final int k=i;LinearLayout item=new LinearLayout(c);
                item.setOrientation(VERTICAL);item.setGravity(Gravity.CENTER);item.setMinimumHeight(dp(c,52));
                item.setClickable(true);item.setFocusable(true);item.setContentDescription(labels[i]);
                item.addView(new Glyph(c,icons[i],SUB),new LinearLayout.LayoutParams(dp(c,52),dp(c,29)));
                TextView t=new TextView(c);t.setText(labels[i]);t.setGravity(Gravity.CENTER);t.setSingleLine(true);
                t.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,TypedValue.COMPLEX_UNIT_SP);
                t.setTypeface(Typeface.create("sans-serif-medium",0));
                item.addView(t,new LinearLayout.LayoutParams(-1,dp(c,21)));
                item.setOnClickListener(v->pick.select(k));
                addView(item,new LinearLayout.LayoutParams(0,-2,1));
            }
            show(0);
        }
        void show(int idx){
            if(active==idx)return;active=idx;
            for(int j=0;j<getChildCount();j++){
                boolean on=j==idx;LinearLayout item=(LinearLayout)getChildAt(j);item.setSelected(on);
                Glyph g=(Glyph)item.getChildAt(0);g.color=on?MINT:SUB;g.invalidate();
                g.setBackground(on?bg(getContext(),0xff17443f,0xff17443f,0xff17443f,16):null);
                ((TextView)item.getChildAt(1)).setTextColor(g.color);
            }
        }
    }
    static class Glyph extends View{
        final Paint p=new Paint(1);final Path path=new Path();int color;
        Glyph(Context c,String symbol,int tint){
            super(c);color=tint;
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.85f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
            switch(symbol){
            case "home":rect(3,3,10,12);rect(14,3,21,8);rect(3,16,10,21);rect(14,12,21,21);break;
            case "curve":line(2,13,6,13,9,6,12,19,16,3,19,13,22,13);break;
            case "bars":line(4,4,4,20,21,20);line(9,15,9,10);line(14,15,14,4);line(19,15,19,7);break;
            case "files":line(3,20,3,5,10,5,12,8,21,8,21,20,3,20);line(7,13,17,13);break;
            case "battery":rect(2,6,20,18);line(22,10,22,14);line(12,9,9,12,13,12,10,15);break;
            case "speed":path.addArc(new RectF(2,4,22,24),150,240);line(12,14,18,8);path.addCircle(12,14,1.3f,Path.Direction.CW);break;
            case "map":line(3,5,9,3,15,5,21,3,21,19,15,21,9,19,3,21,3,5);line(9,3,9,19);line(15,5,15,21);break;
            case "hill":line(2,19,9,6,14,14,17,10,22,19,2,19);break;
            }
        }
        void rect(float l,float t,float r,float b){path.addRoundRect(new RectF(l,t,r,b),1,1,Path.Direction.CW);}
        void line(float... a){path.moveTo(a[0],a[1]);for(int i=2;i<a.length;i+=2)path.lineTo(a[i],a[i+1]);}
        protected void onDraw(Canvas c){p.setColor(color);float factor=Math.min(getWidth(),getHeight())/29f;c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(factor,factor);c.translate(-12,-12);c.drawPath(path,p);c.restore();}
    }
}
