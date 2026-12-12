package com.dreams.letrero;

import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    private static final long CHECK_MS = 1500;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // El teclado y algunos diálogos del sistema vuelven a mostrar las barras y Android no
    // avisa al cerrarse; se revisa periódicamente para volver a pantalla completa.
    private final Runnable keepImmersive = new Runnable() {
        @Override
        public void run() {
            if (barsVisibleWithoutKeyboard()) hideSystemBars();
            handler.postDelayed(this, CHECK_MS);
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        hideSystemBars();
    }

    @Override
    public void onResume() {
        super.onResume();
        hideSystemBars();
        handler.removeCallbacks(keepImmersive);
        handler.postDelayed(keepImmersive, CHECK_MS);
    }

    @Override
    public void onPause() {
        handler.removeCallbacks(keepImmersive);
        super.onPause();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    private boolean barsVisibleWithoutKeyboard() {
        View decor = getWindow().getDecorView();
        WindowInsets raw = decor.getRootWindowInsets();
        if (raw == null) return false;
        WindowInsetsCompat insets = WindowInsetsCompat.toWindowInsetsCompat(raw, decor);
        return insets.isVisible(WindowInsetsCompat.Type.systemBars())
            && !insets.isVisible(WindowInsetsCompat.Type.ime());
    }

    private void hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat c =
            WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        c.hide(WindowInsetsCompat.Type.systemBars());
        c.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }
}
