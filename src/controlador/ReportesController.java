package controlador;

import vista.MainFrame;
import vista.ReportesView;
import util.ReporteUtil; 

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.Map;
import java.sql.Timestamp;

public class ReportesController implements ActionListener {

    private final MainFrame mainFrame;
    private final ReportesView reportesView;
    
    // 🔑 CAMBIO 1: Apuntar al nuevo archivo del Dashboard
    private static final String RUTA_REPORTE = "reports/ReporteDashboardVentas.jasper"; 

    public ReportesController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.reportesView = new ReportesView();
        
        this.reportesView.agregarListenerReportes(this);
        mainFrame.mostrarPanel(this.reportesView);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String comando = e.getActionCommand(); 
        LocalDateTime fechaInicio = null;
        String tituloReporte = "";
        LocalDateTime ahora = LocalDateTime.now();
        
        // La lógica de fechas se mantiene IGUAL, ya que el dashboard también usa FECHA_INICIO
        switch (comando) {
            case "REPORTE_ANUAL":
                tituloReporte = "ANUAL";
                fechaInicio = ahora.withDayOfMonth(1).withMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
                break;
            case "REPORTE_MENSUAL":
                tituloReporte = "MENSUAL";
                fechaInicio = ahora.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
                break;
            case "REPORTE_SEMANAL":
                tituloReporte = "SEMANAL";
                fechaInicio = ahora.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                                   .withHour(0).withMinute(0).withSecond(0).withNano(0);
                break;
            default:
                return;
        }
        
        if (fechaInicio != null) {
            ejecutarReporte(fechaInicio, tituloReporte);
        }
    }
    
    public void mostrarVistaReportes() {
        mainFrame.mostrarPanel(this.reportesView);
    }
    
    private void ejecutarReporte(LocalDateTime fechaInicio, String nombreReporte) {
        try {
            // 1. Convertir LocalDateTime a Timestamp
            Timestamp fechaParametro = Timestamp.valueOf(fechaInicio);
            
            // 2. Crear mapa de parámetros
            Map<String, Object> parametros = new HashMap<>();
            parametros.put("FECHA_INICIO", fechaParametro); 
            parametros.put("TITULO", nombreReporte); 
            
            // 3. Ejecutar el reporte
            ReporteUtil.generarReporteConParametros(
                mainFrame, 
                RUTA_REPORTE, 
                parametros
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainFrame, "Error al preparar el reporte: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}