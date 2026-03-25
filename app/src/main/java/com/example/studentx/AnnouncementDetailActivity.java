package com.example.studentx;

import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class AnnouncementDetailActivity extends AppCompatActivity {

    private ImageView imgDetail, ivDownload;
    private TextView txtDetailTitle, txtDetailDate, txtDetailDescription, txtAttachment;
    private LinearLayout llAttachment;
    private MaterialButton btnMarkRead, btnShare, btnCopy;

    private String attachmentUrl = "";
    private String title = "";
    private String description = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcement_details);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Toolbar back button
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Initialize views
        imgDetail = findViewById(R.id.ivAnnouncementImage);
        txtDetailTitle = findViewById(R.id.tvAnnouncementTitle);
        txtDetailDate = findViewById(R.id.tvAnnouncementDate);
        txtDetailDescription = findViewById(R.id.tvAnnouncementDescription);
        txtAttachment = findViewById(R.id.tvAttachmentName);
        llAttachment = findViewById(R.id.llAttachment);
        ivDownload = findViewById(R.id.ivDownload);

        btnShare = findViewById(R.id.btnShare);
        btnCopy = findViewById(R.id.btnCopy);

        // Get data from intent
        title = getIntent().getStringExtra("title");
        description = getIntent().getStringExtra("description");
        String image = getIntent().getStringExtra("image");
        String date = getIntent().getStringExtra("date");
        attachmentUrl = getIntent().getStringExtra("attachment");

        // Set data
        txtDetailTitle.setText(title);
        txtDetailDescription.setText(description);
        txtDetailDate.setText(date != null ? date : "");
        txtAttachment.setText(attachmentUrl != null ? attachmentUrl : "");

        Glide.with(this)
                .load(image)
                .placeholder(R.drawable.ic_profile_placeholder)
                .into(imgDetail);

        // Attachment click
        llAttachment.setOnClickListener(v -> {
            if (attachmentUrl != null && !attachmentUrl.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(attachmentUrl));
                startActivity(intent);
            } else {
                Toast.makeText(this, "No attachment available", Toast.LENGTH_SHORT).show();
            }
        });

        // Download with DownloadManager
        ivDownload.setOnClickListener(v -> {
            if (attachmentUrl != null && !attachmentUrl.isEmpty()) {
                startDownload(attachmentUrl, title);
            } else {
                Toast.makeText(this, "No file to download", Toast.LENGTH_SHORT).show();
            }
        });


        // Share
        btnShare.setOnClickListener(v -> {
            String shareText = title + "\n\n" + description +
                    (attachmentUrl != null && !attachmentUrl.isEmpty() ? ("\n\nAttachment: " + attachmentUrl) : "");
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, title);
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(shareIntent, "Share Announcement"));
        });

        // Copy
        btnCopy.setOnClickListener(v -> {
            String copyText = title + "\n\n" + description +
                    (attachmentUrl != null && !attachmentUrl.isEmpty() ? ("\n\nAttachment: " + attachmentUrl) : "");
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Announcement", copyText);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
        });
    }

    // 🔽 Function to handle file download
    private void startDownload(String url, String fileName) {
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        request.setTitle("Downloading " + fileName);
        request.setDescription("Please wait...");
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);

        // Save file in Downloads folder
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName + "_" + System.currentTimeMillis() + ".pdf");

        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        manager.enqueue(request);

        Toast.makeText(this, "Download started...", Toast.LENGTH_SHORT).show();
    }
}
