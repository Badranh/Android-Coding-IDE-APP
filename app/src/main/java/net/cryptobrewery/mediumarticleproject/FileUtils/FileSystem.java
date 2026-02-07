package net.cryptobrewery.mediumarticleproject.FileUtils;

import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class FileSystem {

    private static final String TAG = "FileSystem";

    public String readFile(File fileToBeRead) {
        StringBuilder text = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(fileToBeRead))) {
            String line;
            while ((line = br.readLine()) != null) {
                text.append(line);
                text.append('\n');
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to read file: " + fileToBeRead.getPath(), e);
        }
        return text.toString();
    }

    public boolean saveFile(String fileContents, String directoryPath, String fileName) {
        File file = new File(directoryPath, fileName);
        try (FileWriter out = new FileWriter(file)) {
            out.write(fileContents);
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Failed to save file: " + file.getPath(), e);
            return false;
        }
    }

    public boolean createFile(String fileName, String directoryPath) {
        File file = new File(directoryPath, fileName);
        if (file.exists()) {
            return false;
        }
        try (FileWriter out = new FileWriter(file)) {
            out.write("");
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Failed to create file: " + file.getPath(), e);
            return false;
        }
    }

    public boolean createDir(String path) {
        File dir = new File(path);
        if (!dir.exists()) {
            return dir.mkdirs();
        }
        return false;
    }

    public boolean deleteFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            Log.w(TAG, "File does not exist: " + filePath);
            return false;
        }
        return file.delete();
    }
}
