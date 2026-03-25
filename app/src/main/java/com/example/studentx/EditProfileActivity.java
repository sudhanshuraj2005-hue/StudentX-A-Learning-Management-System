package com.example.studentx;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPhone, etCourse, etInstitute;
    private ImageView profileImageView;
    private Button changePicBtn, btnSave;

    private Uri selectedImageUri;
    private final String PREFS_NAME = "ProfilePrefs";
    private final String IMAGE_PATH_KEY = "localProfileImage";

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    profileImageView.setImageURI(uri);

                    // Save locally
                    String savedPath = saveImageToInternalStorage(uri);
                    if (!savedPath.isEmpty()) {
                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        prefs.edit().putString(IMAGE_PATH_KEY, savedPath).apply();
                    }

                    Toast.makeText(this, "Profile picture updated locally!", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Initialize views
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etCourse = findViewById(R.id.etCourse);
        etInstitute = findViewById(R.id.etInstitute);
        profileImageView = findViewById(R.id.profileImageView); // ✅ match your XML ID
        changePicBtn = findViewById(R.id.changePicBtn);
        btnSave = findViewById(R.id.btnSave);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Load previously saved text info
        etName.setText(prefs.getString("name", ""));
        etEmail.setText(prefs.getString("email", ""));
        etPhone.setText(prefs.getString("phone", ""));
        etCourse.setText(prefs.getString("course", ""));
        etInstitute.setText(prefs.getString("institute", ""));

        // Load saved profile image if exists
        String savedPath = prefs.getString(IMAGE_PATH_KEY, null);
        if (savedPath != null) {
            File f = new File(savedPath);
            if (f.exists()) profileImageView.setImageURI(Uri.fromFile(f));
        }

        changePicBtn.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        btnSave.setOnClickListener(v -> {
            // Save info locally
            prefs.edit()
                    .putString("name", etName.getText().toString())
                    .putString("email", etEmail.getText().toString())
                    .putString("phone", etPhone.getText().toString())
                    .putString("course", etCourse.getText().toString())
                    .putString("institute", etInstitute.getText().toString())
                    .apply();

            Toast.makeText(this, "Profile updated locally!", Toast.LENGTH_SHORT).show();

            // Optionally pass updated data back to ProfileFragment
            Intent intent = new Intent();
            intent.putExtra("name", etName.getText().toString());
            intent.putExtra("email", etEmail.getText().toString());
            intent.putExtra("phone", etPhone.getText().toString());
            intent.putExtra("course", etCourse.getText().toString());
            intent.putExtra("institute", etInstitute.getText().toString());
            setResult(RESULT_OK, intent);

            finish();
        });

    }

    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File file = new File(getFilesDir(), "profile_image.jpg");
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buf = new byte[1024];
            int len;
            while ((len = inputStream.read(buf)) > 0) {
                outputStream.write(buf, 0, len);
            }
            outputStream.close();
            inputStream.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save image locally", Toast.LENGTH_SHORT).show();
            return "";
        }
    }
}
