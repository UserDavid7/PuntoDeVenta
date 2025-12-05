package app;


import controlador.LoginController;
import vista.LoginFrame;

/**
 * Clase principal que contiene el punto de entrada (main) de la aplicación.
 */
public class MainApp {

    public static void main(String[] args) {

        javax.swing.SwingUtilities.invokeLater(() -> {

            LoginFrame loginFrame = new LoginFrame();
            new LoginController(loginFrame);
            loginFrame.setVisible(true);
        });
    }
}