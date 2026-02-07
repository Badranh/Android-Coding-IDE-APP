package net.cryptobrewery.mediumarticleproject.WorkingProject;

public interface Contract {

    interface ViewContract {
        void setCode(String code);
        String getCode();
        void showToast(String message);
        void refreshFiles();
    }

    interface PresenterContract {
        void onDestroy();
        String getFileName(int position);
        void onFileClick(int position);
        int getFileCount();
        void codeChanged();
        void addFile(String filename);
        void deleteFile(int position);
        void saveCurrentFile();
    }
}
