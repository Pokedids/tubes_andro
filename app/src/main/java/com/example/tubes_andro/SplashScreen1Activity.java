// SplashScreen1Activity.java (HARAP SALIN KODE INI SELURUHNYA)
package com.example.tubes_andro;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashScreen1Activity extends AppCompatActivity {

    private static final int SPLASH_SCREEN_DELAY = 2000; // Penundaan dalam milidetik (2 detik)
    private static final String PREFS_NAME = "MyPrefsFile"; // Nama file SharedPreferences
    private static final String KEY_FIRST_LAUNCH = "isFirstLaunch"; // Kunci untuk flag

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splashscreen1); // Pastikan layout splashscreen1.xml Anda benar

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                boolean isFirstLaunch = prefs.getBoolean(KEY_FIRST_LAUNCH, true); // Defaultnya true jika belum ada

                Intent intent;
                if (isFirstLaunch) {
                    // Ini adalah peluncuran pertama, lanjutkan ke Splash Screen 2
                    intent = new Intent(SplashScreen1Activity.this, SplashScreen2Activity.class);
                    // Setelah ini, set isFirstLaunch menjadi false
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putBoolean(KEY_FIRST_LAUNCH, false);
                    editor.apply();
                } else {
                    // Ini bukan peluncuran pertama, langsung ke MainActivity
                    intent = new Intent(SplashScreen1Activity.this, MainActivity.class);
                }

                startActivity(intent);
                finish();
            }
        }, SPLASH_SCREEN_DELAY);
    }
}