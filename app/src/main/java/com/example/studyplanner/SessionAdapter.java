package com.example.studyplanner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.ArrayList;

public class SessionAdapter extends ArrayAdapter<StudySession> {

    public interface OnSessionMenuClickListener {
        void onSessionMenuClick(View anchor, StudySession session);
    }

    private OnSessionMenuClickListener menuClickListener;

    public SessionAdapter(Context context, ArrayList<StudySession> sessions) {
        super(context, 0, sessions);
    }

    public void setOnSessionMenuClickListener(OnSessionMenuClickListener listener) {
        this.menuClickListener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_session, parent, false);
        }

        StudySession session = getItem(position);

        TextView tvTitle = convertView.findViewById(R.id.tvSessionTitle);
        TextView tvSubject = convertView.findViewById(R.id.tvSessionSubject);
        TextView tvDateTime = convertView.findViewById(R.id.tvSessionDateTime);
        ImageButton btnSessionMenu = convertView.findViewById(R.id.btnSessionMenu);

        if (session != null) {
            tvTitle.setText(session.getTitle());
            tvSubject.setText(session.getSubject());
            tvDateTime.setText(session.getDate() + " | " + session.getTime());

            convertView.setBackgroundResource(R.drawable.input_background);
            btnSessionMenu.setVisibility(View.VISIBLE);
            btnSessionMenu.setOnClickListener(v -> {
                if (menuClickListener != null) {
                    menuClickListener.onSessionMenuClick(v, session);
                }
            });
        } else {
            btnSessionMenu.setOnClickListener(null);
        }

        return convertView;
    }
}
