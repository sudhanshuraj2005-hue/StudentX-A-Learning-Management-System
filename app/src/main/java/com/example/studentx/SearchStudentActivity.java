package com.example.studentx;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SearchStudentActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MentorProgressAdapter adapter;
    private List<Enrollment> enrollmentList, filteredList;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_student);

        searchView = findViewById(R.id.searchView);
        recyclerView = findViewById(R.id.recyclerSearchStudents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        enrollmentList = new ArrayList<>();
        filteredList = new ArrayList<>();

        adapter = new MentorProgressAdapter(this, filteredList);
        recyclerView.setAdapter(adapter);

        loadEnrollments();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

        searchView.setIconified(false);
        searchView.requestFocus();
        searchView.postDelayed(() -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(searchView, InputMethodManager.SHOW_IMPLICIT);
            }
        }, 200);
    }

    private void loadEnrollments() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("enrolled");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                enrollmentList.clear();

                for (DataSnapshot studentSnap : snapshot.getChildren()) {
                    for (DataSnapshot courseSnap : studentSnap.getChildren()) {
                        try {
                            Enrollment enrollment = courseSnap.getValue(Enrollment.class);
                            if (enrollment != null) {
                                enrollmentList.add(enrollment);
                            }
                        } catch (Exception e) {
                            Log.e("SEARCH", "Skipping invalid node: " + courseSnap.getKey(), e);
                        }
                    }
                }

                filteredList.clear();
                filteredList.addAll(enrollmentList);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("SEARCH", "Failed to load enrollments: " + error.getMessage());
            }
        });
    }

    private void filter(String text) {
        filteredList.clear();
        for (Enrollment e : enrollmentList) {
            if ((e.getStudentName() != null && e.getStudentName().toLowerCase().contains(text.toLowerCase())) ||
                    (e.getStudentRoll() != null && e.getStudentRoll().toLowerCase().contains(text.toLowerCase())) ||
                    (e.getCourseTitle() != null && e.getCourseTitle().toLowerCase().contains(text.toLowerCase()))) {
                filteredList.add(e);
            }
        }
        adapter.notifyDataSetChanged();
    }
}
