package com.example.studentx;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
// import com.google.firebase.auth.FirebaseAuth; // Uncomment if using Firebase Auth

public class MentorHomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private Toolbar mentorToolbar;
    private LinearLayout btnMyCourses, btnCreateAssignment, btnStudentProgress, btnStudyMaterial, btnNotification, btnSchedule;
    private TextView tvWelcome;

    private String mentorId;
    // Assuming 'Mentor' is a Serializable class you defined elsewhere
    private Mentor mentor;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    // SharedPreferences constants
    private static final String PREFS_NAME = "UserSession";
    private static final String KEY_ROLE = "role";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_NAME = "name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mentor_home);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.mentor_main_color));
        }

        // Get mentor data from Intent or SharedPreferences (Session Check Logic)
        mentorId = getIntent().getStringExtra("mentorId");
        mentor = (Mentor) getIntent().getSerializableExtra("mentorData");

        if (mentor == null) {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            if (prefs.contains(KEY_EMAIL)) {
                String email = prefs.getString(KEY_EMAIL, "");
                String name = prefs.getString(KEY_NAME, "");
                String role = prefs.getString(KEY_ROLE, "");
                // Reconstruct mentor object from session data
                // NOTE: The 'password' argument in the constructor might need adjustment
                mentor = new Mentor(name, role, email, "");
            } else {
                // No session → go to login
                Intent intent = new Intent(this, MentorLoginActivity.class);
                startActivity(intent);
                finish();
                return;
            }
        }

        // Toolbar and Drawer setup
        mentorToolbar = findViewById(R.id.mentorToolbar);
        setSupportActionBar(mentorToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mentor Dashboard");
        }
        mentorToolbar.setTitleTextColor(getResources().getColor(android.R.color.white));

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                mentorToolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Hamburger icon color
        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(android.R.color.white));
        if (mentorToolbar.getNavigationIcon() != null) {
            mentorToolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }

        // Navigation item clicks
        navigationView.setNavigationItemSelectedListener(this);

        // Welcome text
        tvWelcome = findViewById(R.id.tvWelcome);
        if (tvWelcome != null && mentor != null) {
            tvWelcome.setText("Hello, " + mentor.getName() + " 👋");
        }

        // Buttons
        btnMyCourses = findViewById(R.id.btnMyCourses);
        btnCreateAssignment = findViewById(R.id.btnCreateAssignment);
        btnStudentProgress = findViewById(R.id.btnStudentProgress);
        btnSchedule = findViewById(R.id.btnSchedule);
        btnStudyMaterial = findViewById(R.id.btnStudyMaterial);
        btnNotification = findViewById(R.id.btnNotification);


        btnMyCourses.setOnClickListener(v -> {
            Intent intent = new Intent(MentorHomeActivity.this, AllSubjectsActivity.class);
            intent.putExtra("mentorId", mentorId);
            startActivity(intent);
        });

        btnCreateAssignment.setOnClickListener(v -> {
            Intent intent = new Intent(MentorHomeActivity.this, MentorAssignmentOptionsActivity.class);
            intent.putExtra("mentorId", mentorId);
            startActivity(intent);
        });

        btnStudentProgress.setOnClickListener(v -> {
            Intent intent = new Intent(MentorHomeActivity.this, BatchListActivity.class);
            intent.putExtra("mentorId", mentorId);
            startActivity(intent);
        });

        btnSchedule.setOnClickListener(v -> {
            Intent intent = new Intent(MentorHomeActivity.this, MentorScheduleOptionsActivity.class);
            intent.putExtra("mentorId", mentorId);
            startActivity(intent);
        });

        btnStudyMaterial.setOnClickListener(v -> {
            Intent intent = new Intent(MentorHomeActivity.this, MentorDashboardActivity.class);
            intent.putExtra("mentorId", mentorId);
            startActivity(intent);
        });

        btnNotification.setOnClickListener(v -> {
            Intent intent = new Intent(MentorHomeActivity.this, NotificationActivity.class);
            intent.putExtra("mentorId", mentorId);
            startActivity(intent);
        });
    }

    // Navigation drawer actions
    @Override
    public boolean onNavigationItemSelected(@NonNull android.view.MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            // Already on home
            Toast.makeText(this, "Home Selected", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_profile) {
            Intent intent = new Intent(MentorHomeActivity.this, MentorProfileActivity.class);
            intent.putExtra("mentorId", mentorId);
            intent.putExtra("mentorData", mentor);
            startActivity(intent);
        } else if (id == R.id.nav_notifications) {
            startActivity(new Intent(this, MentorViewTasksActivity.class));
        } else if (id == R.id.nav_students) {
            startActivity(new Intent(this, BatchListActivity.class));
        } else if (id == R.id.nav_schedule) {
            startActivity(new Intent(this, StudentGroupsActivity.class));
        }  else if (id == R.id.nav_group) {
            startActivity(new Intent(this, CreateGroupActivity.class));
        }else if (id == R.id.nav_courses) {
            startActivity(new Intent(this, AllSubjectsActivity.class));
        } else if (id == R.id.nav_assignments) {
            startActivity(new Intent(this, MentorAssignmentOptionsActivity.class));
        } else if (id == R.id.nav_logout) {
            // Logout logic called here
            performLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    /**
     * Handles the user logout process.
     * Clears session data and redirects to the role selection/login screen.
     */
    private void performLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Yes", (dialog, which) -> {
                    // 1. Clear SharedPreferences session
                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                    prefs.edit().clear().apply();

                    // 2. 🔥 FIX: Firebase sign-out MUST be executed to clear the user's Firebase token.
                    // This prevents the Student LoginActivity from seeing an active user.
                    try {
                        // You must have 'import com.google.firebase.auth.FirebaseAuth;' at the top
                        FirebaseAuth.getInstance().signOut();
                    } catch (Exception e) {
                        // Handle case where Firebase might not be initialized, but ensure it runs if possible.
                    }

                    // 3. Redirect to RoleSelectionActivity
                    Intent intent = new Intent(MentorHomeActivity.this, RoleSelectionActivity.class);
                    // Flags to clear the back stack so the user cannot press back to return here
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);

                    Toast.makeText(MentorHomeActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            // Optionally, you might want to ask the user if they want to exit the app
            super.onBackPressed();
        }
    }
}