package com.example.studentx;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

public class NetworkUtil {

    /**
     * BASIC CHECK
     * → Checks if device is connected to any network having INTERNET capability
     */
    public static boolean isConnected(Context context) {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        Network network = cm.getActiveNetwork();
        if (network == null) return false;

        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }


    /**
     * REAL INTERNET CHECK
     * → Confirms internet is actually working (validated by Google)
     * → Detects:
     *      ✓ WiFi without internet
     *      ✓ Mobile data with no access
     *      ✓ Captive portal sign-in required
     */
    public static boolean hasRealInternet(Context context) {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        Network network = cm.getActiveNetwork();
        if (network == null) return false;

        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        if (caps == null) return false;

        // Must be validated & working
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }


    /**
     * SLOW INTERNET CHECK
     * → Detects congested or metered (slow) networks
     */
    public static boolean isConnectionSlow(Context context) {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return true;

        Network network = cm.getActiveNetwork();
        if (network == null) return true;

        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        if (caps == null) return true;

        // GOOD speed if NOT congested / NOT metered / satisfactory bandwidth
        boolean goodSpeed =
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_CONGESTED) ||
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) ||
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED);

        return !goodSpeed;  // TRUE means slow internet
    }
}
