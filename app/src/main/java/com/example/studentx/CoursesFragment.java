package com.example.studentx;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CoursesFragment extends Fragment {

    // Featured Courses
    private ViewPager2 featuredCourseViewPager;
    private FeaturedCourseAdapter featuredCourseAdapter;
    private List<FeaturedCourse> featuredCourseList;
    private Handler sliderHandler = new Handler();
    private Runnable sliderRunnable;
    private TextView tvWelcome;


    // Enrolled Courses
    private RecyclerView recyclerEnrolled;
    private EnrollmentAdapter enrollmentAdapter;
    private List<Enrollment> enrollmentList;
    private TextView tvNoEnrollments;

    private String userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_courses, container, false);

        // Explore Button
        Button exploreButton = view.findViewById(R.id.exploreButton);
        exploreButton.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AllSubjectsActivity.class);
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

        // Placeholder text for no enrollments
        tvNoEnrollments = view.findViewById(R.id.tvNoEnrollments);
        tvWelcome = view.findViewById(R.id.tvWelcome);

        // Get current logged-in userId
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return view;
        }

        // Enrolled Courses Setup
        recyclerEnrolled = view.findViewById(R.id.recyclerEnrolledCourses);
        recyclerEnrolled.setLayoutManager(new LinearLayoutManager(getContext()));

        enrollmentList = new ArrayList<>();
        enrollmentAdapter = new EnrollmentAdapter(getContext(), enrollmentList);
        recyclerEnrolled.setAdapter(enrollmentAdapter);

        loadEnrolledCourses();

        // Featured Courses Setup
        featuredCourseViewPager = view.findViewById(R.id.featuredViewPager);
        featuredCourseList = new ArrayList<>();
        featuredCourseAdapter = new FeaturedCourseAdapter(getContext(), featuredCourseList);
        featuredCourseViewPager.setAdapter(featuredCourseAdapter);
        setupViewPagerCarousel();
        loadFeaturedCourses();

        sliderRunnable = () -> {
            int current = featuredCourseViewPager.getCurrentItem();
            if (!featuredCourseList.isEmpty()) {
                int next = (current + 1) % featuredCourseList.size();
                featuredCourseViewPager.setCurrentItem(next, true);
            }
        };

        featuredCourseViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrollStateChanged(int state) {
                if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                    sliderHandler.removeCallbacks(sliderRunnable);
                } else if (state == ViewPager2.SCROLL_STATE_IDLE) {
                    sliderHandler.postDelayed(sliderRunnable, 3000);
                }
            }
        });

        return view;
    }


    private void loadEnrolledCourses() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("enrolled").child(userId);
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                enrollmentList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Enrollment e = ds.getValue(Enrollment.class);
                    if (e != null) enrollmentList.add(e);
                }
                enrollmentAdapter.notifyDataSetChanged();

                // Show placeholder if list is empty
                if (enrollmentList.isEmpty()) {
                    tvNoEnrollments.setVisibility(View.VISIBLE);
                    recyclerEnrolled.setVisibility(View.GONE);
                } else {
                    tvNoEnrollments.setVisibility(View.GONE);
                    recyclerEnrolled.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load enrolled courses", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupViewPagerCarousel() {
        featuredCourseViewPager.setClipToPadding(false);
        featuredCourseViewPager.setClipChildren(false);
        featuredCourseViewPager.setOffscreenPageLimit(3);
        featuredCourseViewPager.getChildAt(0).setOverScrollMode(View.OVER_SCROLL_NEVER);

        CompositePageTransformer transformer = new CompositePageTransformer();
        transformer.addTransformer(new MarginPageTransformer(40));
        transformer.addTransformer((page, position) -> {
            float scale = 0.85f + (1 - Math.abs(position)) * 0.15f;
            page.setScaleY(scale);
            page.setAlpha(0.5f + (1 - Math.abs(position)) * 0.5f);
        });

        featuredCourseViewPager.setPageTransformer(transformer);
    }

    private void loadFeaturedCourses() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("FeaturedCourses");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                featuredCourseList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    FeaturedCourse course = data.getValue(FeaturedCourse.class);
                    if (course != null) featuredCourseList.add(course);
                }
                featuredCourseAdapter.notifyDataSetChanged();
                if (!featuredCourseList.isEmpty()) sliderHandler.postDelayed(sliderRunnable, 3000);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load featured courses", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!featuredCourseList.isEmpty()) sliderHandler.postDelayed(sliderRunnable, 3000);
    }

    @Override
    public void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        sliderHandler.removeCallbacks(sliderRunnable);
    }
}
