package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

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

public class DeleteStudentActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DeleteStudentAdapter adapter;
    private ArrayList<Enrolled> enrolledList;
    private ProgressBar progressBar;
    private TextView txtNoData;
    private SearchView searchView;

    private DatabaseReference enrolledRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_student);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        recyclerView = findViewById(R.id.recyclerEnrolledStudents);
        progressBar = findViewById(R.id.progressBar);
        txtNoData = findViewById(R.id.txtNoData);
        searchView = findViewById(R.id.searchStudent);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        enrolledList = new ArrayList<>();
        adapter = new DeleteStudentAdapter(this, enrolledList);
        recyclerView.setAdapter(adapter);

        enrolledRef = FirebaseDatabase.getInstance().getReference("enrolled");
        searchView.setQueryHint("Search by name, email, or course");
        fetchEnrolledStudents();

        // Search functionality
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query.trim());
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText.trim());
                return false;
            }
        });
    }

    private void fetchEnrolledStudents() {
        progressBar.setVisibility(View.VISIBLE);
        txtNoData.setVisibility(View.GONE);

        enrolledRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                enrolledList.clear();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) { // uid
                    for (DataSnapshot courseSnapshot : userSnapshot.getChildren()) { // courseId
                        Enrolled student = courseSnapshot.getValue(Enrolled.class);
                        if (student != null) {
                            enrolledList.add(student);
                        }
                    }
                }
                adapter.setOriginalList(new ArrayList<>(enrolledList)); // for search filtering
                adapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);
                if (enrolledList.isEmpty()) {
                    txtNoData.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                txtNoData.setVisibility(View.VISIBLE);
                txtNoData.setText("Failed to fetch data: " + error.getMessage());
            }
        });
    }
}
