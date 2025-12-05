package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ReportesView extends JPanel {

    private final JButton btnAnual;
    private final JButton btnMensual;
    private final JButton btnSemanal;

    // Colores del Tema (Azul Corporativo y Grises)
    private final Color COLOR_FONDO = new Color(240, 242, 245); // Gris muy suave
    private final Color COLOR_TARJETA = Color.WHITE;
    private final Color COLOR_BOTON = new Color(25, 118, 210); // Azul Material Design
    private final Color COLOR_BOTON_HOVER = new Color(21, 101, 192); // Azul más oscuro
    private final Color COLOR_TEXTO = new Color(33, 33, 33);

    public ReportesView() {
        setLayout(new GridBagLayout()); // Usamos GridBag para centrar todo perfectamente
        setBackground(COLOR_FONDO);

        // --- Panel Tarjeta (Contenedor Central) ---
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(COLOR_TARJETA);
        // Borde compuesto: Una línea gris suave + mucho espacio interior (padding)
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true), // Borde sutil redondeado
                new EmptyBorder(40, 60, 40, 60) // Padding interno generoso
        ));

        // --- 1. Título e Icono ---
        JLabel lblIcono = new JLabel("📊"); // Icono Unicode de gráfica
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        lblIcono.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = new JLabel("Centro de Reportes");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Seleccione el periodo a visualizar");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(Color.GRAY);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- 2. Botones Estilizados ---
        // Usamos HTML en el texto para dar formato y agregar subtítulos pequeños dentro del botón
        btnAnual = crearBotonModerno(
            "<html><center><font size='5'>📅 Reporte Anual</font><br><font size='3' color='#E0E0E0'>Resumen del año actual</font></center></html>", 
            "REPORTE_ANUAL"
        );
        
        btnMensual = crearBotonModerno(
            "<html><center><font size='5'>📆 Reporte Mensual</font><br><font size='3' color='#E0E0E0'>Ventas del mes en curso</font></center></html>", 
            "REPORTE_MENSUAL"
        );
        
        btnSemanal = crearBotonModerno(
            "<html><center><font size='5'>fw Reporte Semanal</font><br><font size='3' color='#E0E0E0'>Actividad de esta semana</font></center></html>", 
            "REPORTE_SEMANAL"
        );

        // --- 3. Armar la Tarjeta ---
        cardPanel.add(lblIcono);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Espacio
        cardPanel.add(lblTitulo);
        cardPanel.add(lblSubtitulo);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 30))); // Espacio grande antes de botones
        
        cardPanel.add(btnAnual);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15))); // Espacio entre botones
        cardPanel.add(btnMensual);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        cardPanel.add(btnSemanal);

        // Añadir la tarjeta al centro del panel principal
        add(cardPanel);
    }

    /**
     * Crea un botón con estilo "Flat", padding, cursor de mano y efectos hover.
     */
    private JButton crearBotonModerno(String textoHtml, String comando) {
        JButton btn = new JButton(textoHtml);
        btn.setActionCommand(comando);
        
        // Estilo Base
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setBackground(COLOR_BOTON);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); // Quitar el recuadro de foco feo
        btn.setBorderPainted(false); // Quitar bordes 3D antiguos
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Cursor de mano al pasar por encima
        
        // Tamaño fijo para que todos sean iguales
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(300, 60)); 
        btn.setPreferredSize(new Dimension(300, 60));

        // Efecto Hover (Cambiar color al pasar el mouse)
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(COLOR_BOTON_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(COLOR_BOTON);
            }
        });

        return btn;
    }

    // Método para conectar con el Controlador
    public void agregarListenerReportes(ActionListener listener) {
        btnAnual.addActionListener(listener);
        btnMensual.addActionListener(listener);
        btnSemanal.addActionListener(listener);
    }
}