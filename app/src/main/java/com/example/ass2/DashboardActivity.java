package com.example.ass2;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private ViewPager2 viewPager;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);
        viewPager = findViewById(R.id.viewPager);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Navigation Drawer Toggle Setup
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_dashboard, R.string.nav_dashboard
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // ViewPager2 Setup
        MainPagerAdapter pagerAdapter = new MainPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        // Bottom Navigation Bar Listener Setup
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.bottom_courses) {
                viewPager.setCurrentItem(0, true);
                return true;
            } else if (itemId == R.id.bottom_messages) {
                viewPager.setCurrentItem(1, true);
                return true;
            } else if (itemId == R.id.bottom_reports) {
                viewPager.setCurrentItem(2, true);
                return true;
            }
            return false;
        });

        // Sync ViewPager2 swipe events with Bottom Navigation Selection
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0:
                        bottomNavigation.setSelectedItemId(R.id.bottom_courses);
                        break;
                    case 1:
                        bottomNavigation.setSelectedItemId(R.id.bottom_messages);
                        break;
                    case 2:
                        bottomNavigation.setSelectedItemId(R.id.bottom_reports);
                        break;
                }
            }
        });

        // Handle back press for closing navigation drawer if open
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    // Options Menu Implementation
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_add) {
            viewPager.setCurrentItem(0);
            CoursesFragment coursesFragment = getCoursesFragment();
            if (coursesFragment != null) {
                coursesFragment.showAddCourseDialog();
            } else {
                Toast.makeText(this, "Opening Courses to add course", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (itemId == R.id.action_refresh) {
            refreshCurrentTab();
            Toast.makeText(this, "Data refreshed from SQLite database", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.action_filter) {
            Toast.makeText(this, "Filter feature active (Showing All Courses)", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.action_settings) {
            Toast.makeText(this, "Opening Application Settings", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.action_about) {
            showAboutDialog();
            return true;
        } else if (itemId == R.id.action_logout) {
            performLogout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Navigation Drawer Item Selection Handler
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_dashboard || itemId == R.id.nav_courses) {
            viewPager.setCurrentItem(0);
        } else if (itemId == R.id.nav_messages) {
            viewPager.setCurrentItem(1);
        } else if (itemId == R.id.nav_reports) {
            viewPager.setCurrentItem(2);
        } else if (itemId == R.id.nav_profile) {
            Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
            startActivity(intent);
        } else if (itemId == R.id.nav_settings) {
            Toast.makeText(this, "Opening Settings", Toast.LENGTH_SHORT).show();
        } else if (itemId == R.id.nav_logout) {
            performLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private CoursesFragment getCoursesFragment() {
        return (CoursesFragment) getSupportFragmentManager().findFragmentByTag("f0");
    }

    private void refreshCurrentTab() {
        CoursesFragment coursesFrag = getCoursesFragment();
        if (coursesFrag != null) {
            coursesFrag.loadCourses();
        }
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setIcon(R.drawable.ic_logo)
                .setPositiveButton("OK", null)
                .show();
    }

    private void performLogout() {
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
