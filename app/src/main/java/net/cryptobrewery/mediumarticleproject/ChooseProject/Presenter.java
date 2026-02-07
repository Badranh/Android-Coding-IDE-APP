package net.cryptobrewery.mediumarticleproject.ChooseProject;

import android.os.Environment;

import net.cryptobrewery.mediumarticleproject.FileUtils.FileSystem;
import net.cryptobrewery.mediumarticleproject.MainModel.Projects;
import net.cryptobrewery.mediumarticleproject.MainModel.WorkingProject;

import java.io.File;

import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

class Presenter implements MainContract.PresenterContract {

    private MainContract.ViewContract view;
    private Projects projectsModel;
    private WorkingProject workingProjectModel;
    private Disposable loadProjectsDisposable;
    private FileSystem fileSystem;
    private static final File ROOT_DIR = new File(
            Environment.getExternalStorageDirectory() + File.separator + "projects");

    Presenter(MainContract.ViewContract view) {
        this.view = view;
        init();
    }

    private void init() {
        fileSystem = new FileSystem();
        ensureProjectsDirectoryExists();

        projectsModel = Projects.getInstance();
        workingProjectModel = WorkingProject.getInstance();
        projectsModel.getProjectNames().clear();

        loadProjectsDisposable = projectsModel.listDirs(ROOT_DIR)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(name -> {
                    projectsModel.addProjectName(name);
                    view.refreshRecycler();
                });
    }

    @Override
    public String getProjectName(int position) {
        return projectsModel.getProjectNames().get(position);
    }

    @Override
    public String getProjectPath(int position) {
        return ROOT_DIR.getPath() + File.separator + projectsModel.getProjectNames().get(position);
    }

    @Override
    public void onDestroy() {
        if (loadProjectsDisposable != null && !loadProjectsDisposable.isDisposed()) {
            loadProjectsDisposable.dispose();
        }
        view = null;
    }

    @Override
    public int getProjectCount() {
        return projectsModel.getProjectNames().size();
    }

    @Override
    public void onProjectClick(int position) {
        workingProjectModel.getProjectFiles().clear();

        String projectName = projectsModel.getProjectNames().get(position);
        view.showLoading(projectName);

        File projectDir = new File(ROOT_DIR, projectName);
        workingProjectModel.setProjectFullPath(projectDir.getPath());

        workingProjectModel.listFilesInDir(projectDir)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<String>() {
                    @Override
                    public void onSubscribe(Disposable d) {
                    }

                    @Override
                    public void onNext(String fileName) {
                        workingProjectModel.addFileToProject(fileName);
                    }

                    @Override
                    public void onError(Throwable e) {
                        view.cancelLoading();
                        view.showToast("Project loading failed. Please try again.");
                    }

                    @Override
                    public void onComplete() {
                        view.moveToWorkingProject();
                    }
                });
    }

    @Override
    public void createProject(String projectName) {
        if (projectName.isEmpty()) {
            view.showToast("Project name cannot be empty");
            return;
        }
        if (projectName.contains(".") || projectName.contains(" ")) {
            view.showToast("Project name cannot contain dots or spaces");
            return;
        }
        String projectPath = ROOT_DIR.getPath() + File.separator + projectName;
        if (fileSystem.createDir(projectPath)) {
            projectsModel.addProjectName(projectName);
            view.refreshRecycler();
            view.showToast("Project created successfully");
        } else {
            view.showToast("Project already exists");
        }
    }

    private void ensureProjectsDirectoryExists() {
        fileSystem.createDir(ROOT_DIR.getPath());
    }
}
