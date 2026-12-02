package com.aimdrag.ff;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int OVERLAY_REQ = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnOverlay = findViewById(R.id.btnOverlay);
        Button btnStart = findViewById(R.id.btnStart);
        Button btnStop = findViewById(R.id.btnStop);
        Button btnShizuku = findViewById(R.id.btnShizuku);

        // Xin quyền overlay
        btnOverlay.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(this)) {
                    Intent i = new Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                    startActivityForResult(i, OVERLAY_REQ);
                } else {
                    Toast.makeText(this, "Đã có quyền overlay", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Bật overlay (tâm ngắm)
        btnStart.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Chưa cấp quyền overlay!", Toast.LENGTH_SHORT).show();
                return;
            }
            startService(new Intent(this, OverlayService.class)
                .setAction(OverlayService.ACTION_SHOW));
            Toast.makeText(this, "Đã bật tâm ngắm", Toast.LENGTH_SHORT).show();
            moveTaskToBack(true); // thu nhỏ app để qua game
        });

        // Tắt overlay
        btnStop.setOnClickListener(v -> {
            startService(new Intent(this, OverlayService.class)
                .setAction(OverlayService.ACTION_HIDE));
            Toast.makeText(this, "Đã tắt tâm ngắm", Toast.LENGTH_SHORT).show();
        });

        // Mở Shizuku (nếu cần cấp quyền nâng cao)
        btnShizuku.setOnClickListener(v -> {
            try {
                Intent i = getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
                if (i != null) startActivity(i);
                else Toast.makeText(this, "Chưa cài Shizuku", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Lỗi mở Shizuku", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == OVERLAY_REQ) {
            if (Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Đã cấp quyền overlay", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
