package com.example.studyplanner;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleActivity extends AppCompatActivity {

    private ScheduleDatabaseHelper databaseHelper;

    private ArrayList<StudySession> sessions;

    private SessionAdapter adapter;

    private ListView listViewSessions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        Toolbar toolbar = findViewById(R.id.toolbarSchedule);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        databaseHelper = new ScheduleDatabaseHelper(this);

        listViewSessions = findViewById(R.id.listViewSessions);

        Button btnAddSession = findViewById(R.id.btnAddSession);

        sessions = new ArrayList<>();

        adapter = new SessionAdapter(this, sessions);
        adapter.setOnSessionMenuClickListener((anchor, session) -> showSessionOptions(anchor, session));

        listViewSessions.setAdapter(adapter);

        loadSessions();

        btnAddSession.setOnClickListener(v ->
                showSessionDialog(null)
        );

        listViewSessions.setOnItemClickListener((parent, view, position, id) -> {
            StudySession session = sessions.get(position);
            showSessionDetails(session);
        });

        registerForContextMenu(listViewSessions);
    }

    // Load Sessions From SQLite
    private void loadSessions() {

        sessions.clear();

        sessions.addAll(databaseHelper.getAllSessions());

        adapter.notifyDataSetChanged();
    }

    // Add or Edit Session Dialog
    private void showSessionDialog(StudySession existingSession) {

        boolean isEditing = existingSession != null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 *
                getResources().getDisplayMetrics().density);
        int fieldSpacing = (int) (12 *
                getResources().getDisplayMetrics().density);

        layout.setPadding(padding, padding, padding, padding / 2);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Session title");
        etTitle.setSingleLine(true);
        styleDialogInput(etTitle);

        EditText etSubject = new EditText(this);
        etSubject.setHint("Subject");
        etSubject.setSingleLine(true);
        styleDialogInput(etSubject);

        EditText etDate = new EditText(this);
        etDate.setHint("Select date");
        etDate.setFocusable(false);
        etDate.setClickable(true);
        styleDialogInput(etDate);

        EditText etTime = new EditText(this);
        etTime.setHint("Select time");
        etTime.setFocusable(false);
        etTime.setClickable(true);
        styleDialogInput(etTime);

        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p1.bottomMargin = fieldSpacing;
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p2.bottomMargin = fieldSpacing;
        LinearLayout.LayoutParams p3 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p3.bottomMargin = fieldSpacing;

        layout.addView(etTitle, p1);
        layout.addView(etSubject, p2);
        layout.addView(etDate, p3);
        layout.addView(etTime);

        if (isEditing) {

            etTitle.setText(existingSession.getTitle());
            etSubject.setText(existingSession.getSubject());
            etDate.setText(existingSession.getDate());
            etTime.setText(existingSession.getTime());
        }

        // Date Picker
        etDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePicker = new DatePickerDialog(
                    this,
                    R.style.ThemeOverlay_StudyPlanner_PickerDialog,
                    (picker, year, month, day) -> {

                        String date = String.format(
                                Locale.getDefault(),
                                "%04d-%02d-%02d",
                                year,
                                month + 1,
                                day
                        );

                        etDate.setText(date);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            datePicker.getDatePicker().setMinDate(
                    System.currentTimeMillis() - 1000
            );

            datePicker.show();
        });

        // Time Picker
        etTime.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            TimePickerDialog timePicker = new TimePickerDialog(
                    this,
                    R.style.ThemeOverlay_StudyPlanner_PickerDialog,
                    (picker, hour, minute) -> {

                        String time = String.format(
                                Locale.getDefault(),
                                "%02d:%02d",
                                hour,
                                minute
                        );

                        etTime.setText(time);
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
            );

            timePicker.show();
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEditing
                        ? "Edit Study Session"
                        : "Add Study Session")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String title = etTitle.getText()
                                .toString().trim();

                        String subject = etSubject.getText()
                                .toString().trim();

                        String date = etDate.getText()
                                .toString().trim();

                        String time = etTime.getText()
                                .toString().trim();

                        if (title.isEmpty()) {
                            etTitle.setError("Enter session title");
                            return;
                        }

                        if (subject.isEmpty()) {
                            etSubject.setError("Enter subject");
                            return;
                        }

                        if (date.isEmpty()) {
                            etDate.setError("Select date");
                            return;
                        }

                        if (time.isEmpty()) {
                            etTime.setError("Select time");
                            return;
                        }

                        boolean success;

                        if (isEditing) {

                            existingSession.setTitle(title);
                            existingSession.setSubject(subject);
                            existingSession.setDate(date);
                            existingSession.setTime(time);

                            success = databaseHelper.updateSession(
                                    existingSession
                            );

                        } else {

                            StudySession newSession =
                                    new StudySession(
                                            title,
                                            subject,
                                            date,
                                            time
                                    );

                            success = databaseHelper.insertSession(
                                    newSession
                            );
                        }

                        if (success) {

                            loadSessions();

                            Toast.makeText(
                                    this,
                                    isEditing
                                            ? "Session updated"
                                            : "Session added",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Unable to save session",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    // Popup Menu
    private void styleDialogInput(EditText editText) {
        int horizontal = (int) (14 * getResources().getDisplayMetrics().density);
        int vertical = (int) (12 * getResources().getDisplayMetrics().density);
        editText.setBackgroundResource(R.drawable.input_background);
        editText.setPadding(horizontal, vertical, horizontal, vertical);
        editText.setTextColor(getColor(R.color.text_primary));
        editText.setHintTextColor(getColor(R.color.text_secondary));
        editText.setTextSize(15);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.listViewSessions) {
            getMenuInflater().inflate(R.menu.context_menu_session, menu);
            menu.setHeaderTitle("Session Options");
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null) {
            return super.onContextItemSelected(item);
        }

        StudySession session = sessions.get(info.position);
        int id = item.getItemId();

        if (id == R.id.context_edit) {
            showSessionDialog(session);
            return true;
        } else if (id == R.id.context_delete) {
            confirmDeleteSession(session);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void confirmDeleteSession(StudySession session) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Session")
                .setMessage("Are you sure you want to delete this session?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = databaseHelper.deleteSession(session.getId());
                    if (deleted) {
                        loadSessions();
                        Toast.makeText(this, "Session deleted", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showSessionOptions(View view,
                                    StudySession session) {

        android.view.ContextThemeWrapper popupContext =
                new android.view.ContextThemeWrapper(this, R.style.ThemeOverlay_StudyPlanner_PopupMenu);
        PopupMenu popup = new PopupMenu(popupContext, view, android.view.Gravity.END);

        popup.getMenu().add("View Details");
        popup.getMenu().add("Edit Session");
        popup.getMenu().add("Delete Session");

        popup.setOnMenuItemClickListener(item -> {

            String selected = item.getTitle().toString();

            if (selected.equals("View Details")) {

                showSessionDetails(session);

            } else if (selected.equals("Edit Session")) {

                showSessionDialog(session);

            } else if (selected.equals("Delete Session")) {

                confirmDeleteSession(session);
            }

            return true;
        });

        popup.show();
    }

    private void showSessionDetails(StudySession session) {

        new MaterialAlertDialogBuilder(this)
                .setTitle(session.getTitle())
                .setMessage(
                        "Subject: " + session.getSubject()
                                + "\nDate: " + session.getDate()
                                + "\nTime: " + session.getTime()
                )
                .setPositiveButton("OK", null)
                .show();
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
            loadSessions();
            Toast.makeText(this, "Schedule refreshed", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menuAbout) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("About StudyPlanner")
                    .setMessage("Organize your study sessions with StudyPlanner.")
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
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
