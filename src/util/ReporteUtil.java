package util; 

import conexion.Conexion; 
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

import javax.swing.*;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

public class ReporteUtil {

    // Método de soporte para el MainController (Reporte General)
    public static void generarReporteDeVentas(JFrame parentFrame, String rutaJasper) {
        // Llama al método principal sin parámetros específicos de filtro
        generarReporteConParametros(parentFrame, rutaJasper, new HashMap<>()); 
    }
    
    /**
     * Genera y visualiza un reporte utilizando JasperReports, aceptando parámetros.
     * Usado para el Ticket de Venta.
     */
    public static void generarReporteConParametros(JFrame parentFrame, String rutaJasper, Map<String, Object> parametros) {
        Connection conn = null;
        try {
            // 1. Obtener el archivo .jasper
            InputStream reporteStream = ReporteUtil.class.getClassLoader().getResourceAsStream(rutaJasper);
            
            if (reporteStream == null) {
                JOptionPane.showMessageDialog(parentFrame, 
                    "Error: No se encontró el archivo de reporte en la ruta: " + rutaJasper, 
                    "Error de Archivo", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 2. Obtener la conexión a la base de datos
            conn = Conexion.getConnection();
            
            // 3. Llenar el reporte (pasa la conexión y los parámetros)
            JasperPrint reporteLleno = JasperFillManager.fillReport(reporteStream, parametros, conn);

            // 4. Visualizar el reporte
            JasperViewer viewer = new JasperViewer(reporteLleno, false); 
            viewer.setTitle("EleBenta - Ticket de Venta");
            viewer.setVisible(true);

        } catch (JRException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parentFrame, "Error de JasperReports: Revisa el diseño del ticket y los nombres de los parámetros.", "Error de Reporte", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
             e.printStackTrace();
             JOptionPane.showMessageDialog(parentFrame, "Error general: " + e.getMessage(), "Error General", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}