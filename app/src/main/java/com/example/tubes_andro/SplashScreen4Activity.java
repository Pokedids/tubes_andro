package com.example.tubes_andro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SplashScreen4Activity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splashscreen4); // pastikan file XML-nya bernama splashscreen4.xml

        // Inisialisasi tombol "Mulai"
        Button startButton = findViewById(R.id.startButton);

        // Tambahkan OnClickListener ke tombol "Mulai"
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Buat Intent untuk berpindah dari SplashScreen4Activity ke MainActivity
                Intent intent = new Intent(SplashScreen4Activity.this, MainActivity.class);
                startActivity(intent); // Mulai MainActivity
                finish(); // Opsional: tutup SplashScreen4Activity agar tidak bisa kembali ke sini dengan tombol back
            }
        });


    }
}