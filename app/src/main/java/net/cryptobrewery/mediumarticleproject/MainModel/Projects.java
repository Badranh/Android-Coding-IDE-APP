package net.cryptobrewery.mediumarticleproject.MainModel;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import io.reactivex.Observable;

public class Projects {

    private final List<String> projectNames = new ArrayList<>();
    private static volatile Projects instance;

    private Projects() {
    }

    public static Projects getInstance() {
        if (instance == null) {
            synchronized (Projects.class) {
                if (instance == null) {
                    instance = new Projects();
                }
            }
        }
        return instance;
    }

    public void addProjectName(String name) {
        projectNames.add(name);
    }

    public List<String> getProjectNames() {
        return projectNames;
    }

    public Observable<String> listDirs(File directory) {
        return Observable.create(emitter -> {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        emitter.onNext(file.getName());
                    }
                }
            }
            emitter.onComplete();
        });
    }
}
