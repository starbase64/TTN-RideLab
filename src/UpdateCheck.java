package de.ttn.ridelab;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.net.URL;
import java.net.HttpURLConnection;
import java.util.Scanner;
import org.json.JSONObject;

final class UpdateCheck {
    static void add(Activity activity, LinearLayout content, boolean de) {
        Button button = new Button(activity);
        String label = de ? "Auf Updates prüfen" : "Check for updates";
        button.setText(label);
        button.setAllCaps(false);
        Ocean.action(button, 0);
        content.addView(button, new LinearLayout.LayoutParams(-1, -2));
        button.setOnClickListener(v -> {
            button.setEnabled(false);
            button.setText(de ? "Prüfe Version …" : "Checking version …");
            new Thread(() -> {
                String newer = null;
                String message;
                HttpURLConnection connection = null;
                try {
                    connection = (HttpURLConnection) new URL("https://api.github.com/repos/starbase64/TTN-RideLab/releases/latest").openConnection();
                    connection.setConnectTimeout(8000);
                    connection.setReadTimeout(8000);
                    connection.setRequestProperty("User-Agent", "TTN-RideLab");
                    String tag;
                    try (Scanner input = new Scanner(connection.getInputStream(), "UTF-8")) {
                        tag = new JSONObject(input.useDelimiter("\\A").next()).getString("tag_name");
                    }
                    String installed = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
                    if (compare(tag.replaceFirst("^v", ""), installed) > 0) newer = tag;
                    message = de ? "Du hast die aktuelle Version." : "Your version is up to date.";
                } catch (Exception error) {
                    message = de ? "Updateprüfung fehlgeschlagen. Bitte erneut versuchen." : "Update check failed. Please try again.";
                } finally {
                    if (connection != null) connection.disconnect();
                }
                final String update = newer, status = message;
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    button.setText(label);
                    button.setEnabled(true);
                    if (update == null) {
                        Toast.makeText(activity, status, Toast.LENGTH_LONG).show();
                        return;
                    }
                    new AlertDialog.Builder(activity).setTitle("TTN RideLab " + update)
                        .setMessage(de ? "Eine neue Version ist verfügbar." : "A new version is available.")
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(de ? "Download öffnen" : "Open download", (dialog, which) -> {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/starbase64/TTN-RideLab/releases/tag/" + Uri.encode(update)));
                            try { activity.startActivity(intent); }
                            catch (android.content.ActivityNotFoundException error) {
                                Toast.makeText(activity, de ? "Kein Browser verfügbar." : "No browser available.", Toast.LENGTH_LONG).show();
                            }
                        }).show();
                });
            }).start();
        });
    }

    private static int compare(String a, String b) {
        String[] left = a.split("\\."), right = b.split("\\.");
        for (int i = 0; i < Math.max(left.length, right.length); i++) {
            int x = i < left.length ? Integer.parseInt(left[i]) : 0;
            int y = i < right.length ? Integer.parseInt(right[i]) : 0;
            if (x != y) return Integer.compare(x, y);
        }
        return 0;
    }
}