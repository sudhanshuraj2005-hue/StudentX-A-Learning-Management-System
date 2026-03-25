package com.example.studentx;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class splash extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DatabaseReference studentRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.white));
        }

        mAuth = FirebaseAuth.getInstance();
        studentRef = FirebaseDatabase.getInstance().getReference("Students");

        new Handler().postDelayed(() -> {

            // 🔍 Internet + slow network + captive portal check
            if (!hasStableInternet()) {
                startActivity(new Intent(splash.this, NoInternetActivity.class));
                finish();
                return;
            }

            // 🔥 Continue app flow
            decideNextScreen();

        }, 800);
    }

    // 📡 REAL INTERNET VALIDATION CHECK
    private boolean hasStableInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        Network network = cm.getActiveNetwork();
        if (network == null) return false;

        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        if (caps == null) return false;

        boolean hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        boolean validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        boolean notCaptive = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL);

        return hasInternet && validated && notCaptive;
    }

    private void decideNextScreen() {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String role = prefs.getString("role", null);

        if (role == null) {
            startActivity(new Intent(splash.this, RoleSelectionActivity.class));
            finish();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            redirectToRoleLogin(role);
            return;
        }

        if (role.equals("student")) {
            String uid = currentUser.getUid();
            studentRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    if (snapshot.exists()) {
                        String name = snapshot.child("name").getValue(String.class);
                        String course = snapshot.child("course").getValue(String.class);

                        if (name != null && !name.isEmpty() &&
                                course != null && !course.isEmpty()) {

                            startActivity(new Intent(splash.this, MainActivity.class));

                        } else {
                            startActivity(new Intent(splash.this, StudentInfoActivity.class));
                        }

                    } else {
                        startActivity(new Intent(splash.this, StudentInfoActivity.class));
                    }

                    finish();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    redirectToRoleLogin(role);
                }
            });
        } else {
            redirectToRoleLogin(role);
        }
    }

    private void redirectToRoleLogin(String role) {
        Intent intent;
        switch (role) {
            case "mentor":
                intent = new Intent(splash.this, MentorLoginActivity.class);
                break;
            case "admin":
                intent = new Intent(splash.this, AdminLoginActivity.class);
                break;
            case "admin_staff":
                intent = new Intent(splash.this, AdminStaffLoginActivity.class);
                break;
            default:
                intent = new Intent(splash.this, LoginActivity.class);
        }
        startActivity(intent);
        finish();
    }
}
