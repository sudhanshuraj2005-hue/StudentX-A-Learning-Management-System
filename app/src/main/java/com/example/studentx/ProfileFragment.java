package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {

    private TextView profileName, profileEmail;
    private Button changePicBtn, editProfileBtn;
    private ShapeableImageView profileImageView;
    private LinearLayout layoutEditProfile, layoutMyAssignments;

    private TextView infoName, infoEmail, infoPhone, infoStudentId, infoCourse, infoInstitution;
    private TextView attendanceTextView, assignmentsAvailableTextView, totalCoursesTextView;

    private DatabaseReference studentRef;
    private FirebaseAuth mAuth;

    private Uri selectedImageUri;
    private final String PREFS_NAME = "ProfilePrefs";
    private final String IMAGE_PATH_KEY = "localProfileImage";

    // NEW FIELD to store the student's Roll Number for attendance lookup
    private String studentRollNumber;

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                            .setTitle("Change Profile Picture")
                            .setMessage("Do you really want to change your profile picture?")
                            .setPositiveButton("Yes", (dialog, which) -> {
                                selectedImageUri = uri;
                                profileImageView.setImageURI(uri);

                                String savedPath = saveImageToInternalStorage(uri);
                                if (!savedPath.isEmpty()) {
                                    SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                                    prefs.edit().putString(IMAGE_PATH_KEY, savedPath).apply();
                                }

                                Toast.makeText(requireContext(), "Profile picture updated successfully!", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("No", (dialog, which) -> {
                                Toast.makeText(requireContext(), "Profile picture change canceled", Toast.LENGTH_SHORT).show();
                            })
                            .show();
                }
            });

    public ProfileFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        LinearLayout layoutEditProfile = view.findViewById(R.id.layoutEditProfile);
        LinearLayout layoutNotifications = view.findViewById(R.id.layoutNotifications);
        LinearLayout layoutMyCourses = view.findViewById(R.id.layoutMyCourses);
        LinearLayout layoutPerformance = view.findViewById(R.id.layoutPerformance );
        LinearLayout layoutProjects = view.findViewById(R.id.layoutProjects);
        layoutMyAssignments = view.findViewById(R.id.layoutMyAssignments);
        LinearLayout joinCode= view.findViewById(R.id.joinCode);
        LinearLayout joinedGroups= view.findViewById(R.id.joinedGroups);

        // Initialize views
        profileName = view.findViewById(R.id.profileName);
        profileEmail = view.findViewById(R.id.profileEmail);
        changePicBtn = view.findViewById(R.id.changePicBtn);
        editProfileBtn = view.findViewById(R.id.editProfileBtn);
        profileImageView = view.findViewById(R.id.profileImageView);

        infoName = view.findViewById(R.id.infoName);
        infoEmail = view.findViewById(R.id.infoEmail);
        infoPhone = view.findViewById(R.id.infoPhone);
        infoStudentId = view.findViewById(R.id.infoStudentId);
        infoCourse = view.findViewById(R.id.infoCourse);
        infoInstitution = view.findViewById(R.id.infoInstitution);

        attendanceTextView = view.findViewById(R.id.attendance);
        assignmentsAvailableTextView = view.findViewById(R.id.assignmentsAvailable);
        totalCoursesTextView = view.findViewById(R.id.totalCourses);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();
        studentRef = FirebaseDatabase.getInstance().getReference("Students");

        // Load saved local image if exists
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedPath = prefs.getString(IMAGE_PATH_KEY, null);
        if (savedPath != null) {
            File f = new File(savedPath);
            if (f.exists()) {
                profileImageView.setImageURI(Uri.fromFile(f));
                selectedImageUri = Uri.fromFile(f);
            }
        }

        // ... (existing click listeners) ...
        layoutEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });

        joinedGroups.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), StudentGroupsActivity.class);
            startActivity(intent);
        });
        joinCode.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), JoinGroupActivity.class);
            startActivity(intent);
        });

        layoutNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), NotificationActivity.class);
            startActivity(intent);
        });
        layoutMyCourses.setOnClickListener(v -> {
            BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottomNavigation);
            bottomNav.setSelectedItemId(R.id.nav_courses);
        });
        layoutMyAssignments.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), StudentAssignmentsActivity.class);
            startActivity(intent);
        });

        layoutPerformance.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), StudentPerformanceActivity.class);
            startActivity(intent);
        });

        layoutProjects.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), StudentProjectsActivity.class);
            startActivity(intent);
        });


        // Listeners
        changePicBtn.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        editProfileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            intent.putExtra("name", infoName.getText().toString());
            intent.putExtra("email", infoEmail.getText().toString());
            intent.putExtra("phone", infoPhone.getText().toString());
            intent.putExtra("course", infoCourse.getText().toString());
            intent.putExtra("institute", infoInstitution.getText().toString());
            startActivity(intent);
        });

        profileImageView.setOnClickListener(v -> {
            String imageUriString = null;

            SharedPreferences currentPrefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String localPath = currentPrefs.getString(IMAGE_PATH_KEY, null);

            if (selectedImageUri != null) {
                imageUriString = selectedImageUri.toString();
            } else if (localPath != null) {
                File file = new File(localPath);
                if (file.exists()) imageUriString = Uri.fromFile(file).toString();
            }

            if (imageUriString == null && user != null && user.getPhotoUrl() != null) {
                imageUriString = user.getPhotoUrl().toString();
            }

            if (imageUriString == null && infoEmail.getText() != null && !infoEmail.getText().toString().isEmpty()) {
                imageUriString = getGravatarUrl(infoEmail.getText().toString());
            }

            if (imageUriString != null) {
                Intent intent = new Intent(requireContext(), FullScreenImageActivity.class);
                intent.putExtra(FullScreenImageActivity.EXTRA_IMAGE_URI, imageUriString);
                startActivity(intent);
            } else {
                Toast.makeText(requireContext(), "No image to display", Toast.LENGTH_SHORT).show();
            }
        });

        // Fetch profile data and then initiate attendance loading using the fetched Roll Number
        if (user != null) {
            fetchStudentData(user.getUid(), user.getEmail(), user.getPhotoUrl(), user.getDisplayName());
        }

        return view;
    }


    private void loadAttendanceCoursesAssignments(String studentLookupId) {
        // studentLookupId is the Roll Number fetched from the Students node.
        DatabaseReference attendanceRef = FirebaseDatabase.getInstance().getReference("Attendance");
        DatabaseReference enrolledRef = FirebaseDatabase.getInstance().getReference("enrolled").child(mAuth.getCurrentUser().getUid()); // Enrolled always uses UID
        DatabaseReference assignmentsRef = FirebaseDatabase.getInstance().getReference("Assignments");

        // --- Attendance Count (Only shows number of Presences)
        attendanceRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalClasses = 0;
                int attendedClasses = 0; // Tracks the number of presences

                // Loop through all course IDs (subIds)
                for (DataSnapshot courseSnap : snapshot.getChildren()) {
                    // Check if the Roll Number exists under this course
                    if (courseSnap.child(studentLookupId).exists()) {
                        DataSnapshot studentSnap = courseSnap.child(studentLookupId);

                        // Loop through all dates/sessions
                        for (DataSnapshot sessionSnap : studentSnap.getChildren()) {
                            Boolean present = sessionSnap.child("present").getValue(Boolean.class);
                            totalClasses++;
                            if (present != null && present) attendedClasses++;
                        }
                    }
                }

                if (totalClasses == 0) {
                    attendanceTextView.setText("N/A");
                } else {
                    // Show the raw count of attended classes
                    attendanceTextView.setText(String.valueOf(attendedClasses));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                attendanceTextView.setText("N/A");
            }
        });

        // --- Total courses (uses Firebase UID)
        enrolledRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalCourses = (int) snapshot.getChildrenCount();
                totalCoursesTextView.setText(String.valueOf(totalCourses));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // --- Assignments available for enrolled courses (uses Firebase UID)
        enrolledRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot enrolledSnapshot) {
                List<String> enrolledCourseIds = new ArrayList<>();
                for (DataSnapshot ds : enrolledSnapshot.getChildren()) {
                    enrolledCourseIds.add(ds.getKey());
                }

                assignmentsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot assignmentsSnapshot) {
                        int availableAssignments = 0;
                        // Assuming AssignmentModel exists
                        for (DataSnapshot assignmentSnap : assignmentsSnapshot.getChildren()) {
                            AssignmentModel assignment = assignmentSnap.getValue(AssignmentModel.class);
                            if (assignment != null && enrolledCourseIds.contains(assignment.getCourseId())) {
                                availableAssignments++;
                            }
                        }
                        assignmentsAvailableTextView.setText(String.valueOf(availableAssignments));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private String saveImageToInternalStorage(Uri uri) {
        // ... (Existing code) ...
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            File file = new File(requireContext().getFilesDir(), "profile_image.jpg");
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
            Toast.makeText(requireContext(), "Failed to save image locally", Toast.LENGTH_SHORT).show();
            return "";
        }
    }

    private void fetchStudentData(String uid, String email, Uri firebasePhotoUrl, String displayName) {
        studentRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // ✅ Check if fragment is still attached
                if (!isAdded() || getView() == null) return;

                if (snapshot.exists()) {
                    StudentInfo student = snapshot.getValue(StudentInfo.class);
                    if (student != null) {

                        // 1. Store the Roll Number for attendance lookup
                        studentRollNumber = student.getStudentId();

                        // 2. Determine which ID to use for attendance lookup
                        String attendanceLookupId;
                        if (studentRollNumber != null && !studentRollNumber.isEmpty()) {
                            attendanceLookupId = studentRollNumber;
                        } else {
                            attendanceLookupId = uid;
                        }

                        // 3. Load attendance with the correct ID
                        loadAttendanceCoursesAssignments(attendanceLookupId);

                        // ... (Existing UI update logic) ...
                        profileName.setText(student.getName() != null ? student.getName() :
                                (displayName != null ? displayName : "No Name"));
                        profileEmail.setText(student.getEmail() != null ? student.getEmail() :
                                (email != null ? email : "No Email"));

                        Context context = getContext();
                        if (context != null) {
                            SharedPreferences prefs1 = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                            String localPath = prefs1.getString(IMAGE_PATH_KEY, null);

                            if (localPath == null) {
                                if (student.getProfileImageUrl() != null && !student.getProfileImageUrl().isEmpty()) {
                                    Glide.with(context).load(student.getProfileImageUrl()).into(profileImageView);
                                } else if (firebasePhotoUrl != null) {
                                    Glide.with(context).load(firebasePhotoUrl).into(profileImageView);
                                } else if (email != null && !email.isEmpty()) {
                                    Glide.with(context).load(getGravatarUrl(email)).into(profileImageView);
                                } else {
                                    profileImageView.setImageResource(R.drawable.ic_profile);
                                }
                            }
                        }

                        infoName.setText(student.getName());
                        infoEmail.setText(student.getEmail());
                        infoPhone.setText(student.getPhone());
                        infoStudentId.setText(student.getStudentId());
                        infoCourse.setText(student.getCourse());
                        infoInstitution.setText(student.getInstitute());
                    }
                } else {
                    if (isAdded())
                        Toast.makeText(getContext(), "Student data not found!", Toast.LENGTH_SHORT).show();
                    // Fallback to UID for attendance if student data is missing
                    loadAttendanceCoursesAssignments(uid);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (isAdded())
                    Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                // Fallback to UID for attendance if fetching data fails
                loadAttendanceCoursesAssignments(uid);
            }
        });
    }

    private String getGravatarUrl(String email) {
        // ... (Existing code) ...
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(email.trim().toLowerCase().getBytes());
            BigInteger bi = new BigInteger(1, hash);
            String hashText = String.format("%032x", bi);
            return "https://www.gravatar.com/avatar/" + hashText + "?d=identicon";
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}