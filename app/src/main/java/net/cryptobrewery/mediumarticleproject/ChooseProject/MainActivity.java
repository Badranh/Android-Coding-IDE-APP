package net.cryptobrewery.mediumarticleproject.ChooseProject;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.CardView;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import net.cryptobrewery.mediumarticleproject.R;
import net.cryptobrewery.mediumarticleproject.WorkingProject.WorkingProjectActivity;

public class MainActivity extends AppCompatActivity implements MainContract.ViewContract {

    private MainContract.PresenterContract presenter;
    private ProjectAdapter adapter;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        presenter = new Presenter(this);

        RecyclerView projectsRecyclerView = findViewById(R.id.recycler_projects);
        CardView cardCreateProject = findViewById(R.id.cardCreateProject);

        cardCreateProject.setOnClickListener(v -> showCreateProjectDialog());
        setupRecyclerView(projectsRecyclerView);
    }

    private void showCreateProjectDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Project Name");
        View view = LayoutInflater.from(this).inflate(R.layout.filename, null, false);
        EditText nameInput = view.findViewById(R.id.editText);
        nameInput.setHint("Project Name");
        builder.setView(view);
        builder.setPositiveButton("Create", (dialog, which) ->
                presenter.createProject(nameInput.getText().toString().trim()));
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void setupRecyclerView(RecyclerView recyclerView) {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        adapter = new ProjectAdapter(presenter);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void showLoading(String projectName) {
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Loading Project");
        progressDialog.setMessage("Loading " + projectName + ", please wait...");
        progressDialog.show();
    }

    @Override
    public void refreshRecycler() {
        runOnUiThread(() -> adapter.notifyDataSetChanged());
    }

    @Override
    public void moveToWorkingProject() {
        cancelLoading();
        startActivity(new Intent(this, WorkingProjectActivity.class));
        finish();
    }

    @Override
    public void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void cancelLoading() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.onDestroy();
        cancelLoading();
        progressDialog = null;
    }
}
