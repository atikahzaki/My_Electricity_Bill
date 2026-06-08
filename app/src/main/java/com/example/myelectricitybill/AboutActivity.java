package com.example.myelectricitybill;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        setTitle("About");

        // ── FILL IN YOUR DETAILS BELOW ──
        TextView tvName      = findViewById(R.id.tvName);
        TextView tvStudentId = findViewById(R.id.tvStudentId);
        TextView tvCourse    = findViewById(R.id.tvCourse);
        TextView tvCopyright = findViewById(R.id.tvCopyright);
        TextView tvGithub    = findViewById(R.id.tvGithub);

        tvName.setText("SITI NUR ATIKAH BINTI MOHD ZAKI");
        tvStudentId.setText("2025197525");
        tvCourse.setText("CDCS251 - BACHELOR OF COMPUTER SCIENCE (HONS.) NETCWNTRIC COMPUTING");
        tvCopyright.setText("© 2025 Siti Nur Atikah Mohd Zaki. All rights reserved.");

        // Clickable GitHub URL
        String githubUrl = "https://github.com/yourusername/yourrepo"; // ← change this
        tvGithub.setText("Visit App Website");
        tvGithub.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl));
            startActivity(intent);
        });
    }
}