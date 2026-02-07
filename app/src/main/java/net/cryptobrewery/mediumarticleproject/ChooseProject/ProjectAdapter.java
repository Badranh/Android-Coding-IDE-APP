package net.cryptobrewery.mediumarticleproject.ChooseProject;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import net.cryptobrewery.mediumarticleproject.R;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ViewHolder> {

    private final MainContract.PresenterContract presenter;

    ProjectAdapter(MainContract.PresenterContract presenter) {
        this.presenter = presenter;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.cell_project, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int position) {
        viewHolder.tvProjectName.setText(presenter.getProjectName(position));
        viewHolder.tvProjectPath.setText(presenter.getProjectPath(position));
    }

    @Override
    public int getItemCount() {
        return presenter.getProjectCount();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvProjectName;
        private final TextView tvProjectPath;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProjectName = itemView.findViewById(R.id.tvProjectName);
            tvProjectPath = itemView.findViewById(R.id.TvProjectPath);
            itemView.setOnClickListener(v -> presenter.onProjectClick(getAdapterPosition()));
        }
    }
}
