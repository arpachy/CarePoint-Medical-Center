package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import service.HospitalSystem;

public class FileManager {
    private static final String FILE_NAME = "hospital_data.ser";

    public static void saveData(HospitalSystem system) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(system);
            System.out.println("[FileManager] Data saved successfully to " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("[FileManager] Error saving data: " + e.getMessage());
        }
    }

    public static HospitalSystem loadData() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            System.out.println("[FileManager] Previous data loaded from " + FILE_NAME);
            return (HospitalSystem) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[FileManager] Could not load previous data. Starting fresh.");
            return null;
        }
    }
}