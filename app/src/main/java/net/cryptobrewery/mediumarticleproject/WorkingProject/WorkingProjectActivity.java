package net.cryptobrewery.mediumarticleproject.WorkingProject;

import android.app.AlertDialog;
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

import com.jakewharton.rxbinding2.widget.RxTextView;

import net.cryptobrewery.mediumarticleproject.ChooseProject.MainActivity;
import net.cryptobrewery.mediumarticleproject.R;
import net.cryptobrewery.syntaxview.SyntaxView;

import io.reactivex.disposables.Disposable;

public class WorkingProjectActivity extends AppCompatActivity implements Contract.ViewContract {

    private Contract.PresenterContract presenter;
    private FilesAdapter adapter;
    private SyntaxView syntaxView;
    private Disposable textChangeDisposable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_working_project);

        presenter = new Presenter(this);

        RecyclerView recyclerView = findViewById(R.id.rec_files);
        CardView saveCard = findViewById(R.id.card_save_cur_file);
        CardView addCard = findViewById(R.id.card_add_new_file);
        syntaxView = findViewById(R.id.syntaxView);

        setupRecyclerView(recyclerView);

        textChangeDisposable = RxTextView.afterTextChangeEvents(syntaxView.getCode())
                .subscribe(event -> presenter.codeChanged());

        addCard.setOnClickListener(v -> showAddFileDialog());
        saveCard.setOnClickListener(v -> presenter.saveCurrentFile());
    }

    private void showAddFileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter File Name With Extension");
        View view = LayoutInflater.from(this).inflate(R.layout.filename, null, false);
        EditText nameInput = view.findViewById(R.id.editText);
        builder.setView(view);
        builder.setPositiveButton("Create", (dialog, which) ->
                presenter.addFile(nameInput.getText().toString().trim()));
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void setupRecyclerView(RecyclerView recyclerView) {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        adapter = new FilesAdapter(presenter);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void setCode(String code) {
        syntaxView.getCode().setText(code);
    }

    @Override
    public String getCode() {
        return syntaxView.getCode().getText().toString();
    }

    @Override
    public void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void refreshFiles() {
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.onDestroy();
        if (textChangeDisposable != null && !textChangeDisposable.isDisposed()) {
            textChangeDisposable.dispose();
        }
    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
