package com.example.studyplanner;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class NotesActivity extends AppCompatActivity {

    private NotesDatabaseHelper databaseHelper;
    private ListView listViewNotes;
    private ArrayList<Note> notes;
    private NoteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        Toolbar toolbar = findViewById(R.id.toolbarNotes);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        databaseHelper = new NotesDatabaseHelper(this);
        listViewNotes = findViewById(R.id.listViewNotes);

        Button btnAddNote = findViewById(R.id.btnAddNote);

        btnAddNote.setOnClickListener(v -> showNoteDialog(null));

        notes = new ArrayList<>();
        adapter = new NoteAdapter(this, notes);
        adapter.setOnNoteMenuClickListener((anchor, note) -> showNoteOptionsMenu(anchor, note));
        listViewNotes.setAdapter(adapter);

        listViewNotes.setOnItemClickListener((parent, view, position, id) -> {
            Note note = notes.get(position);
            showNoteDetails(note);
        });

        registerForContextMenu(listViewNotes);

        loadNotes();
    }

    private void loadNotes() {

        notes.clear();
        notes.addAll(databaseHelper.getAllNotes());
        adapter.notifyDataSetChanged();
    }

    private void showNoteDialog(Note note) {

        boolean isEditing = note != null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        int fieldSpacing = (int) (12 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding / 2);

        EditText titleInput = new EditText(this);
        titleInput.setHint("Note title");
        styleDialogInput(titleInput);

        EditText contentInput = new EditText(this);
        contentInput.setHint("Write your note here");
        contentInput.setMinLines(4);
        contentInput.setGravity(android.view.Gravity.TOP);
        contentInput.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                        android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );
        styleDialogInput(contentInput);

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = fieldSpacing;

        layout.addView(titleInput, titleParams);
        layout.addView(contentInput);

        if (isEditing) {
            titleInput.setText(note.getTitle());
            contentInput.setText(note.getContent());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEditing ? "Edit Note" : "Add New Note")
                .setView(layout)
                .setPositiveButton(isEditing ? "Update" : "Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

                String title = titleInput.getText().toString().trim();
                String content = contentInput.getText().toString().trim();

                if (title.isEmpty() || content.isEmpty()) {
                    Toast.makeText(this,
                            "Please enter both title and content",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (isEditing) {
                    databaseHelper.updateNote(note.getId(), title, content);
                } else {
                    databaseHelper.addNote(title, content);
                }

                dialog.dismiss();
                loadNotes();
            });
        });

        dialog.show();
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

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.listViewNotes) {
            getMenuInflater().inflate(R.menu.context_menu_note, menu);
            menu.setHeaderTitle("Note Options");
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null) {
            return super.onContextItemSelected(item);
        }

        Note note = notes.get(info.position);
        int id = item.getItemId();

        if (id == R.id.context_copy) {
            android.content.ClipboardManager clipboard =
                    (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            android.content.ClipData clip = android.content.ClipData.newPlainText(
                    "Note",
                    note.getTitle() + "\n\n" + note.getContent());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Note copied", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.context_delete) {
            showDeleteDialog(note);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void showNoteOptionsMenu(android.view.View anchor, Note note) {

        android.view.ContextThemeWrapper popupContext =
                new android.view.ContextThemeWrapper(this, R.style.ThemeOverlay_StudyPlanner_PopupMenu);
        androidx.appcompat.widget.PopupMenu popup = new androidx.appcompat.widget.PopupMenu(popupContext, anchor, android.view.Gravity.END);

        popup.getMenu().add("View Details");
        popup.getMenu().add("Edit Note");
        popup.getMenu().add("Delete Note");

        popup.setOnMenuItemClickListener(item -> {

            String selected = item.getTitle().toString();

            if ("View Details".equals(selected)) {
                showNoteDetails(note);
            } else if ("Edit Note".equals(selected)) {
                showNoteDialog(note);
            } else if ("Delete Note".equals(selected)) {
                showDeleteDialog(note);
            }

            return true;
        });

        popup.show();
    }

    private void showNoteDetails(Note note) {

        new MaterialAlertDialogBuilder(this)
                .setTitle(note.getTitle())
                .setMessage("Date: " + note.getDate() + "\n\n" + note.getContent())
                .setPositiveButton("OK", null)
                .show();
    }

    private void showDeleteDialog(Note note) {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    databaseHelper.deleteNote(note.getId());
                    loadNotes();
                    Toast.makeText(this, "Note deleted",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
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
            loadNotes();
            Toast.makeText(this, "Notes refreshed", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menuAbout) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("About StudyPlanner")
                    .setMessage("Manage your study notes with StudyPlanner.")
                    .setPositiveButton("OK", null)
                    .show();
            return true;
        } else if (id == R.id.menuLogout) {
            android.content.Intent intent = new android.content.Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
