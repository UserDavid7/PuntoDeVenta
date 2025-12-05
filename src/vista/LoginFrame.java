package vista; // Solo el nombre de la carpeta

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

public class LoginFrame extends JFrame {

    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JButton btnLogin;

    public LoginFrame() {
        setTitle("Inicio de Sesion");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Título
        JLabel lblTitulo = new JLabel("Inicio de Sesion", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(lblTitulo, gbc);

        // Campos de texto
        txtUsername = new JTextField(15);
        txtPassword = new JPasswordField(15);

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("username"), gbc);
        gbc.gridy = 2;
        add(txtUsername, gbc);

        gbc.gridy = 3;
        add(new JLabel("password"), gbc);
        gbc.gridy = 4;
        add(txtPassword, gbc);

        // Botones
        btnLogin = new JButton("Iniciar Sesion");
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        add(btnLogin, gbc);
    }

    // Métodos usados por el Controlador
    public String getUsername() {
        return txtUsername.getText();
    }

    public String getPassword() {
        return new String(txtPassword.getPassword());
    }

    public JButton getBtnLogin() {
        return btnLogin;
    }
}