package com.example.studyplanner;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import androidx.appcompat.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MyTasksActivity extends AppCompatActivity {

    private TaskDatabaseHelper databaseHelper;

    private ArrayList<Task> allTasks;
    private ArrayList<Task> visibleTasks;

    private TaskAdapter taskAdapter;

    private ListView listViewTasks;
    private TabLayout tabLayoutTasks;

    private int selectedTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tasks);

        databaseHelper = new TaskDatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbarTasks);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        allTasks = new ArrayList<>();
        visibleTasks = new ArrayList<>();

        listViewTasks = findViewById(R.id.listViewTasks);
        tabLayoutTasks = findViewById(R.id.tabLayoutTasks);

        Button btnAddTask = findViewById(R.id.btnAddTask);

        taskAdapter = new TaskAdapter(this, visibleTasks);
        taskAdapter.setOnTaskMenuClickListener((anchor, task) -> showTaskOptionsMenu(anchor, task));
        listViewTasks.setAdapter(taskAdapter);

        listViewTasks.setOnItemClickListener((parent, view, position, id) -> {
            Task task = visibleTasks.get(position);
            showTaskDetails(task);
        });

        registerForContextMenu(listViewTasks);

        tabLayoutTasks.addTab(
                tabLayoutTasks.newTab().setText("All Tasks")
        );

        tabLayoutTasks.addTab(
                tabLayoutTasks.newTab().setText("Pending")
        );

        tabLayoutTasks.addTab(
                tabLayoutTasks.newTab().setText("Completed")
        );

        tabLayoutTasks.addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {

                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        selectedTab = tab.getPosition();
                        filterTasks();
                    }

                    @Override
                    public void onTabUnselected(TabLayout.Tab tab) {
                    }

                    @Override
                    public void onTabReselected(TabLayout.Tab tab) {
                    }
                }
        );

        insertSampleTasks();
        loadTasks();

        btnAddTask.setOnClickListener(v -> showAddTaskDialog());
    }

    private void insertSampleTasks() {

        if (databaseHelper.getAllTasks().isEmpty()) {

            databaseHelper.insertTask(new Task(
                    "Complete Assignment 3",
                    "Android Development",
                    "15 December 2026",
                    false
            ));

            databaseHelper.insertTask(new Task(
                    "Prepare Database Lecture",
                    "DBMS",
                    "12 December 2026",
                    true
            ));

            databaseHelper.insertTask(new Task(
                    "Practice Java Programming",
                    "Programming",
                    "18 December 2026",
                    false
            ));

            databaseHelper.insertTask(new Task(
                    "Study Operating Systems",
                    "Operating Systems",
                    "20 December 2026",
                    false
            ));
        }
    }

    private void loadTasks() {

        allTasks.clear();
        allTasks.addAll(databaseHelper.getAllTasks());

        filterTasks();
    }

    private void filterTasks() {

        visibleTasks.clear();

        for (Task task : allTasks) {

            if (selectedTab == 0) {
                visibleTasks.add(task);

            } else if (selectedTab == 1 && !task.isCompleted()) {
                visibleTasks.add(task);

            } else if (selectedTab == 2 && task.isCompleted()) {
                visibleTasks.add(task);
            }
        }

        taskAdapter.notifyDataSetChanged();
    }

    private void showAddTaskDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 *
                getResources().getDisplayMetrics().density);
        int fieldSpacing = (int) (12 *
                getResources().getDisplayMetrics().density);

        layout.setPadding(padding, padding, padding, padding / 2);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Enter task title");
        etTitle.setSingleLine(true);
        styleDialogInput(etTitle);

        EditText etSubject = new EditText(this);
        etSubject.setHint("Enter subject");
        etSubject.setSingleLine(true);
        styleDialogInput(etSubject);

        EditText etDueDate = new EditText(this);
        etDueDate.setHint("Select due date");
        etDueDate.setFocusable(false);
        etDueDate.setClickable(true);
        styleDialogInput(etDueDate);

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = fieldSpacing;

        LinearLayout.LayoutParams subjectParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        subjectParams.bottomMargin = fieldSpacing;

        layout.addView(etTitle, titleParams);
        layout.addView(etSubject, subjectParams);
        layout.addView(etDueDate);

        etDueDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            new DatePickerDialog(
                    this,
                    R.style.ThemeOverlay_StudyPlanner_PickerDialog,
                    (picker, year, month, day) -> {

                        String date = String.format(
                                Locale.getDefault(),
                                "%02d/%02d/%04d",
                                day,
                                month + 1,
                                year
                        );

                        etDueDate.setText(date);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Add New Task")
                .setView(layout)
                .setPositiveButton("Save Task", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String title = etTitle.getText()
                                .toString().trim();

                        String subject = etSubject.getText()
                                .toString().trim();

                        String date = etDueDate.getText()
                                .toString().trim();

                        if (title.isEmpty()) {
                            etTitle.setError("Enter task title");
                            return;
                        }

                        if (subject.isEmpty()) {
                            etSubject.setError("Enter subject");
                            return;
                        }

                        if (date.isEmpty()) {
                            etDueDate.setError("Select due date");
                            return;
                        }

                        Task task = new Task(
                                title,
                                subject,
                                date,
                                false
                        );

                        boolean inserted =
                                databaseHelper.insertTask(task);

                        if (inserted) {

                            tabLayoutTasks.selectTab(
                                    tabLayoutTasks.getTabAt(0)
                            );

                            loadTasks();

                            Toast.makeText(
                                    this,
                                    "Task added successfully",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Unable to save task",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menuRefresh) {

            loadTasks();
            return true;

        } else if (id == R.id.menuAbout) {

            new MaterialAlertDialogBuilder(this)
                    .setTitle("About StudyPlanner")
                    .setMessage("Manage your study tasks with StudyPlanner.")
                    .setPositiveButton("OK", null)
                    .show();

            return true;

        } else if (id == R.id.menuLogout) {

            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.listViewTasks) {
            getMenuInflater().inflate(R.menu.context_menu_task, menu);
            menu.setHeaderTitle("Task Options");
            AdapterView.AdapterContextMenuInfo info =
                    (AdapterView.AdapterContextMenuInfo) menuInfo;
            Task task = visibleTasks.get(info.position);
            MenuItem toggleItem = menu.findItem(R.id.context_toggle_status);
            toggleItem.setTitle(task.isCompleted() ? "Mark as Pending" : "Mark as Completed");
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null) {
            return super.onContextItemSelected(item);
        }

        Task task = visibleTasks.get(info.position);
        int id = item.getItemId();

        if (id == R.id.context_toggle_status) {
            boolean newStatus = !task.isCompleted();
            boolean updated = databaseHelper.updateTaskStatus(task.getId(), newStatus);
            if (updated) {
                loadTasks();
                Toast.makeText(this, "Task status updated", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.context_delete) {
            confirmDeleteTask(task);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void showTaskOptionsMenu(View anchor, Task task) {

        android.view.ContextThemeWrapper popupContext =
                new android.view.ContextThemeWrapper(this, R.style.ThemeOverlay_StudyPlanner_PopupMenu);
        PopupMenu popup = new PopupMenu(popupContext, anchor, android.view.Gravity.END);
        popup.getMenu().add("View Details");
        popup.getMenu().add(
                task.isCompleted() ? "Mark as Pending" : "Mark as Completed"
        );
        popup.getMenu().add("Edit Task");
        popup.getMenu().add("Delete Task");

        popup.setOnMenuItemClickListener(item -> {

            String selected = item.getTitle().toString();

            if ("View Details".equals(selected)) {
                showTaskDetails(task);
            } else if ("Edit Task".equals(selected)) {
                showEditTaskDialog(task);
            } else if ("Delete Task".equals(selected)) {
                confirmDeleteTask(task);
            } else {

                boolean newStatus = !task.isCompleted();

                boolean updated =
                        databaseHelper.updateTaskStatus(
                                task.getId(),
                                newStatus
                        );

                if (updated) {
                    loadTasks();

                    Toast.makeText(
                            this,
                            "Task status updated",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            return true;
        });

        popup.show();
    }

    private void showTaskDetails(Task task) {

        String status = task.isCompleted() ? "Completed" : "Pending";

        new MaterialAlertDialogBuilder(this)
                .setTitle(task.getTitle())
                .setMessage(
                        "Subject: " + task.getSubject()
                                + "\nDue Date: " + task.getDueDate()
                                + "\nStatus: " + status
                )
                .setPositiveButton("OK", null)
                .show();
    }

    private void showEditTaskDialog(Task task) {

        EditText input = new EditText(this);
        input.setText(task.getTitle());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Task")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {

                    String title = input.getText()
                            .toString().trim();

                    if (title.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Task title cannot be empty",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    task.setTitle(title);

                    if (databaseHelper.updateTask(task)) {
                        loadTasks();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void styleDialogInput(EditText editText) {
        int horizontal = (int) (14 * getResources().getDisplayMetrics().density);
        int vertical = (int) (12 * getResources().getDisplayMetrics().density);
        editText.setBackgroundResource(R.drawable.input_background);
        editText.setPadding(horizontal, vertical, horizontal, vertical);
        editText.setTextColor(getColor(R.color.text_primary));
        editText.setHintTextColor(getColor(R.color.text_secondary));
        editText.setTextSize(15);
    }

    private void confirmDeleteTask(Task task) {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    if (databaseHelper.deleteTask(task.getId())) {
                        loadTasks();

                        Toast.makeText(
                                this,
                                "Task deleted",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
