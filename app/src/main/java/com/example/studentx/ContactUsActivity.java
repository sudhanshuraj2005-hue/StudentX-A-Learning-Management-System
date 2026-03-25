package com.example.studentx;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ContactUsActivity extends AppCompatActivity {

    EditText etName, etEmail, etCollege, etSubject, etMessage;
    Button btnSend;
    DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etCollege = findViewById(R.id.etCollege);
        etSubject = findViewById(R.id.etSubject);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        dbRef = FirebaseDatabase.getInstance().getReference("ContactMessages");

        btnSend.setOnClickListener(v -> saveMessage());
    }

    private void saveMessage() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String college = etCollege.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(subject) || TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = dbRef.push().getKey();
        ContactMessage contactMessage = new ContactMessage(name, email, college, subject, message);

        if (id != null) {
            dbRef.child(id).setValue(contactMessage).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Message sent!", Toast.LENGTH_SHORT).show();
                    etName.setText("");
                    etEmail.setText("");
                    etCollege.setText("");
                    etSubject.setText("");
                    etMessage.setText("");
                } else {
                    Toast.makeText(this, "Failed: " + task.getException(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
