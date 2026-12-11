package com.example.agenda;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private final OnTaskListener listener;

    public interface OnTaskListener {
        void onTaskClick(Task task);
        void onDeleteClick(Task task);
        void onStatusChanged(Task task, boolean isCompleted);
    }

    public TaskAdapter(List<Task> taskList, OnTaskListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    public void updateTasks(List<Task> newTasks) {
        this.taskList = newTasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getDescription());
        holder.tvCategory.setText(task.getCategory() != null && !task.getCategory().isEmpty() ? task.getCategory() : "General");
        holder.tvDueDate.setText(task.getDueDate() != null && !task.getDueDate().isEmpty() ? task.getDueDate() : "Sin fecha");
        holder.tvPriority.setText(task.getPriority());

        // Color coding priority
        switch (task.getPriority()) {
            case "Alta":
                holder.tvPriority.setBackgroundColor(Color.parseColor("#E53935")); // Red
                break;
            case "Media":
                holder.tvPriority.setBackgroundColor(Color.parseColor("#FB8C00")); // Orange
                break;
            case "Baja":
            default:
                holder.tvPriority.setBackgroundColor(Color.parseColor("#43A047")); // Green
                break;
        }

        // Prevent listener trigger during recycling
        holder.cbCompleted.setOnCheckedChangeListener(null);
        boolean isCompleted = task.getIsCompleted() == 1;
        holder.cbCompleted.setChecked(isCompleted);

        if (isCompleted) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvDescription.setPaintFlags(holder.tvDescription.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.itemView.setAlpha(0.6f);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvDescription.setPaintFlags(holder.tvDescription.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.itemView.setAlpha(1.0f);
        }

        holder.cbCompleted.setOnCheckedChangeListener((buttonView, checked) -> {
            task.setIsCompleted(checked ? 1 : 0);
            if (checked) {
                holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                holder.tvDescription.setPaintFlags(holder.tvDescription.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                holder.itemView.setAlpha(0.6f);
            } else {
                holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                holder.tvDescription.setPaintFlags(holder.tvDescription.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                holder.itemView.setAlpha(1.0f);
            }
            if (listener != null) {
                listener.onStatusChanged(task, checked);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvCategory, tvDueDate, tvPriority;
        CheckBox cbCompleted;
        ImageButton btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvCategory = itemView.findViewById(R.id.tvTaskCategory);
            tvDueDate = itemView.findViewById(R.id.tvTaskDueDate);
            tvPriority = itemView.findViewById(R.id.tvTaskPriority);
            cbCompleted = itemView.findViewById(R.id.cbTaskCompleted);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}
