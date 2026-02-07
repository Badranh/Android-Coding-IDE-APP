package net.cryptobrewery.mediumarticleproject.ChooseProject;

public interface MainContract {

    interface ViewContract {
        void showLoading(String projectName);
        void refreshRecycler();
        void moveToWorkingProject();
        void showToast(String message);
        void cancelLoading();
    }

    interface PresenterContract {
        void onDestroy();
        String getProjectName(int position);
        String getProjectPath(int position);
        int getProjectCount();
        void onProjectClick(int position);
        void createProject(String projectName);
    }
}
