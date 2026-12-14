package de.ttn.ridelab;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import java.util.*;

final class Terrain extends View{
    final List<double[]> pts;
    final Paint p=new Paint(1);final int[] colors={Ocean.MINT,Ocean.GOLD,Ocean.BLUE};
    final float density; int oldN=-1,selected=-1; double oldD=-1;float left,right;
    Terrain(Context c,List<double[]> points){super(c);pts=points;density=getResources().getDisplayMetrics().density;}
    void refresh(){double d=pts.isEmpty()?0:pts.get(pts.size()-1)[0];if(oldN!=pts.size()||d!=oldD){oldN=pts.size();oldD=d;selected=-1;invalidate();}}
    public boolean onTouchEvent(MotionEvent e){
        if(pts.isEmpty()||right<=left)return false;
        int a=e.getActionMasked();
        if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_MOVE){
            double target=(e.getX()/density-left)/(right-left)*pts.get(pts.size()-1)[0];int lo=0,hi=pts.size()-1;
            while(lo<hi){int m=(lo+hi)/2;if(pts.get(m)[0]<target)lo=m+1;else hi=m;}
            selected=lo;if(lo>0&&Math.abs(pts.get(lo-1)[0]-target)<Math.abs(pts.get(lo)[0]-target))selected--;
            invalidate();return true;
        }
        if(a==MotionEvent.ACTION_UP)performClick();return true;
    }
    public boolean performClick(){super.performClick();return true;}
    String num(double n){return String.format(Lang.locale(),"%.0f",n);}
    void txt(Canvas c,String s,float x,float y,int color,Paint.Align align){p.setColor(color);p.setTextAlign(align);c.drawText(s,x,y,p);}
    protected void onDraw(Canvas c){
        c.save();c.scale(density,density);float w=getWidth()/density,h=getHeight()/density,top=39,bottom=h-28;
        p.setTextSize(11);p.setStyle(Paint.Style.FILL);
        double[] low={0,0,0},high={1,1,1};
        for(double[] q:pts)for(int j=0;j<3;j++)if(Double.isFinite(q[j+1])){low[j]=Math.min(low[j],Math.floor(q[j+1]));high[j]=Math.max(high[j],Math.ceil(q[j+1]));}
        left=8+Math.max(p.measureText(num(low[0])),p.measureText(num(high[0])));
        right=w-23-Math.max(p.measureText(num(low[1])),p.measureText(num(high[1])))-p.measureText(num(high[2]));
        String[] names={Lang.text("Höhe (m)"),Lang.text("Steigung (%)"),Lang.text("Tempo (km/h)")};
        for(int j=0;j<3;j++)txt(c,names[j],w*(j+.5f)/3,16,colors[j],Paint.Align.CENTER);
        double distance=pts.isEmpty()?0:pts.get(pts.size()-1)[0];
        for(int i=0;i<5;i++){
            float y=bottom-(bottom-top)*i/4,x=left+(right-left)*i/4;
            p.setColor(0xff304758);p.setStrokeWidth(.8f);c.drawLine(left,y,right,y,p);c.drawLine(x,top,x,bottom,p);
            for(int j=0;j<3;j++)txt(c,String.format(Lang.locale(),(high[j]-low[j])<4?"%.1f":"%.0f",low[j]+(high[j]-low[j])*i/4),
                j==0?left-4:j==1?right+4:w,y+3,colors[j],j==1?Paint.Align.LEFT:Paint.Align.RIGHT);
        }
        txt(c,"0 m",left,bottom+17,-1,Paint.Align.LEFT);txt(c,num(distance)+" m",right,bottom+17,-1,Paint.Align.RIGHT);
        if(distance<=0){txt(c,Lang.text("Warte auf Fahrt"),w/2,(top+bottom)/2,-1,Paint.Align.CENTER);c.restore();return;}
        for(int j=0;j<3;j++){
            Path line=new Path(),fill=new Path();boolean open=false;float last=0;
            for(double[] q:pts){
                if(!Double.isFinite(q[j+1])){if(open){fill.lineTo(last,bottom);fill.close();}open=false;continue;}
                float x=left+(right-left)*(float)(q[0]/distance),y=bottom-(bottom-top)*(float)((q[j+1]-low[j])/(high[j]-low[j]));
                if(!open){line.moveTo(x,y);fill.moveTo(x,bottom);fill.lineTo(x,y);}else{line.lineTo(x,y);fill.lineTo(x,y);}open=true;last=x;
            }
            if(open){fill.lineTo(last,bottom);fill.close();}
            if(j==0){p.setColor(0xff142e3a);c.save();c.translate(2,2);c.drawPath(fill,p);c.restore();
                p.setColor(-1);p.setShader(new LinearGradient(0,top,0,bottom,0x8957e7c7,0x05132130,Shader.TileMode.CLAMP));c.drawPath(fill,p);p.setShader(null);}
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(j==0?3:2);p.setColor(colors[j]);c.drawPath(line,p);p.setStyle(Paint.Style.FILL);
        }
        if(selected>=0&&selected<pts.size()){
            double[] q=pts.get(selected);float x=left+(right-left)*(float)(q[0]/distance);p.setColor(-1);c.drawLine(x,top,x,bottom,p);
            StringBuilder s=new StringBuilder(num(q[0])+" m");String[] units={" m"," %"," km/h"};
            for(int j=0;j<3;j++)s.append("  ·  ").append(Double.isFinite(q[j+1])?String.format(Lang.locale(),"%.1f",q[j+1]):"—").append(units[j]);
            txt(c,s.toString(),w/2,31,-1,Paint.Align.CENTER);
        }c.restore();
    }
}
