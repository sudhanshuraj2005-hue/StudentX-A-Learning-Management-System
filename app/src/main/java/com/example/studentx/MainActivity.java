package com.example.studentx;

import android.Manifest;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.messaging.FirebaseMessaging;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {


    private TextView tvWelcome;
    private TextView tvNoAssignments;

    RecyclerView recyclerSubjects, recyclerRecommendedCourses, recyclerAnnouncements, recyclerOngoingClasses, recyclerLiveClasses, recyclerAssignments;
    SubjectAdapter subjectAdapter;
    RecommendedAdapter courseAdapter;
    AnnouncementAdapter announcementAdapter;
    OngoingClassAdapter ongoingClassAdapter;
    LiveClassAdapter liveClassAdapter;
    AssignmentAdapter assignmentAdapter;

    BottomNavigationView bottomNavigationView;

    ArrayList<SubjectModel> subjectList;
    ArrayList<RecommendedModel> courseList;
    ArrayList<Announcement> announcementList;
    ArrayList<OngoingClassModel> ongoingClassList;
    List<LiveClass> liveClassList;
    ArrayList<AssignmentModel> assignmentList;

    RecyclerView recyclerStudyMaterials;
    List<StudyMaterial> materialList;
    StudyMaterialAdapter materialAdapter;

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar toolbar;

    // --- FRAGMENTS: single instances
    private Fragment coursesFragment;
    private Fragment notificationFragment;
    private Fragment profileFragment;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EditText etSearch = findViewById(R.id.etSearch);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvNoAssignments = findViewById(R.id.tvNoAssignments);

        Intent serviceIntent = new Intent(this, NotificationService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }

        TextView attendanceStatus = findViewById(R.id.attendanceStatus);
        TextView assignmentStatus = findViewById(R.id.assignmentStatus);
        TextView overallPerformance = findViewById(R.id.overallPerformance);
        etSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Students").child(userId);

            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String name = snapshot.child("name").getValue(String.class);
                        if (name != null && !name.isEmpty()) {
                            tvWelcome.setText("Hello, " + name + " 👋");
                        } else {
                            tvWelcome.setText("Hello 👋");
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    tvWelcome.setText("Hello 👋");
                }
            });
        } else {
            tvWelcome.setText("Hello 👋");
        }

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String studentId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            loadPerformance(studentId, attendanceStatus, assignmentStatus, overallPerformance);
        }

        bottomNavigationView = findViewById(R.id.bottomNavigation);
        ImageView ivNotificationBell = findViewById(R.id.ivNotificationBell);
        ivNotificationBell.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NotificationActivity.class);
            startActivity(intent);
        });
        navigationView = findViewById(R.id.navigation_view);
        navigationView.setItemIconTintList(null); // Removes the grey tint

        TextView tvViewAllSubjects = findViewById(R.id.tvViewAllSubjects);

        tvViewAllSubjects.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AllSubjectsActivity.class);
            startActivity(intent);
        });

        // -------------------------
        // Initialize fragment instances once
        // -------------------------
        coursesFragment = new CoursesFragment();
        notificationFragment = new NotificationFragment();
        profileFragment = new ProfileFragment();

        // add fragments to container and hide them initially
        // Note: Home uses scrollView (keeps default visible), so fragments are hidden
        getSupportFragmentManager()
                .beginTransaction()
                .add(R.id.fragment_container, coursesFragment, "COURSES")
                .hide(coursesFragment)
                .commit();

        getSupportFragmentManager()
                .beginTransaction()
                .add(R.id.fragment_container, notificationFragment, "NOTIFICATION")
                .hide(notificationFragment)
                .commit();

        getSupportFragmentManager()
                .beginTransaction()
                .add(R.id.fragment_container, profileFragment, "PROFILE")
                .hide(profileFragment)
                .commit();

        // activeFragment is null while Home (scrollView) is visible
        activeFragment = null;

        // set up bottom navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                // Show the original layout (Home)
                findViewById(R.id.scrollView).setVisibility(View.VISIBLE);
                findViewById(R.id.fragment_container).setVisibility(View.GONE);

                // hide currently active fragment if any
                if (activeFragment != null) {
                    getSupportFragmentManager().beginTransaction().hide(activeFragment).commit();
                    activeFragment = null;
                }
                return true;

            } else {
                // Hide original layout, show fragment container
                findViewById(R.id.scrollView).setVisibility(View.GONE);
                findViewById(R.id.fragment_container).setVisibility(View.VISIBLE);

                Fragment toShow = null;
                if (id == R.id.nav_courses) {
                    toShow = coursesFragment;
                } else if (id == R.id.nav_notifications) {
                    toShow = notificationFragment;
                } else if (id == R.id.nav_profile) {
                    toShow = profileFragment;
                }

                if (toShow != null) {
                    showFragment(toShow);
                }
                return true;
            }
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.primary_translucent));
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != getPackageManager().PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String token = task.getResult();
                        Log.d("FCM_TOKEN", token);
                    }
                });

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);

        toggle.setDrawerIndicatorEnabled(false);
        Drawable customIcon = ContextCompat.getDrawable(this, R.drawable.humberger);
        toggle.setHomeAsUpIndicator(customIcon);
        toggle.setToolbarNavigationClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_settings) {
                Intent intent = new Intent(this, SettingsActivity.class);
                startActivity(intent);
            } else if (itemId == R.id.nav_aboutAIT) {

                Intent intent = new Intent(this, AboutInstituteActivity.class);
                startActivity(intent);
            } else if (itemId == R.id.nav_officialWebsite) {
                Intent intent = new Intent(this, AffiliationsActivity.class);
                startActivity(intent);
            } else if (itemId == R.id.nav_rate_app) {
                // Open website inside app
                String appPackageName = getPackageName(); // your app package name
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("market://details?id=" + appPackageName));
                    startActivity(intent);
                } catch (android.content.ActivityNotFoundException e) {
                    // If Play Store is not installed, open in browser
                    Intent intent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName));
                    startActivity(intent);
                }
            } else if (itemId == R.id.nav_training) {
                // Open website inside app
                Intent intent = new Intent(this, InternshipActivity.class);
                startActivity(intent);

            } else if (itemId == R.id.nav_exam) {
                Intent intent = new Intent(this, SelectDomainActivity.class);
                startActivity(intent);
            } else if (itemId == R.id.nav_share_app) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");

                // Replace with your app link on Google Play
                String shareMessage = "Check out this awesome app: https://play.google.com/store/apps/details?id=" + getPackageName();

                shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                startActivity(Intent.createChooser(shareIntent, "Share App via"));
            } else if (itemId == R.id.nav_help) {
                new AlertDialog.Builder(this)
                        .setTitle("Help & Support Team AIT")
                        .setMessage("Do you want to contact support AIT via email?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            Intent intent = new Intent(Intent.ACTION_SENDTO);
                            intent.setData(Uri.parse("mailto:anshinfotech1@gmail.com"));
                            intent.putExtra(Intent.EXTRA_SUBJECT, "Help & Support Request");
                            intent.putExtra(Intent.EXTRA_TEXT, "Hello, I need help with...");

                            try {
                                startActivity(Intent.createChooser(intent, "Contact Support via"));
                            } catch (android.content.ActivityNotFoundException e) {
                                // fallback to FAQ page
                                Intent webIntent = new Intent(Intent.ACTION_VIEW,
                                        Uri.parse("https://www.example.com/faq"));
                                startActivity(webIntent);
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            } else if (itemId == R.id.nav_logout) {
                new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            // ✅ Clear SharedPreferences
                            getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();
                            getSharedPreferences("StudentPrefs", MODE_PRIVATE).edit().clear().apply();
                            getSharedPreferences("AdminPrefs", MODE_PRIVATE).edit().clear().apply();

                            // ✅ Clear cache
                            try {
                                File cacheDir = getCacheDir();
                                deleteDir(cacheDir);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            // ✅ Clear files
                            try {
                                File filesDir = getFilesDir();
                                deleteDir(filesDir);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            // ✅ Firebase logout
                            FirebaseAuth.getInstance().signOut();

                            // ✅ Redirect to LoginActivity
                            Intent intent = new Intent(MainActivity.this, RoleSelectionActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);

                            Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("No", (dialog, which) -> {
                            dialog.dismiss(); // Close the dialog
                        })
                        .show();
            }

            drawerLayout.closeDrawers();
            return true;
        });

        recyclerSubjects = findViewById(R.id.recyclerSubjects);
        recyclerRecommendedCourses = findViewById(R.id.recyclerRecommendedCourses);
        recyclerAnnouncements = findViewById(R.id.recyclerAnnouncements);
        recyclerOngoingClasses = findViewById(R.id.recyclerOngoingClasses);
        recyclerLiveClasses = findViewById(R.id.recyclerLiveClasses);
        recyclerAssignments = findViewById(R.id.recyclerAssignments);
        recyclerStudyMaterials = findViewById(R.id.recyclerStudyMaterials);

        subjectList = new ArrayList<>();
        courseList = new ArrayList<>();
        announcementList = new ArrayList<>();
        ongoingClassList = new ArrayList<>();
        liveClassList = new ArrayList<>();
        assignmentList = new ArrayList<>();
        materialList = new ArrayList<>();

        subjectAdapter = new SubjectAdapter(this, subjectList);
        courseAdapter = new RecommendedAdapter(this, courseList);
        announcementAdapter = new AnnouncementAdapter(this, announcementList);

        ongoingClassAdapter = new OngoingClassAdapter(this, ongoingClassList);
        liveClassAdapter = new LiveClassAdapter(this, liveClassList);
        List<String> enrolledCourseIds = new ArrayList<>(); // replace with real enrolled courses
        assignmentAdapter = new AssignmentAdapter(this, assignmentList);

        materialAdapter = new StudyMaterialAdapter(this, materialList);

        // Subject RecyclerView setup
        recyclerSubjects.setAdapter(subjectAdapter);

        LinearLayoutManager subjectLayoutManager =
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerSubjects.setLayoutManager(subjectLayoutManager);

        android.os.Handler autoScrollHandler = new android.os.Handler();
        Runnable autoScrollRunnable = new Runnable() {
            int position = 0;

            @Override
            public void run() {
                if (subjectAdapter.getItemCount() > 0) {
                    if (position == subjectAdapter.getItemCount())
                        position = 0; // loop back to start

                    recyclerSubjects.smoothScrollToPosition(position++);
                }
                autoScrollHandler.postDelayed(this, 1600); // every 3 sec
            }
        };
        autoScrollHandler.postDelayed(autoScrollRunnable, 1600);

        // 🔹 Pause/Resume Auto Scroll on User Interaction
        recyclerSubjects.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    // User started swiping → pause immediately
                    autoScrollHandler.removeCallbacks(autoScrollRunnable);
                } else if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    // User stopped scrolling → resume after safe delay
                    autoScrollHandler.removeCallbacks(autoScrollRunnable);
                    autoScrollHandler.postDelayed(autoScrollRunnable, 3000); // 3 sec
                }
            }
        });

        recyclerRecommendedCourses.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerRecommendedCourses.setAdapter(courseAdapter);

        recyclerAnnouncements.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerAnnouncements.setAdapter(announcementAdapter);

        recyclerOngoingClasses.setLayoutManager(new LinearLayoutManager(this));
        recyclerOngoingClasses.setAdapter(ongoingClassAdapter);

        recyclerLiveClasses.setLayoutManager(new LinearLayoutManager(this));
        recyclerLiveClasses.setAdapter(liveClassAdapter);

        recyclerAssignments.setLayoutManager(new LinearLayoutManager(this));
        recyclerAssignments.setAdapter(assignmentAdapter);

        recyclerStudyMaterials.setLayoutManager(new LinearLayoutManager(this));
        recyclerStudyMaterials.setAdapter(materialAdapter);

        loadSubjectsFromFirebase();
        loadCoursesFromFirebase();
        loadAnnouncementsFromFirebase();
        loadOngoingClassesFromFirebase();
        loadLiveClassesFromFirebase();
        loadAssignmentsFromFirebase();
        loadStudyMaterialsFromFirebase();
    }

    /**
     * Show the given fragment and hide the previously active one.
     * If none active, simply show the fragment.
     */
    private void showFragment(Fragment toShow) {
        if (toShow == null) return;

        androidx.fragment.app.FragmentTransaction ft = getSupportFragmentManager().beginTransaction();

        // hide current active if exists and is not the same
        if (activeFragment != null && activeFragment != toShow) {
            ft.hide(activeFragment);
        }

        // show requested fragment
        ft.show(toShow).commit();

        activeFragment = toShow;
    }

    private static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (String child : children) {
                boolean success = deleteDir(new File(dir, child));
                if (!success) {
                    return false;
                }
            }
            return dir.delete();
        } else if (dir != null && dir.isFile()) {
            return dir.delete();
        } else {
            return false;
        }
    }

    private void loadStudyMaterialsFromFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("study_material");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                materialList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    StudyMaterial mat = data.getValue(StudyMaterial.class);
                    if (mat != null) {
                        materialList.add(mat);
                    }
                }
                materialAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "StudyMaterials: " + error.getMessage());
            }
        });
    }

    private void loadSubjectsFromFirebase() {
        FirebaseDatabase.getInstance().getReference("Subject")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        subjectList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            SubjectModel model = data.getValue(SubjectModel.class);
                            if (model != null) {
                                model.setId(data.getKey());
                                subjectList.add(model);
                            }
                        }
                        subjectAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("Firebase", "Subjects: " + error.getMessage());
                    }
                });
    }

    private void loadCoursesFromFirebase() {
        FirebaseDatabase.getInstance().getReference("Courses")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        courseList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            RecommendedModel model = data.getValue(RecommendedModel.class);
                            if (model != null) {
                                model.setCourseId(data.getKey()); // 🔑 capture Firebase key as courseId
                                courseList.add(model);
                            }
                        }
                        courseAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("Firebase", "Courses: " + error.getMessage());
                    }
                });
    }

    private void loadPerformance(String studentId,
                                 TextView attendanceStatus,
                                 TextView assignmentStatus,
                                 TextView overallPerformance) {

        DatabaseReference attendanceRef = FirebaseDatabase.getInstance().getReference("Attendance");
        DatabaseReference enrolledRef = FirebaseDatabase.getInstance().getReference("enrolled").child(studentId);
        DatabaseReference assignmentsRef = FirebaseDatabase.getInstance().getReference("Assignments");

        // --- Attendance
        attendanceRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalClasses = 0, attendedClasses = 0;

                for (DataSnapshot courseSnap : snapshot.getChildren()) {
                    if (courseSnap.child(studentId).exists()) {
                        DataSnapshot studentSnap = courseSnap.child(studentId);
                        for (DataSnapshot sessionSnap : studentSnap.getChildren()) {
                            Boolean present = sessionSnap.child("present").getValue(Boolean.class);
                            totalClasses++;
                            if (present != null && present) attendedClasses++;
                        }
                    }
                }

                attendanceStatus.setText("Attendance: " + attendedClasses + " / " + totalClasses);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                attendanceStatus.setText("Attendance: N/A");
            }
        });

        // --- Assignments
        enrolledRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot enrolledSnapshot) {
                List<String> enrolledCourses = new ArrayList<>();
                for (DataSnapshot ds : enrolledSnapshot.getChildren()) {
                    enrolledCourses.add(ds.getKey());
                }

                assignmentsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot assignmentsSnapshot) {
                        int availableAssignments = 0;
                        for (DataSnapshot assignmentSnap : assignmentsSnapshot.getChildren()) {
                            AssignmentModel assignment = assignmentSnap.getValue(AssignmentModel.class);
                            if (assignment != null && enrolledCourses.contains(assignment.getCourseId())) {
                                availableAssignments++;
                            }
                        }
                        assignmentStatus.setText("Assignments Available: " + availableAssignments);

                        // Simple overall performance calculation (for now based on assignments)
                        String performanceValue = availableAssignments > 0 ? "100%" : "0%";
                        overallPerformance.setText("Total Result: " + performanceValue);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        assignmentStatus.setText("Assignments Available: N/A");
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void loadAnnouncementsFromFirebase() {
        FirebaseDatabase.getInstance().getReference("Announcements")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        announcementList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            Announcement model = data.getValue(Announcement.class);
                            if (model != null) announcementList.add(model);
                        }
                        announcementAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("Firebase", "Announcements: " + error.getMessage());
                    }
                });
    }

    private void loadOngoingClassesFromFirebase() {
        FirebaseDatabase.getInstance().getReference("OngoingClasses")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        ongoingClassList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            OngoingClassModel model = data.getValue(OngoingClassModel.class);
                            if (model != null) ongoingClassList.add(model);
                        }
                        ongoingClassAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("Firebase", "OngoingClasses: " + error.getMessage());
                    }
                });
    }

    private void loadLiveClassesFromFirebase() {
        FirebaseDatabase.getInstance().getReference("LiveClasses")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        liveClassList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            LiveClass model = data.getValue(LiveClass.class);
                            if (model != null && model.isLive) {
                                liveClassList.add(model);
                            }
                        }
                        liveClassAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("Firebase", "LiveClasses: " + error.getMessage());
                    }
                });
    }

    // 🔹 ONLY this method is changed to filter assignments by enrolled courseIds of the logged-in student
    private void loadAssignmentsFromFirebase() {
        String studentId = (FirebaseAuth.getInstance().getCurrentUser() != null)
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : null;

        if (studentId == null) {
            // No logged-in user; keep list empty
            assignmentList.clear();
            assignmentAdapter.notifyDataSetChanged();
            Log.e("Firebase", "Assignments: No logged-in student");
            return;
        }

        DatabaseReference enrolledRef = FirebaseDatabase.getInstance().getReference("enrolled").child(studentId);

        enrolledRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                final List<String> enrolledIds = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    // In your DB, courseId is the key under the student node
                    enrolledIds.add(ds.getKey());
                }

                FirebaseDatabase.getInstance().getReference("Assignments")
                        .addValueEventListener(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                assignmentList.clear();
                                for (DataSnapshot data : snapshot.getChildren()) {
                                    AssignmentModel model = data.getValue(AssignmentModel.class);
                                    if (model != null && enrolledIds.contains(model.getCourseId())) {
                                        assignmentList.add(model);
                                    }
                                }
                                assignmentAdapter.notifyDataSetChanged();

                                DatabaseReference enrolledRef = FirebaseDatabase.getInstance().getReference("enrolled").child(studentId);

                                enrolledRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        final List<String> enrolledIds = new ArrayList<>();
                                        for (DataSnapshot ds : snapshot.getChildren()) {
                                            // courseId is the key under the student node
                                            enrolledIds.add(ds.getKey());
                                        }

                                        FirebaseDatabase.getInstance().getReference("Assignments")
                                                .addValueEventListener(new ValueEventListener() {
                                                    @Override
                                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                                        assignmentList.clear();
                                                        for (DataSnapshot data : snapshot.getChildren()) {
                                                            AssignmentModel model = data.getValue(AssignmentModel.class);
                                                            if (model != null && enrolledIds.contains(model.getCourseId())) {
                                                                assignmentList.add(model);
                                                            }
                                                        }
                                                        assignmentAdapter.notifyDataSetChanged();

                                                        // Show "No Assignments" if list is empty
                                                        if (assignmentList.isEmpty()) {
                                                            tvNoAssignments.setVisibility(View.VISIBLE);
                                                            recyclerAssignments.setVisibility(View.GONE);
                                                        } else {
                                                            tvNoAssignments.setVisibility(View.GONE);
                                                            recyclerAssignments.setVisibility(View.VISIBLE);
                                                        }
                                                    }

                                                    @Override
                                                    public void onCancelled(@NonNull DatabaseError error) {
                                                        Log.e("Firebase", "Assignments: " + error.getMessage());
                                                    }
                                                });
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        Log.e("Firebase", "Enrolled: " + error.getMessage());
                                    }
                                });

                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Log.e("Firebase", "Assignments: " + error.getMessage());
                            }
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Enrolled: " + error.getMessage());
            }

        });
    }

    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }


}
