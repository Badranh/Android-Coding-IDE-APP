package net.cryptobrewery.mediumarticleproject.MainModel;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import io.reactivex.Observable;

public class WorkingProject {

    private String projectName;
    private String projectFullPath;
    private final List<String> projectFiles = new ArrayList<>();

    private static volatile WorkingProject instance;

    private WorkingProject() {
    }

    public static WorkingProject getInstance() {
        if (instance == null) {
            synchronized (WorkingProject.class) {
                if (instance == null) {
                    instance = new WorkingProject();
                }
            }
        }
        return instance;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectFullPath() {
        return projectFullPath;
    }

    public void setProjectFullPath(String projectFullPath) {
        this.projectFullPath = projectFullPath;
    }

    public void addFileToProject(String fileName) {
        projectFiles.add(fileName);
    }

    public Observable<String> listFilesInDir(File directory) {
        return Observable.create(emitter -> {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (!file.isDirectory()) {
                        emitter.onNext(file.getName());
                    }
                }
            }
            emitter.onComplete();
        });
    }

    public List<String> getProjectFiles() {
        return projectFiles;
    }
}
