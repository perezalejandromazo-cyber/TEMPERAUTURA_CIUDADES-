import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import controladores.TemperaturaControlador;
import modelos.Temperatura;
import servicios.TemperaturaServicio;

public class FrmTemperaturas extends JFrame {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JTextField txtDesde, txtHasta, txtFechaEspecifica;

    private JPanel pnlGrafica;
    private JPanel pnlExtremos;
    private JTabbedPane tpResultados;

    private List<Temperatura> datos;

    public FrmTemperaturas() {
        setTitle("Temperaturas por Ciudad - Colombia 2024");
        setSize(860, 580);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        //Barra de herramientas 
        JToolBar tb = new JToolBar();
        tb.setFloatable(false);

        JButton btnGraficar = new JButton("Graficar promedios");
        btnGraficar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnGraficar.setToolTipText("Grafica de barras: promedio de temperatura por ciudad en el rango");
        btnGraficar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                btnGraficarClick();
            }
        });
        tb.add(btnGraficar);

        tb.addSeparator();

        JButton btnExtremos = new JButton("Ciudad mas/menos calurosa");
        btnExtremos.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnExtremos.setToolTipText("Ciudad mas calurosa y menos calurosa en la fecha especifica");
        btnExtremos.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                btnExtremosClick();
            }
        });
        tb.add(btnExtremos);

        //Panel de controles 
        JPanel pnlControles = new JPanel();
        pnlControles.setLayout(null);
        pnlControles.setPreferredSize(new Dimension(pnlControles.getWidth(), 65));
        pnlControles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        pnlControles.setBorder(BorderFactory.createTitledBorder("Parametros  (formato: dd/MM/yyyy)"));

        JLabel lblDesde = new JLabel("Desde:");
        lblDesde.setBounds(10, 22, 50, 25);
        pnlControles.add(lblDesde);

        txtDesde = new JTextField("01/01/2024");
        txtDesde.setBounds(65, 22, 100, 25);
        pnlControles.add(txtDesde);

        JLabel lblHasta = new JLabel("Hasta:");
        lblHasta.setBounds(175, 22, 50, 25);
        pnlControles.add(lblHasta);

        txtHasta = new JTextField("31/03/2024");
        txtHasta.setBounds(230, 22, 100, 25);
        pnlControles.add(txtHasta);

        JLabel lblSep = new JLabel("|");
        lblSep.setForeground(Color.LIGHT_GRAY);
        lblSep.setBounds(345, 22, 15, 25);
        pnlControles.add(lblSep);

        JLabel lblFechaEsp = new JLabel("Fecha especifica:");
        lblFechaEsp.setBounds(365, 22, 120, 25);
        pnlControles.add(lblFechaEsp);

        txtFechaEspecifica = new JTextField("15/01/2024");
        txtFechaEspecifica.setBounds(490, 22, 100, 25);
        pnlControles.add(txtFechaEspecifica);

        // resultados
        pnlGrafica = new JPanel();
        JScrollPane spGrafica = new JScrollPane(pnlGrafica);

        pnlExtremos = new JPanel();
        JScrollPane spExtremos = new JScrollPane(pnlExtremos);

        tpResultados = new JTabbedPane();
        tpResultados.addTab("Grafica de Promedios", spGrafica);
        tpResultados.addTab("Ciudad Mas/Menos Calurosa", spExtremos);

        // Ensamblado principal
        JPanel pnlMain = new JPanel();
        pnlMain.setLayout(new BoxLayout(pnlMain, BoxLayout.Y_AXIS));
        pnlMain.add(pnlControles);
        pnlMain.add(tpResultados);

        getContentPane().add(tb, BorderLayout.NORTH);
        getContentPane().add(pnlMain, BorderLayout.CENTER);

        cargarDatos();
    }

    private void cargarDatos() {
        String ruta = System.getProperty("user.dir") + "/src/datos/Temperaturas.csv";
        datos = TemperaturaServicio.getDatos(ruta);
        System.out.println("Registros cargados: " + datos.size());
    }

    private LocalDate parsearFecha(String texto, String nombreCampo) {
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Fecha invalida en \"" + nombreCampo + "\": " + texto +
                    "\nUsa el formato dd/MM/yyyy  (ej: 15/01/2024)",
                    "Error de formato", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void btnGraficarClick() {
        LocalDate desde = parsearFecha(txtDesde.getText(), "Desde");
        LocalDate hasta = parsearFecha(txtHasta.getText(), "Hasta");
        if (desde == null || hasta == null) return;

        if (desde.isAfter(hasta)) {
            JOptionPane.showMessageDialog(this,
                    "La fecha 'Desde' no puede ser posterior a 'Hasta'.",
                    "Rango invalido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TemperaturaControlador.graficarPromedios(pnlGrafica, datos, desde, hasta);
        tpResultados.setSelectedIndex(0);
    }

    private void btnExtremosClick() {
        LocalDate fecha = parsearFecha(txtFechaEspecifica.getText(), "Fecha especifica");
        if (fecha == null) return;

        TemperaturaControlador.mostrarExtremos(pnlExtremos, datos, fecha);
        tpResultados.setSelectedIndex(1);
    }
}
