package com.example.studentx;

import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SearchActivity extends AppCompatActivity {

    EditText searchInput;
    ImageView clearSearch;
    RecyclerView searchRecycler;
    TextView noResultText;
    LinearLayout infoTextsLayout;
    ArrayList<SearchItem> searchList;
    SearchItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.dark_gray));
        }

        searchInput = findViewById(R.id.searchInput);
        clearSearch = findViewById(R.id.clearSearch);
        searchRecycler = findViewById(R.id.searchRecycler);
        noResultText = findViewById(R.id.tvNoResults);
        infoTextsLayout = findViewById(R.id.infoTextsLayout);

        searchInput.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

        searchList = new ArrayList<>();
        adapter = new SearchItemAdapter(this, searchList);
        searchRecycler.setLayoutManager(new LinearLayoutManager(this));
        searchRecycler.setAdapter(adapter);

        searchRecycler.setVisibility(View.GONE);
        noResultText.setVisibility(View.GONE);
        infoTextsLayout.setVisibility(View.VISIBLE);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();

                if (query.isEmpty()) {
                    infoTextsLayout.setVisibility(View.VISIBLE);
                    searchRecycler.setVisibility(View.GONE);
                    noResultText.setVisibility(View.GONE);
                    searchList.clear();
                    adapter.notifyDataSetChanged();
                } else {
                    infoTextsLayout.setVisibility(View.GONE);
                    performSearch(query);
                }
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });

        clearSearch.setOnClickListener(v -> searchInput.setText(""));
    }

    private void saveSearchQuery(String query) {
        SharedPreferences prefs = getSharedPreferences("RecentSearches", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Set<String> searches = prefs.getStringSet("search_list", new HashSet<>());
        Set<String> updatedSearches = new HashSet<>(searches);
        updatedSearches.add(query);
        editor.putStringSet("search_list", updatedSearches);
        editor.apply();
    }

    private List<String> getRecentSearches() {
        SharedPreferences prefs = getSharedPreferences("RecentSearches", MODE_PRIVATE);
        Set<String> searches = prefs.getStringSet("search_list", new HashSet<>());
        return new ArrayList<>(searches);
    }

    private void performSearch(String query) {
        DatabaseReference searchRef = FirebaseDatabase.getInstance().getReference("Subject");
        String lowerQuery = query.toLowerCase();

        searchRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                searchList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    SearchItem item = data.getValue(SearchItem.class);
                    if (item != null && item.getTitle() != null) {
                        if (item.getTitle().toLowerCase().contains(lowerQuery)) {
                            searchList.add(item);
                        }
                    }
                }

                adapter.notifyDataSetChanged();

                if (searchList.isEmpty()) {
                    searchRecycler.setVisibility(View.GONE);
                    noResultText.setVisibility(View.VISIBLE);
                } else {
                    searchRecycler.setVisibility(View.VISIBLE);
                    noResultText.setVisibility(View.GONE);
                    saveSearchQuery(query);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }
}
