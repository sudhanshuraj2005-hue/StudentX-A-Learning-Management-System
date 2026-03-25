package com.example.studentx;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Arrays;
import java.util.List;

public class AdminStaffDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private static final String PREFS_NAME = "UserSession"; // SharedPreferences name

    // ====== ViewPager2 Banner ======
    private ViewPager2 viewPagerBanner;
    private TabLayout tabLayoutBanner;
    private List<Integer> bannerImages;
    private Handler bannerHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_staff_dashboard);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.staff_dash));
        }

        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Staff Dashboard");
        }
        toolbar.setTitleTextColor(getResources().getColor(android.R.color.white));

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view_staff);

        // ===== Set dynamic staff name in drawer header =====
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String staffName = prefs.getString("name", "Staff Name");
        View headerView = navigationView.getHeaderView(0);
        TextView staffNameText = headerView.findViewById(R.id.staffName);
        staffNameText.setText(staffName);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(android.R.color.white));
        if (toolbar.getNavigationIcon() != null) {
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }

        // Navigation drawer item clicks
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_students) {
                startActivity(new Intent(this, ManageStudentsActivity.class));
            } else if (id == R.id.nav_assignments) {
                startActivity(new Intent(this, MentorAssignmentOptionsActivity.class));
            } else if (id == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationHubActivity.class));
            } else if (id == R.id.nav_reports) {
                startActivity(new Intent(this, ManageMentorsActivity.class));
            } else if (id == R.id.nav_live) {
                startActivity(new Intent(this, MentorScheduleOptionsActivity.class));
            } else if (id == R.id.nav_courses) {
                startActivity(new Intent(this, ManageCoursesActivity.class));
            } else if (id == R.id.nav_logout) {
                logoutStaff();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // ====== Initialize ViewPager2 & TabLayout for banners ======
        viewPagerBanner = findViewById(R.id.viewPagerBanner);
        tabLayoutBanner = findViewById(R.id.bannerIndicator);

        // Add 5 static banner images from drawable (same as admin dashboard)
        bannerImages = Arrays.asList(
                R.drawable.screception,
                R.drawable.anshimg,
                R.drawable.receptionait,
                R.drawable.ashish,
                R.drawable.recpt
        );

        BannerAdapter adapter = new BannerAdapter(this, bannerImages);
        viewPagerBanner.setAdapter(adapter);

        // Setup dots indicator
        new TabLayoutMediator(tabLayoutBanner, viewPagerBanner, (tab, position) -> {}).attach();

        // Auto-slide banners every 3 seconds
        startAutoSlide();

        // ===== CardView Clicks =====
        CardView cardStaffManageStudents = findViewById(R.id.cardStaffManageStudents);
        CardView cardStaffAssignments = findViewById(R.id.cardStaffAssignments);
        CardView cardStaffNotifications = findViewById(R.id.cardStaffNotifications);
        CardView cardStaffLiveMeetings = findViewById(R.id.cardStaffLiveMeetings);
        CardView cardManageCourses = findViewById(R.id.cardManageCourses);
        CardView cardManageMentors = findViewById(R.id.cardManageMentors);

        cardStaffManageStudents.setOnClickListener(v -> startActivity(new Intent(this, ManageStudentsActivity.class)));
        cardStaffAssignments.setOnClickListener(v -> startActivity(new Intent(this, MentorAssignmentOptionsActivity.class)));
        cardStaffNotifications.setOnClickListener(v -> startActivity(new Intent(this, NotificationHubActivity.class)));
        cardStaffLiveMeetings.setOnClickListener(v -> startActivity(new Intent(this, MentorScheduleOptionsActivity.class)));
        cardManageCourses.setOnClickListener(v -> startActivity(new Intent(this, ManageCoursesActivity.class)));
        cardManageMentors.setOnClickListener(v -> startActivity(new Intent(this, ManageMentorsActivity.class)));
    }

    // ===== Banner Auto-slide =====
    private void startAutoSlide() {
        bannerHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                int nextItem = (viewPagerBanner.getCurrentItem() + 1) % bannerImages.size();
                viewPagerBanner.setCurrentItem(nextItem, true);
                bannerHandler.postDelayed(this, 3000);
            }
        }, 3000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        bannerHandler.removeCallbacksAndMessages(null); // remove auto-slide callbacks
    }

    private void logoutStaff() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Clear SharedPreferences session
                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                    prefs.edit().clear().apply();

                    // Firebase sign-out (if used)
                    FirebaseAuth.getInstance().signOut();

                    // Redirect to RoleSelectionActivity
                    Intent intent = new Intent(AdminStaffDashboardActivity.this, RoleSelectionActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);

                    Toast.makeText(AdminStaffDashboardActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
