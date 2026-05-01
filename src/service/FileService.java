package service;

import model.Process;
import java.io.*;
import java.util.List;

public class FileService {

    public void save(List<Process> processes) throws IOException {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream("processes.dat"))) {
            oos.writeObject(processes);
        }
    }

    public List<Process> load() throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream("processes.dat"))) {
            return (List<Process>) ois.readObject();
        }
    }
}