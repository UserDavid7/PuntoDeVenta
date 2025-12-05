package vista; // Solo el nombre de la carpeta

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

public class MainFrame extends JFrame {

    private final JPanel panelContenido;
    private final Map<String, JButton> botonesMenu = new HashMap<>();

    public MainFrame() {
        setTitle("EleBenta - Sistema de Ventas");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // --- Panel Norte (Encabezado) ---
        JPanel panelNorte = new JPanel(new BorderLayout());
        JLabel lblTitulo = new JLabel("EleBenta", SwingConstants.LEFT);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setForeground(new Color(0, 51, 204));
        panelNorte.add(lblTitulo, BorderLayout.WEST);
        panelNorte.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(panelNorte, BorderLayout.NORTH);

        // --- Panel Menú (Oeste) ---
        JPanel panelMenu = new JPanel();
        panelMenu.setBackground(new Color(0, 51, 204));
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setPreferredSize(new Dimension(150, 0)); // Ancho fijo

        String[] menuItems = {"Inicio", "Ventas", "Productos", "Caja", "Reportes", "Cerrar Sesion"};
        for (String item : menuItems) {
            JButton btn = crearBotonMenu(item);
            panelMenu.add(btn);
            botonesMenu.put(item, btn);
        }

        add(panelMenu, BorderLayout.WEST);

        // --- Panel Contenido (Centro) ---
        panelContenido = new JPanel();
        panelContenido.setLayout(new BorderLayout());
        panelContenido.setBackground(Color.LIGHT_GRAY);
        add(panelContenido, BorderLayout.CENTER);
    }

    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(0, 51, 204));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setActionCommand(texto);
        return btn;
    }

    /** Carga y muestra un nuevo panel de contenido */
    public void mostrarPanel(JPanel nuevoPanel) {
        panelContenido.removeAll();
        panelContenido.add(nuevoPanel, BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    /** Agrega el ActionListener a todos los botones del menú */
    public void agregarListenerMenu(ActionListener listener) {
        for (JButton btn : botonesMenu.values()) {
            btn.addActionListener(listener);
        }
    }

    /** Getter para un botón específico (si el controlador lo necesita) */
    public JButton getBoton(String nombre) {
        return botonesMenu.get(nombre);
    }
}