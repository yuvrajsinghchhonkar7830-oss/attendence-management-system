import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class FileManager {

    // SAVE TXT
    public static void saveAttendance(String id, String name, String status) {
        try {
            String date = LocalDate.now().toString();
            File file = new File("attendance_" + date + ".txt");

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write(id + "," + name + "," + status);
                bw.newLine();
            }

        } catch (IOException e) {
            System.out.println(e);
        }
    }

    // READ BY DATE
    public static List<String[]> readAttendanceByDate(String date) {

        List<String[]> data = new ArrayList<>();

        try {
            File file = new File("attendance_" + date + ".txt");

            if (!file.exists()) return data;

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;

                while ((line = br.readLine()) != null) {
                    data.add(line.split(","));
                }
            }

        } catch (IOException e) {
            System.out.println(e);
        }

        return data;
    }

    // EXPORT CSV
    public static void exportToCSV(javax.swing.table.DefaultTableModel model) {

        try {
            String date = LocalDate.now().toString();
            File file = new File("attendance_" + date + ".csv");

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                bw.write("ID,Name,Status,Date");
                bw.newLine();

                for (int i = 0; i < model.getRowCount(); i++) {
                    bw.write(
                            model.getValueAt(i, 0) + "," +
                            model.getValueAt(i, 1) + "," +
                            model.getValueAt(i, 2) + "," +
                            model.getValueAt(i, 3)
                    );
                    bw.newLine();
                }
            }

        } catch (IOException e) {
            System.out.println(e);
        }
    }
}