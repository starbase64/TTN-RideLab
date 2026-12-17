package de.ttn.ridelab;

import android.app.*;
import android.content.*;
import android.location.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class RideRecording implements LocationListener {
    static final int EXPORT = 19375;
    final Dashboard app;
    final boolean de;
    final Button button;
    final File draft;
    final LocationManager gps;
    boolean active;
    long points;

    RideRecording(Dashboard app, boolean de){
        this.app=app;
        this.de=de;
        draft=new File(app.getFilesDir(),"ride-pending.csv");
        gps=(LocationManager)app.getSystemService(Context.LOCATION_SERVICE);
        button=new Button(app);
        button.setAllCaps(false);
        button.setOnClickListener(v->{
            if(active)stop();
            else if(draft.exists())saveDialog();
            else start();
        });
        refresh();
    }
    String tr(String german,String english){return de?german:english;}
    void refresh(){
        button.setText(active?tr("Fahrt stoppen","Stop ride")+" · "+points+" GPS":
            draft.exists()?tr("Fahrt speichern","Save ride"):tr("Fahrt starten","Start ride"));
        Ocean.action(button,active?2:1);
    }
    void message(String text){Toast.makeText(app,text,Toast.LENGTH_LONG).show();}
    void start(){
        try{
            if(!gps.isProviderEnabled(LocationManager.GPS_PROVIDER)){
                message(tr("Bitte GPS aktivieren.","Please enable GPS."));return;
            }
            gps.requestLocationUpdates(LocationManager.GPS_PROVIDER,0,0,this);
            try(FileOutputStream file=new FileOutputStream(draft)){
                file.write("time_utc_ms,latitude,longitude,altitude_m,speed_kmh,accuracy_m\n".getBytes("UTF-8"));
            }
            points=0;
            active=true;
        }catch(IOException|RuntimeException e){
            close();
            message(tr("Aufzeichnung konnte nicht starten. ","Could not start recording. ")+e.getLocalizedMessage());
        }
        refresh();
    }
    public void onLocationChanged(Location location){
        if(!active)return;
        String line=location.getTime()+","+location.getLatitude()+","+location.getLongitude()+","+
            (location.hasAltitude()?Double.toString(location.getAltitude()):"")+","+
            (location.hasSpeed()?Double.toString(location.getSpeed()*3.6):"")+","+
            (location.hasAccuracy()?Float.toString(location.getAccuracy()):"")+"\n";
        try(FileOutputStream file=new FileOutputStream(draft,true)){
            file.write(line.getBytes("UTF-8"));
            points++;
        }catch(IOException e){
            close();
            message(tr("Aufzeichnung unterbrochen. ","Recording interrupted. ")+e.getLocalizedMessage());
        }
        refresh();
    }
    public void onStatusChanged(String provider,int status,Bundle extras){}
    public void onProviderEnabled(String provider){}
    public void onProviderDisabled(String provider){}
    void close(){
        active=false;
        try{gps.removeUpdates(this);}catch(SecurityException ignored){}
    }
    void stop(){
        close();
        refresh();
        saveDialog();
    }
    void saveDialog(){
        new AlertDialog.Builder(app).setTitle(tr("Fahrt speichern","Save ride"))
            .setMessage(tr("GPS-Aufzeichnung als CSV speichern?","Save the GPS recording as a CSV file?"))
            .setNegativeButton(tr("Später","Later"),null)
            .setPositiveButton(tr("Speichern","Save"),(d,w)->{
                String stamp=new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss",Locale.ROOT).format(new Date(draft.lastModified()));
                Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("text/csv").putExtra(Intent.EXTRA_TITLE,"TTN-RideLab-"+stamp+".csv")
                    .putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI,
                        Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADownload"));
                app.startActivityForResult(intent,EXPORT);
            }).show();
    }
    void export(Uri uri){
        try(InputStream in=new FileInputStream(draft);OutputStream out=app.getContentResolver().openOutputStream(uri,"wt")){
            if(out==null)throw new IOException("Output unavailable");
            byte[] data=new byte[8192];
            int n;
            while((n=in.read(data))!=-1)out.write(data,0,n);
        }catch(IOException|RuntimeException e){
            message(tr("Speichern fehlgeschlagen. ","Save failed. ")+e.getLocalizedMessage());return;
        }
        if(!draft.delete()){
            message(tr("Exportiert. Lokale Kopie bleibt erhalten.","Exported. Local copy retained."));
        }else message(tr("Fahrt gespeichert","Ride saved"));
        refresh();
    }
}