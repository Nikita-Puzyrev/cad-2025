package ru.bsuedu.cad.mobile;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

final class TaskAdapter extends ListAdapter<Task, TaskAdapter.Holder> {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());
    TaskAdapter() {
        super(new DiffUtil.ItemCallback<>() {
            @Override public boolean areItemsTheSame(@NonNull Task a, @NonNull Task b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull Task a, @NonNull Task b) { return a == b; }
        });
    }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull Holder holder, int position) { holder.bind(getItem(position)); }

    static final class Holder extends RecyclerView.ViewHolder {
        private final TextView state;
        private final TextView title;
        private final TextView meta;
        private final TextView description;
        private final TextView subtasks;

        Holder(View view) {
            super(view);
            state = view.findViewById(R.id.task_state);
            title = view.findViewById(R.id.task_title);
            meta = view.findViewById(R.id.task_meta);
            description = view.findViewById(R.id.task_description);
            subtasks = view.findViewById(R.id.task_subtasks);
        }

        void bind(Task task) {
            var context = itemView.getContext();
            state.setText(task.completed ? R.string.done : R.string.open);
            var chip = new GradientDrawable();
            chip.setCornerRadius(20 * context.getResources().getDisplayMetrics().density);
            chip.setColor(context.getColor(task.completed ? R.color.faint_green : R.color.faint_gold));
            state.setBackground(chip);
            state.setTextColor(context.getColor(task.completed ? R.color.green : R.color.gold_text));
            title.setText(task.title);
            int priority = switch (task.priority == null ? "" : task.priority) {
                case "HIGH" -> R.string.priority_high;
                case "LOW" -> R.string.priority_low;
                default -> R.string.priority_normal;
            };
            var metadata = new StringBuilder(context.getString(R.string.task_meta, task.category, task.author))
                    .append('\n').append(context.getString(R.string.priority_label, context.getString(priority)));
            if (task.createdAt != null) {
                try {
                    metadata.append(" · ").append(DATE.format(Instant.parse(task.createdAt)));
                } catch (DateTimeParseException ignored) {
                    metadata.append(task.createdAt);
                }
            }
            meta.setText(metadata);
            description.setText(task.description);
            description.setVisibility(task.description == null || task.description.isEmpty() ? View.GONE : View.VISIBLE);
            boolean hasSubtasks = task.subTasks != null && !task.subTasks.isEmpty();
            subtasks.setVisibility(hasSubtasks ? View.VISIBLE : View.GONE);
            if (hasSubtasks) {
                var lines = new StringBuilder(context.getString(R.string.subtasks_label));
                for (var subtask : task.subTasks) {
                    lines.append('\n').append(context.getString(R.string.subtask_state,
                            context.getString(subtask.completed ? R.string.done : R.string.open), subtask.description));
                }
                subtasks.setText(lines);
            }
        }
    }
}
