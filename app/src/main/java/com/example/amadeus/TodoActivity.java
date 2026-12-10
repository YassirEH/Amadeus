package com.example.amadeus;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Screen 5: the signed-in user's to-do list, stored in SQLite. */
public class TodoActivity extends AppCompatActivity {

    /** Opens the task list as the only screen, so Back leaves the app instead of logging out. */
    static Intent intent(Context context) {
        return new Intent(context, TodoActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    }

    private AmadeusDb db;
    private long userId;
    private TaskAdapter adapter;
    private TextInputLayout tilTask;
    private TextInputEditText etTask;
    private TextView tvEmpty;
    private RecyclerView rvTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_todo);
        Screens.applyInsets(findViewById(R.id.main));

        db = AmadeusDb.get(this);
        userId = Session.userId(this);
        AmadeusDb.User user = userId == -1 ? null : db.getUser(userId);
        if (user == null) {
            // Not signed in (or the account no longer exists)
            signOut();
            return;
        }

        ((TextView) findViewById(R.id.tvUser)).setText(
                getString(R.string.todo_user, user.firstName, user.lastName));

        tilTask = findViewById(R.id.tilTask);
        etTask = findViewById(R.id.etTask);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvTasks = findViewById(R.id.rvTasks);

        adapter = new TaskAdapter(db.getTasks(userId), new TaskAdapter.Listener() {
            @Override
            public void onDoneChanged(AmadeusDb.Task task, boolean done) {
                db.setTaskDone(task.id, done);
            }

            @Override
            public void onDelete(AmadeusDb.Task task) {
                db.deleteTask(task.id);
                adapter.remove(task);
                updateEmptyState();
            }
        });
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        rvTasks.setAdapter(adapter);
        updateEmptyState();

        findViewById(R.id.btnAdd).setOnClickListener(v -> addTask());
        etTask.setOnEditorActionListener((TextView v, int actionId, KeyEvent event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTask();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnDisconnect).setOnClickListener(v -> signOut());
    }

    private void addTask() {
        String title = etTask.getText() == null ? "" : etTask.getText().toString().trim();
        if (title.isEmpty()) {
            tilTask.setError(getString(R.string.err_task_empty));
            return;
        }
        tilTask.setError(null);

        AmadeusDb.Task task = db.addTask(userId, title);
        if (task == null) return;

        adapter.add(task);
        rvTasks.scrollToPosition(adapter.getItemCount() - 1);
        etTask.setText("");
        updateEmptyState();
    }

    private void updateEmptyState() {
        tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void signOut() {
        Session.signOut(this);
        Intent home = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(home);
        finish();
    }
}
