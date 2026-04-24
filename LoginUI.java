import java.awt.*;
import javax.swing.*;

public class LoginUI {

    public LoginUI() {

        JFrame frame = new JFrame("Login");
        frame.setSize(300, 200);
        frame.setLayout(new GridLayout(3, 2, 10, 10));

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();

        frame.add(new JLabel("Username:"));
        frame.add(userField);

        frame.add(new JLabel("Password:"));
        frame.add(passField);

        JButton loginBtn = new JButton("Login");
        frame.add(loginBtn);

        loginBtn.addActionListener(e -> {
            String user = userField.getText();
            String pass = new String(passField.getPassword());

            if (user.equals("admin") && pass.equals("1234")) {
                frame.dispose();
                @SuppressWarnings("unused")
                AttendanceUI attendanceUI = new AttendanceUI();
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid Login");
            }
        });

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        @SuppressWarnings("unused")
        LoginUI loginUI = new LoginUI();
    }
}