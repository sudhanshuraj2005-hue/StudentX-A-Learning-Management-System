package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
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

public class SelectDomainActivity extends AppCompatActivity {

    private RecyclerView recyclerDomains;
    private DomainAdapter adapter;
    private List<Domain> domainList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_domain);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.dark_gray));
        }

        recyclerDomains = findViewById(R.id.recyclerDomains);
        recyclerDomains.setLayoutManager(new LinearLayoutManager(this));

        domainList = new ArrayList<>();
        adapter = new DomainAdapter(this, domainList);
        recyclerDomains.setAdapter(adapter);

        fetchDomains();
    }

    private void fetchDomains() {
        FirebaseDatabase.getInstance().getReference("Domains")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        domainList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            Domain domain = data.getValue(Domain.class);
                            domainList.add(domain);
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) { }
                });
    }
}

