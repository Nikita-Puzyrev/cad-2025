package com.example.androidframe;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private List<Task> taskList;
    public TaskAdapter(List<Task> taskList) { this.taskList = taskList; }
    @NonNull @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.descriptionTextView.setText(taskList.get(position).getDescription());
    }
    @Override
    public int getItemCount() { return taskList != null ? taskList.size() : 0; }
    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView descriptionTextView;
        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            descriptionTextView = itemView.findViewById(R.id.descriptionTextView);
        }
    }
}
