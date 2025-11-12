package com.tajimz.downloader;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.tajimz.downloader.databinding.ActivityMainBinding;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setupEdge();
        setContentView(binding.getRoot());

        binding.btnDownload.setOnClickListener(v->{
            String url = binding.edText.getText().toString();
            downloadFile(this, url, "file."+binding.edType.getText().toString());


        });

    }
    private void setupEdge(){
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener((binding.getRoot()), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void downloadFile(Context context, String fileUrl, String fileName) {
        new Thread(() -> {
            try (InputStream inputStream = new URL(fileUrl).openStream()) {

                ContentValues values = new ContentValues();
                String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, uniqueFileName);

                Uri collection;
                String mimeType;
                String relativePath;

                if (fileName.endsWith(".png") || fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                    mimeType = fileName.endsWith(".png") ? "image/png" : "image/jpeg";
                    collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    relativePath = Environment.DIRECTORY_PICTURES + "/MyApp";
                } else if (fileName.endsWith(".mp4")) {
                    mimeType = "video/mp4";
                    collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                    relativePath = Environment.DIRECTORY_MOVIES + "/MyApp";
                } else if (fileName.endsWith(".mp3")) {
                    mimeType = "audio/mpeg";
                    collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                    relativePath = Environment.DIRECTORY_MUSIC + "/MyApp";
                } else {
                    mimeType = "application/octet-stream";
                    collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
                    relativePath = Environment.DIRECTORY_DOWNLOADS + "/MyApp";
                }

                values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath);

                Uri uri = context.getContentResolver().insert(collection, values);
                if (uri != null) {
                    try (OutputStream outputStream = context.getContentResolver().openOutputStream(uri)) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        while ((bytesRead = inputStream.read(buffer)) != -1) outputStream.write(buffer, 0, bytesRead);
                    }

                    runOnUiThread(() -> Toast.makeText(context, fileName + " saved successfully!", Toast.LENGTH_SHORT).show());
                } else {
                    runOnUiThread(() -> Toast.makeText(context, "Failed to create file", Toast.LENGTH_SHORT).show());
                }

            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(context, "Download failed!", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }




}