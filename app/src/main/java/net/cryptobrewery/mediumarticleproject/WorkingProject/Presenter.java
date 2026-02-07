package net.cryptobrewery.mediumarticleproject.WorkingProject;

import net.cryptobrewery.mediumarticleproject.FileUtils.FileSystem;
import net.cryptobrewery.mediumarticleproject.MainModel.WorkingProject;

import java.io.File;

public class Presenter implements Contract.PresenterContract {

    private WorkingProject model = WorkingProject.getInstance();
    private Contract.ViewContract view;
    private String currentFile;
    private boolean codeChangedSinceLastSave = false;
    private FileSystem fileSystem;

    Presenter(Contract.ViewContract view) {
        this.view = view;
        fileSystem = new FileSystem();
    }

    @Override
    public void onDestroy() {
        view = null;
        fileSystem = null;
    }

    @Override
    public String getFileName(int position) {
        return model.getProjectFiles().get(position);
    }

    @Override
    public void onFileClick(int position) {
        currentFile = model.getProjectFiles().get(position);
        File file = new File(model.getProjectFullPath(), currentFile);
        view.setCode(fileSystem.readFile(file));
        codeChangedSinceLastSave = false;
    }

    @Override
    public int getFileCount() {
        return model.getProjectFiles().size();
    }

    @Override
    public void codeChanged() {
        codeChangedSinceLastSave = true;
    }

    @Override
    public void addFile(String filename) {
        if (filename.contains(" ") || !filename.contains(".")) {
            view.showToast("File name must contain an extension and no spaces");
            return;
        }
        if (fileSystem.createFile(filename, model.getProjectFullPath())) {
            model.addFileToProject(filename);
            view.refreshFiles();
            view.showToast("File created");
        } else {
            view.showToast("File already exists");
        }
    }

    @Override
    public void deleteFile(int position) {
        String fileName = model.getProjectFiles().get(position);
        String filePath = model.getProjectFullPath() + File.separator + fileName;
        if (fileSystem.deleteFile(filePath)) {
            model.getProjectFiles().remove(position);
            view.refreshFiles();
            view.showToast("File deleted");
            if (fileName.equals(currentFile)) {
                currentFile = null;
                view.setCode("");
            }
        } else {
            view.showToast("Failed to delete file");
        }
    }

    @Override
    public void saveCurrentFile() {
        if (currentFile == null) {
            view.showToast("No file selected");
            return;
        }
        if (!codeChangedSinceLastSave) {
            view.showToast("No changes to save");
            return;
        }
        String code = view.getCode();
        if (code.trim().isEmpty()) {
            view.showToast("Cannot save empty file");
            return;
        }
        if (fileSystem.saveFile(code, model.getProjectFullPath(), currentFile)) {
            codeChangedSinceLastSave = false;
            view.showToast("Saved successfully");
        } else {
            view.showToast("Failed to save file");
        }
    }
}
