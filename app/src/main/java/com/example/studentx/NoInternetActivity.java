package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class NoInternetActivity extends AppCompatActivity {

    Button retryBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nointernet);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorAccent));
        }

        retryBtn = findViewById(R.id.btnRetry);

        retryBtn.setOnClickListener(v -> {

            if (hasStableInternet()) {
                startActivity(new Intent(NoInternetActivity.this, splash.class));
                finish();
            } else {
                retryBtn.setText("No Internet! Try Again");
            }
        });
    }

    // 📡 REAL-TIME INTERNET VALIDATION (Matches Splash)
    private boolean hasStableInternet() {

        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        Network network = cm.getActiveNetwork();
        if (network == null) return false;

        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        if (caps == null) return false;

        boolean hasInternet =
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);

        boolean validated =
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);

        boolean notCaptive =
                !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL);

        return hasInternet && validated && notCaptive;
    }
}
