package controlador; // Solo el nombre de la carpeta

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JOptionPane;

import modelo.DatosSimulados; // Uso de importación simplificada
import vista.LoginFrame;
import vista.MainFrame;

public class LoginController implements ActionListener {

    private final LoginFrame loginFrame;

    public LoginController(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        this.loginFrame.getBtnLogin().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginFrame.getBtnLogin()) {
            String username = loginFrame.getUsername();
            String password = loginFrame.getPassword();

            if (DatosSimulados.verificarCredenciales(username, password)) {
                // Éxito: Abrir la ventana principal
                loginFrame.dispose();

                MainFrame mainFrame = new MainFrame();
                new MainController(mainFrame); // Iniciar el controlador principal
                mainFrame.setVisible(true);
            } else {
                // Fracaso
                JOptionPane.showMessageDialog(loginFrame,
                    "Credenciales incorrectas. (david/1234)",
                    "Error de Login",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}