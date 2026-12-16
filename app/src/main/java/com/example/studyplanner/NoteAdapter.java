package com.example.studyplanner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.ArrayList;

public class NoteAdapter extends ArrayAdapter<Note> {

    public interface OnNoteMenuClickListener {
        void onNoteMenuClick(View anchor, Note note);
    }

    private OnNoteMenuClickListener menuClickListener;

    public NoteAdapter(Context context, ArrayList<Note> notes) {
        super(context, 0, notes);
    }

    public void setOnNoteMenuClickListener(OnNoteMenuClickListener listener) {
        this.menuClickListener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_note, parent, false);
        }

        Note note = getItem(position);

        TextView tvTitle = convertView.findViewById(R.id.tvNoteTitle);
        TextView tvDate = convertView.findViewById(R.id.tvNoteDate);
        ImageButton btnNoteMenu = convertView.findViewById(R.id.btnNoteMenu);

        if (note != null) {
            tvTitle.setText(note.getTitle());
            tvDate.setText(note.getDate());

            convertView.setBackgroundResource(R.drawable.input_background);
            btnNoteMenu.setVisibility(View.VISIBLE);
            btnNoteMenu.setOnClickListener(v -> {
                if (menuClickListener != null) {
                    menuClickListener.onNoteMenuClick(v, note);
                }
            });
        } else {
            btnNoteMenu.setOnClickListener(null);
        }

        return convertView;
    }
}
