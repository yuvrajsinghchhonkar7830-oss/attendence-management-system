import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;

public class AttendanceUI {

    JFrame frame;
    JComboBox<String> studentBox, statusBox;
    DefaultTableModel tableModel;
    JSpinner dateSpinner;
    JTable table;
    JTextField searchField;
    TableRowSorter<DefaultTableModel> sorter;
    JLabel countLabel;

    public AttendanceUI() {

        frame = new JFrame("Attendance System");
        frame.setSize(1000, 600);
        frame.setLayout(new BorderLayout(10, 10));

        // ===== STUDENTS =====
        String[] students = {
                "101 - Rahul",
                "102 - Aman",
                "103 - Priya",
                "104 - Neha"
        };

        // ===== FORM =====
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Mark Attendance"));

        studentBox = new JComboBox<>(students);
        statusBox = new JComboBox<>(new String[]{"Present", "Absent"});

        form.add(new JLabel("Student:"));
        form.add(studentBox);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        // ===== BUTTON PANEL =====
        JPanel btnPanel = new JPanel();

        JButton addBtn = new JButton("Mark");
        JButton clearBtn = new JButton("Clear");
        JButton percentBtn = new JButton("Calculate %");
        JButton exportBtn = new JButton("Export Excel");
        JButton openExcelBtn = new JButton("Open in Excel");

        btnPanel.add(addBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(percentBtn);
        btnPanel.add(exportBtn);
        btnPanel.add(openExcelBtn);

        // ===== SEARCH =====
        searchField = new JTextField(15);
        searchField.setBorder(BorderFactory.createTitledBorder("Search"));
        btnPanel.add(searchField);

        // ===== COUNT LABEL =====
        countLabel = new JLabel("Total: 0 | Present: 0");
        btnPanel.add(countLabel);

        // ===== DATE =====
        JPanel datePanel = new JPanel();
        datePanel.setBorder(BorderFactory.createTitledBorder("View Attendance"));

        dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        JButton viewBtn = new JButton("View");

        datePanel.add(dateSpinner);
        datePanel.add(viewBtn);

        // ===== LEFT =====
        JPanel left = new JPanel(new BorderLayout());
        left.add(form, BorderLayout.NORTH);
        left.add(btnPanel, BorderLayout.CENTER);
        left.add(datePanel, BorderLayout.SOUTH);

        frame.add(left, BorderLayout.WEST);

        // ===== TABLE =====
        String[] cols = {"ID", "Name", "Status", "Date"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // ===== COLOR =====
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                int modelRow = table.convertRowIndexToModel(row);
                String status = (String) tableModel.getValueAt(modelRow, 2);

                if (status.equals("Present")) c.setBackground(Color.GREEN);
                else c.setBackground(Color.PINK);

                return c;
            }
        });

        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== MARK =====
        addBtn.addActionListener(e -> {

            String selected = studentBox.getSelectedItem().toString();
            String id = selected.split(" - ")[0];
            String name = selected.split(" - ")[1];
            String status = statusBox.getSelectedItem().toString();
            String date = LocalDate.now().toString();

            // DUPLICATE CHECK
            boolean exists = false;

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (tableModel.getValueAt(i, 0).equals(id)
                        && tableModel.getValueAt(i, 3).equals(date)) {
                    exists = true;
                    break;
                }
            }

            if (exists) {
                JOptionPane.showMessageDialog(frame, "Already marked!");
                return;
            }

            tableModel.addRow(new Object[]{id, name, status, date});
            FileManager.saveAttendance(id, name, status);

            updateCount();
        });

        // ===== CLEAR =====
        clearBtn.addActionListener(e -> {
            tableModel.setRowCount(0);
            updateCount();
        });

        // ===== VIEW =====
        viewBtn.addActionListener(e -> {

            Date d = (Date) dateSpinner.getValue();
            String date = new SimpleDateFormat("yyyy-MM-dd").format(d);

            tableModel.setRowCount(0);

            List<String[]> data = FileManager.readAttendanceByDate(date);

            for (String[] r : data) {
                tableModel.addRow(new Object[]{r[0], r[1], r[2], date});
            }

            updateCount();
        });

        // ===== % =====
        percentBtn.addActionListener(e -> {

            int total = tableModel.getRowCount();
            int present = 0;

            for (int i = 0; i < total; i++) {
                if (tableModel.getValueAt(i, 2).equals("Present")) present++;
            }

            if (total == 0) return;

            double percent = (present * 100.0) / total;

            JOptionPane.showMessageDialog(frame, "Attendance %: " + percent + "%");
        });

        // ===== EXPORT =====
        exportBtn.addActionListener(e -> {
            FileManager.exportToCSV(tableModel);
            JOptionPane.showMessageDialog(frame, "Exported!");
        });

        // ===== OPEN EXCEL =====
        openExcelBtn.addActionListener(e -> {
            try {
                String date = LocalDate.now().toString();
                File file = new File("attendance_" + date + ".csv");

                if (file.exists()) {
                    Desktop.getDesktop().open(file);
                } else {
                    JOptionPane.showMessageDialog(frame, "File not found!");
                }

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error!");
            }
        });

        // ===== SEARCH =====
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = searchField.getText();

                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        // ===== EDIT (DOUBLE CLICK) =====
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {

                    int row = table.getSelectedRow();
                    row = table.convertRowIndexToModel(row);

                    String current = tableModel.getValueAt(row, 2).toString();

                    String newStatus = JOptionPane.showInputDialog(
                            frame, "Update Status:", current);

                    if (newStatus != null) {
                        tableModel.setValueAt(newStatus, row, 2);
                        updateCount();
                    }
                }
            }
        });

        // ===== DELETE (RIGHT CLICK) =====
        JPopupMenu popup = new JPopupMenu();
        JMenuItem deleteItem = new JMenuItem("Delete");

        popup.add(deleteItem);
        table.setComponentPopupMenu(popup);

        deleteItem.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row != -1) {
                row = table.convertRowIndexToModel(row);
                tableModel.removeRow(row);
                updateCount();
            }
        });

        // ===== AUTO SAVE ON CLOSE =====
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                FileManager.exportToCSV(tableModel);
            }
        });

        frame.setVisible(true);
    }

    // ===== UPDATE COUNT =====
    void updateCount() {

        int total = tableModel.getRowCount();
        int present = 0;

        for (int i = 0; i < total; i++) {
            if (tableModel.getValueAt(i, 2).equals("Present")) present++;
        }

        countLabel.setText("Total: " + total + " | Present: " + present);
    }
}