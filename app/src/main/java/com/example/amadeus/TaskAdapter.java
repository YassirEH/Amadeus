package com.example.amadeus;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Shows each task with a "done" checkbox (strikes the text through) and a delete button. */
final class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.Holder> {

    interface Listener {
        void onDoneChanged(AmadeusDb.Task task, boolean done);

        void onDelete(AmadeusDb.Task task);
    }

    private final List<AmadeusDb.Task> tasks;
    private final Listener listener;

    TaskAdapter(List<AmadeusDb.Task> tasks, Listener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    void add(AmadeusDb.Task task) {
        tasks.add(task);
        notifyItemInserted(tasks.size() - 1);
    }

    void remove(AmadeusDb.Task task) {
        int index = tasks.indexOf(task);
        if (index == -1) return;
        tasks.remove(index);
        notifyItemRemoved(index);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        AmadeusDb.Task task = tasks.get(position);
        holder.tvTitle.setText(task.title);

        // Remove the old listener first so recycling doesn't fire it
        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(task.done);
        applyDoneStyle(holder.tvTitle, task.done);

        holder.cbDone.setOnCheckedChangeListener((button, checked) -> {
            task.done = checked;
            applyDoneStyle(holder.tvTitle, checked);
            listener.onDoneChanged(task, checked);
        });

        holder.btnDelete.setOnClickListener(v -> listener.onDelete(task));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    private static void applyDoneStyle(TextView title, boolean done) {
        if (done) {
            title.setPaintFlags(title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            title.setTextColor(ContextCompat.getColor(title.getContext(), R.color.amadeus_text_dim));
        } else {
            title.setPaintFlags(title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            title.setTextColor(ContextCompat.getColor(title.getContext(), R.color.amadeus_text));
        }
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final CheckBox cbDone;
        final TextView tvTitle;
        final ImageButton btnDelete;

        Holder(View itemView) {
            super(itemView);
            cbDone = itemView.findViewById(R.id.cbDone);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
