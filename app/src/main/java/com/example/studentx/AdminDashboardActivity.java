package com.example.studentx;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity implements View.OnClickListener {

    private MaterialToolbar topAppBar;
    private ImageView onboardingImage;

    private CardView cardManageStudents, cardManageMentors, cardManageAdmins,
            cardManageCourses, cardManageAssignments, cardManageStaff,
            cardManageNotifications, cardViewReports;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle toggle;

    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private List<Integer> bannerImages;
    private Handler bannerHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Status bar color
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.admin_top));
        }

        // Initialize Toolbar
        topAppBar = findViewById(R.id.topAppBar);
        topAppBar.setTitle("Admin Dashboard");
        topAppBar.setTitleTextColor(getResources().getColor(android.R.color.white));

        // Initialize Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        topAppBar.setNavigationIcon(R.drawable.ic_library);
        topAppBar.setNavigationIconTint(getResources().getColor(android.R.color.white));

        toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                topAppBar,
                R.string.drawer_open,
                R.string.drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(android.R.color.white));

        // Dynamic drawer username
        View headerView = navigationView.getHeaderView(0);
        TextView drawerUserName = headerView.findViewById(R.id.textViewUserName);
        SharedPreferences prefs = getSharedPreferences("AdminPrefs", MODE_PRIVATE);
        String userName = prefs.getString("userName", "AIT Admin");
        drawerUserName.setText(userName);

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, UnassignedStudentsActivity.class));
            } else if (id == R.id.nav_manage_mentors) {
                startActivity(new Intent(this, BatchListActivity.class));
            } else if (id == R.id.nav_manage_admins) {
                startActivity(new Intent(this, CreateBatchActivity.class));
            } else if (id == R.id.nav_manage_staff) {
                startActivity(new Intent(this, ManageStaffActivity.class));
            } else if (id == R.id.nav_manage_studnets) {
                startActivity(new Intent(this, ManageStudentsActivity.class));
            } else if (id == R.id.nav_manage_courses) {
                startActivity(new Intent(this, ManageCoursesActivity.class));
            } else if (id == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationHubActivity.class));
            } else if (id == R.id.nav_live_meetings) {
                startActivity(new Intent(this, MentorScheduleOptionsActivity.class));
            } else if (id == R.id.nav_logout) {
                showLogoutDialog();
            } else {
                Toast.makeText(AdminDashboardActivity.this, item.getTitle() + " clicked", Toast.LENGTH_SHORT).show();
            }
            drawerLayout.closeDrawers();
            return true;
        });

        // Initialize ViewPager2 & TabLayout for banners
        viewPager = findViewById(R.id.viewPagerBanner);
        tabLayout = findViewById(R.id.bannerIndicator);

        // Add 5 static banner images from drawable
        bannerImages = Arrays.asList(
                R.drawable.ashish,
                R.drawable.anshimg,
                R.drawable.dashboard,
                R.drawable.meneee,
                R.drawable.seminarimg
        );

        BannerAdapter adapter = new BannerAdapter(this, bannerImages);
        viewPager.setAdapter(adapter);

        // Setup dots indicator
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {}).attach();

        // Auto-slide banners every 3 seconds
        startAutoSlide();

        // Initialize cards
        cardManageStudents = findViewById(R.id.cardManageStudents);
        cardManageMentors = findViewById(R.id.cardManageMentors);
        cardManageAdmins = findViewById(R.id.cardManageAdmins);
        cardManageCourses = findViewById(R.id.cardManageCourses);
        cardManageAssignments = findViewById(R.id.cardManageAssignments);
        cardManageStaff = findViewById(R.id.cardManageStaff);
        cardManageNotifications = findViewById(R.id.cardManageNotifications);
        cardViewReports = findViewById(R.id.cardViewReports);

        // Set click listeners
        cardManageStudents.setOnClickListener(this);
        cardManageMentors.setOnClickListener(this);
        cardManageAdmins.setOnClickListener(this);
        cardManageCourses.setOnClickListener(this);
        cardManageAssignments.setOnClickListener(this);
        cardManageStaff.setOnClickListener(this);
        cardManageNotifications.setOnClickListener(this);
        cardViewReports.setOnClickListener(this);
    }

    private void startAutoSlide() {
        bannerHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                int nextItem = (viewPager.getCurrentItem() + 1) % bannerImages.size();
                viewPager.setCurrentItem(nextItem, true);
                bannerHandler.postDelayed(this, 3000);
            }
        }, 3000);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.cardManageStudents) startActivity(new Intent(this, ManageStudentsActivity.class));
        else if (id == R.id.cardManageMentors) startActivity(new Intent(this, ManageMentorsActivity.class));
        else if (id == R.id.cardManageAdmins) startActivity(new Intent(this, ManageAdminOptionsActivity.class));
        else if (id == R.id.cardManageCourses) startActivity(new Intent(this, ManageCoursesActivity.class));
        else if (id == R.id.cardManageAssignments) startActivity(new Intent(this, MentorAssignmentOptionsActivity.class));
        else if (id == R.id.cardManageStaff) startActivity(new Intent(this, ManageStaffActivity.class));
        else if (id == R.id.cardManageNotifications) startActivity(new Intent(this, NotificationHubActivity.class));
        else if (id == R.id.cardViewReports) startActivity(new Intent(this, MentorScheduleOptionsActivity.class));
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Yes", (dialog, which) -> logoutAdmin())
                .setNegativeButton("No", null)
                .show();
    }

    private void logoutAdmin() {
        SharedPreferences prefs = getSharedPreferences("AdminPrefs", MODE_PRIVATE);
        prefs.edit().clear().apply();
        getSharedPreferences("StudentPrefs", MODE_PRIVATE).edit().clear().apply();
        getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();

        try {
            deleteDir(getCacheDir());
            deleteDir(getFilesDir());
        } catch (Exception e) {
            e.printStackTrace();
        }

        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(AdminDashboardActivity.this, RoleSelectionActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    private static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (String child : children) {
                if (!deleteDir(new File(dir, child))) return false;
            }
            return dir.delete();
        } else if (dir != null && dir.isFile()) {
            return dir.delete();
        }
        return false;
    }
}
