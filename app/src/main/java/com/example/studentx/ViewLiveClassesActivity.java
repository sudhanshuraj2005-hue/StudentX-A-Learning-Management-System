package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewLiveClassesActivity extends AppCompatActivity {

    private RecyclerView rvLiveClasses;
    private MentorLiveClassAdapter adapter;
    private List<LiveClass> liveClassList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_live_classes);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        rvLiveClasses = findViewById(R.id.rvLiveClasses);
        rvLiveClasses.setLayoutManager(new LinearLayoutManager(this));

        liveClassList = new ArrayList<>();
        adapter = new MentorLiveClassAdapter(this, liveClassList);
        rvLiveClasses.setAdapter(adapter);

        loadLiveClasses();
    }

    private void loadLiveClasses() {
        FirebaseDatabase.getInstance().getReference("LiveClasses")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        liveClassList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            LiveClass liveClass = ds.getValue(LiveClass.class);
                            if (liveClass != null) {
                                liveClass.key = ds.getKey(); // store Firebase key
                                liveClassList.add(liveClass);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ViewLiveClassesActivity.this,
                                "Failed to load classes: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
