package com.example.studyplanner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.ArrayList;

public class TaskAdapter extends ArrayAdapter<Task> {

    public interface OnTaskMenuClickListener {
        void onTaskMenuClick(View anchor, Task task);
    }

    private OnTaskMenuClickListener menuClickListener;

    public TaskAdapter(Context context, ArrayList<Task> tasks) {
        super(context, 0, tasks);
    }

    public void setOnTaskMenuClickListener(OnTaskMenuClickListener listener) {
        this.menuClickListener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_task, parent, false);
        }

        Task task = getItem(position);

        TextView tvTitle = convertView.findViewById(R.id.tvTaskTitle);
        TextView tvSubject = convertView.findViewById(R.id.tvTaskSubject);
        TextView tvDueDate = convertView.findViewById(R.id.tvTaskDueDate);
        TextView tvStatus = convertView.findViewById(R.id.tvTaskStatus);
        ImageButton btnTaskMenu = convertView.findViewById(R.id.btnTaskMenu);

        if (task != null) {
            tvTitle.setText(task.getTitle());
            tvSubject.setText(task.getSubject());
            tvDueDate.setText("Due: " + task.getDueDate());

            if (task.isCompleted()) {
                tvStatus.setText("Completed");
            } else {
                tvStatus.setText("Pending");
            }

            convertView.setBackgroundResource(R.drawable.input_background);
            btnTaskMenu.setVisibility(View.VISIBLE);
            btnTaskMenu.setOnClickListener(v -> {
                if (menuClickListener != null) {
                    menuClickListener.onTaskMenuClick(v, task);
                }
            });
        } else {
            btnTaskMenu.setOnClickListener(null);
        }

        return convertView;
    }
}
