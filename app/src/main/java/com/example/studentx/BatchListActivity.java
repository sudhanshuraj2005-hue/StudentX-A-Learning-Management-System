package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;

public class BatchListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Batch> batchList;
    BatchAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batch_list);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        recyclerView = findViewById(R.id.recyclerBatches);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        batchList = new ArrayList<>();
        adapter = new BatchAdapter(this, batchList, batch -> {
            // Open BatchStudentsActivity and pass the batchId
            Intent intent = new Intent(BatchListActivity.this, BatchStudentsActivity.class);
            intent.putExtra("batchId", batch.getBatchId());
            intent.putExtra("batchName", batch.getBatchName()); // Optional, for header
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        fetchBatchesFromFirebase();
    }

    private void fetchBatchesFromFirebase() {
        DatabaseReference batchRef = FirebaseDatabase.getInstance().getReference("Batches");
        batchRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                batchList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Batch batch = ds.getValue(Batch.class);
                    if (batch != null) batchList.add(batch);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Optional: show error message
            }
        });
    }
}
