package dev.andersonalarcon.spotiweb;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final String BRAVE = "com.brave.browser";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent player = new Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/"));
        player.setPackage(BRAVE);
        // The Custom Tabs protocol accepts a null session for a standalone launch.
        Bundle options = new Bundle();
        options.putBinder("android.support.customtabs.extra.SESSION", null);
        // Brave controls when the toolbar collapses and restores it on reverse scroll.
        options.putBoolean("android.support.customtabs.extra.ENABLE_URLBAR_HIDING", true);
        options.putInt("android.support.customtabs.extra.TOOLBAR_COLOR", 0xff121212);
        player.putExtras(options);
        try {
            startActivity(player);
            finish();
        } catch (ActivityNotFoundException unavailable) {
            new AlertDialog.Builder(this)
                .setTitle("SpotiWeb necesita Brave")
                .setMessage("Instala o habilita Brave para abrir Spotify Web. Después vuelve a abrir SpotiWeb.")
                .setPositiveButton("Ver en Google Play", (dialog, which) -> openStore())
                .setNegativeButton("Cerrar", (dialog, which) -> finish())
                .setOnCancelListener(dialog -> finish())
                .show();
        }
    }

    private void openStore() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=" + BRAVE)));
        } catch (ActivityNotFoundException unavailable) {
            Toast.makeText(this, "No se pudo abrir Google Play.", Toast.LENGTH_LONG).show();
        }
        finish();
    }
}
