
package com.example.studyplanner;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ScrollView dashboardScroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        findViewById(R.id.cardNotes).setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    NotesActivity.class
            ));
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        dashboardScroll = findViewById(R.id.dashboardScroll);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        if (drawerLayout.isDrawerOpen(
                                GravityCompat.START)) {

                            drawerLayout.closeDrawer(
                                    GravityCompat.START);
                            return;
                        }

                        confirmLogout();
                    }
                }
        );

        // My Tasks
        findViewById(R.id.cardTasks)
                .setOnClickListener(v -> openMyTasks());

        // Study Schedule
        findViewById(R.id.cardSchedule)
                .setOnClickListener(v -> {

                    startActivity(new Intent(
                            this,
                            ScheduleActivity.class
                    ));
                });

        // Progress
        findViewById(R.id.cardProgress)
                .setOnClickListener(v -> {

                    startActivity(new Intent(
                            this,
                            ProgressActivity.class
                    ));
                });

        // Profile
        Button btnProfile = findViewById(R.id.btnProfile);

        btnProfile.setOnClickListener(v -> {

            startActivity(new Intent(
                    this,
                    ProfileActivity.class
            ));
        });

        // Navigation Drawer
        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.navHome) {

                dashboardScroll.smoothScrollTo(0, 0);

            } else if (id == R.id.navTasks) {

                openMyTasks();

            } else if (id == R.id.navProfile) {

                startActivity(new Intent(
                        this,
                        ProfileActivity.class
                ));

            } else if (id == R.id.navCloudSync) {

                startActivity(new Intent(
                        this,
                        CloudSyncActivity.class
                ));

            } else if (id == R.id.navWebPortal) {

                startActivity(new Intent(
                        this,
                        WebViewActivity.class
                ));

            } else if (id == R.id.navAbout) {

                new MaterialAlertDialogBuilder(this)
                        .setTitle("About StudyPlanner")
                        .setMessage(
                                "StudyPlanner helps students organize " +
                                        "their study activities."
                        )
                        .setPositiveButton("OK", null)
                        .show();

            } else if (id == R.id.navLogout) {

                confirmLogout();
            }

            drawerLayout.closeDrawers();

            return true;
        });
    }

    private void confirmLogout() {

        new MaterialAlertDialogBuilder(
                this,
                R.style.ThemeOverlay_StudyPlanner_MaterialAlertDialog_DarkMenu
        )
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    startActivity(new Intent(
                            DashboardActivity.this,
                            LoginActivity.class
                    ));

                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void openMyTasks() {

        startActivity(new Intent(
                DashboardActivity.this,
                MyTasksActivity.class
        ));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menuAbout) {

            new MaterialAlertDialogBuilder(this)
                    .setTitle("About StudyPlanner")
                    .setMessage("Organize your learning activities.")
                    .setPositiveButton("OK", null)
                    .show();

            return true;

        } else if (id == R.id.menuRefresh) {

            Toast.makeText(
                    this,
                    "Dashboard refreshed",
                    Toast.LENGTH_SHORT
            ).show();

            return true;

        } else if (id == R.id.menuLogout) {

            confirmLogout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
