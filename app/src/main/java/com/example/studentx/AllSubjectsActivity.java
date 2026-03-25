package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AllSubjectsActivity extends AppCompatActivity {

    private RecyclerView recyclerAllSubjects;
    private SubjectCourseAdapter adapter;
    private List<SubjectCourse> subjectList;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_subjects);

        // Status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.dark_gray));
        }

        // Internet Handling Before Everything
        if (!NetworkUtil.isConnected(this)) {
            showSnackbar("No Internet");
        } else if (!NetworkUtil.hasRealInternet(this)) {
            showSnackbar("Internet not working properly");
        } else if (NetworkUtil.isConnectionSlow(this)) {
            showSnackbar("Slow Internet Connection");
        }

        TextView internetBanner = findViewById(R.id.internetBanner);
        internetBanner.setVisibility(!NetworkUtil.isConnected(this) ? View.VISIBLE : View.GONE);

        // Toolbar
        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        topAppBar.setNavigationOnClickListener(v -> finish());

        // RecyclerView
        recyclerAllSubjects = findViewById(R.id.recyclerAllSubjects);
        recyclerAllSubjects.setLayoutManager(new LinearLayoutManager(this));

        subjectList = new ArrayList<>();
        adapter = new SubjectCourseAdapter(this, subjectList);
        recyclerAllSubjects.setAdapter(adapter);

        // Firebase
        databaseReference = FirebaseDatabase.getInstance().getReference("Subject");

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                subjectList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    SubjectCourse course = dataSnapshot.getValue(SubjectCourse.class);
                    if (course != null) subjectList.add(course);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showSnackbar("Failed to load data");
            }
        });
    }


    // ---------------------------------------------------------
    //  GLOBAL SNACKBAR METHOD (OUTSIDE onCreate) ✔️
    // ---------------------------------------------------------
    private void showSnackbar(String message) {
        Snackbar.make(findViewById(android.R.id.content),
                        message,
                        Snackbar.LENGTH_INDEFINITE)
                .setAction("Retry", v -> recreate())
                .setBackgroundTint(0xFFD32F2F)
                .setTextColor(0xFFFFFFFF)
                .setActionTextColor(0xFFFFEB3B)
                .show();
    }
}
