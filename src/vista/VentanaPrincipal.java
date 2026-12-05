/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author USER
 */

import audio.Reproductor;
import modelo.Cancion;
import modelo.ListaReproduccion;
import persistencia.ArchivoBinario;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;


public class VentanaPrincipal extends JFrame {

    private static final int TAMANIO_IMAGEN = 250;
    private static final String[] COLUMNAS = {"#", "Nombre", "Artista", "Duración", "Género"};

    private final ListaReproduccion lista = new ListaReproduccion();
    private final ArchivoBinario archivo = new ArchivoBinario("playlist.dat");
    private final Reproductor reproductor = new Reproductor();

    private final DefaultTableModel modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;   
        }
    };
    private final JTable tabla = new JTable(modeloTabla);

    private final JLabel lblImagen = new JLabel("Sin imagen", SwingConstants.CENTER);
    private final JLabel lblNombre = new JLabel("Ninguna canción seleccionada");
    private final JLabel lblArtista = new JLabel(" ");
    private final JLabel lblGenero = new JLabel(" ");
    private final JLabel lblEstado = new JLabel("Estado: Detenido");
    private final JProgressBar barraProgreso = new JProgressBar();
    private final JLabel lblTiempo = new JLabel("00:00 / 00:00");

    private final Timer temporizador = new Timer(500, e -> actualizarProgreso());

    public VentanaPrincipal() {
        super("Reproductor de Música");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearPanelInfo(), BorderLayout.WEST);
        add(crearPanelLista(), BorderLayout.CENTER);
        add(crearPanelControles(), BorderLayout.SOUTH);

        cargarLista();
        temporizador.start();

        setSize(900, 480);
        setMinimumSize(new Dimension(800, 420));
        setLocationRelativeTo(null);
    }

   

    private JPanel crearPanelInfo() {
        lblImagen.setPreferredSize(new Dimension(TAMANIO_IMAGEN, TAMANIO_IMAGEN));
        lblImagen.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblImagen.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 15f));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(lblImagen);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblNombre);
        panel.add(lblArtista);
        panel.add(lblGenero);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblEstado);
        return panel;
    }

    private JScrollPane crearPanelLista() {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);
        tabla.getColumnModel().getColumn(3).setMaxWidth(80);

        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && seleccionar()) {
                    play();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Lista de reproducción"));
        return scroll;
    }

    private JPanel crearPanelControles() {
        JPanel progreso = new JPanel(new BorderLayout(10, 0));
        progreso.add(barraProgreso, BorderLayout.CENTER);
        progreso.add(lblTiempo, BorderLayout.EAST);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        botones.add(crearBoton("▶ Play", e -> play()));
        botones.add(crearBoton("⏸ Pause", e -> pause()));
        botones.add(crearBoton("⏹ Stop", e -> stop()));
        botones.add(Box.createHorizontalStrut(20));
        botones.add(crearBoton("➕ Add", e -> agregar()));
        botones.add(crearBoton("✔ Select", e -> seleccionar()));
        botones.add(crearBoton("✖ Remove", e -> eliminar()));

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.add(progreso, BorderLayout.NORTH);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private JButton crearBoton(String texto, java.awt.event.ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setFocusPainted(false);
        boton.addActionListener(accion);
        return boton;
    }

    

    private void play() {
        int fila = tabla.getSelectedRow();
        if (fila != -1 && lista.obtener(fila) != reproductor.getActual()) {
            if (!seleccionar()) return;
        }
        if (reproductor.getActual() == null) {
            mostrarAviso("Selecciona una canción de la lista.");
            return;
        }
        reproductor.play();
        actualizarEstado();
    }

    private void pause() {
        reproductor.pause();
        actualizarEstado();
    }

    private void stop() {
        reproductor.stop();
        actualizarEstado();
        actualizarProgreso();
    }

   
    private void agregar() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Elegir canción");
        selector.setFileFilter(new FileNameExtensionFilter("Audio (wav, aiff, au)", "wav", "aiff", "aif", "au"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivoAudio = selector.getSelectedFile();
        long duracion;
        try {
            duracion = Reproductor.calcularDuracion(archivoAudio);
        } catch (Exception ex) {
            mostrarError("El archivo no es un audio compatible (usa WAV).\n" + ex.getMessage());
            return;
        }

        Cancion nueva = new DialogoAgregar(this, archivoAudio, duracion).mostrar();
        if (nueva == null) {
            return;   
        }
        lista.agregar(nueva);
        refrescarTabla();
        guardarLista();
        int ultima = lista.tamanio() - 1;
        tabla.setRowSelectionInterval(ultima, ultima);
    }

    private boolean seleccionar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            mostrarAviso("Selecciona una canción de la lista.");
            return false;
        }
        Cancion cancion = lista.obtener(fila);
        try {
            reproductor.cargar(cancion);
        } catch (Exception ex) {
            mostrarError("No se pudo abrir la canción:\n" + cancion.getRutaArchivo() + "\n" + ex.getMessage());
            return false;
        }
        mostrarCancion(cancion);
        actualizarEstado();
        actualizarProgreso();
        return true;
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            mostrarAviso("Selecciona la canción que quieres eliminar.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar \"" + lista.obtener(fila).getNombre() + "\" de la lista?","Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        Cancion eliminada = lista.eliminar(fila);
        if (eliminada == reproductor.getActual()) {
            reproductor.cerrar();
            limpiarCancion();
            actualizarEstado();
            actualizarProgreso();
        }
        refrescarTabla();
        guardarLista();
    }

  
    private void cargarLista() {
        try {
            lista.reemplazarTodo(archivo.cargar());
        } catch (Exception ex) {
            mostrarError("No se pudo leer la lista guardada:\n" + ex.getMessage());
        }
        refrescarTabla();
    }

    private void guardarLista() {
        try {
            archivo.guardar(lista.getCanciones());
        } catch (Exception ex) {
            mostrarError("No se pudo guardar la lista:\n" + ex.getMessage());
        }
    }
    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        for (int i = 0; i < lista.tamanio(); i++) {
            Cancion c = lista.obtener(i);
            modeloTabla.addRow(new Object[]{
                i + 1, c.getNombre(), c.getArtista(), c.getDuracionTexto(), c.getGenero()
            });
        }
    }

    private void mostrarCancion(Cancion cancion) {
        lblNombre.setText(cancion.getNombre());
        lblArtista.setText("Artista: " + cancion.getArtista());
        lblGenero.setText("Género: " + cancion.getGenero());
        if (cancion.getImagen() != null) {
            lblImagen.setText(null);
            lblImagen.setIcon(Imagenes.escalar(cancion.getImagen(), TAMANIO_IMAGEN));
        }
    }

    private void limpiarCancion() {
        lblNombre.setText("Ninguna canción seleccionada");
        lblArtista.setText(" ");
        lblGenero.setText(" ");
        lblImagen.setIcon(null);
        lblImagen.setText("Sin imagen");
    }

    private void actualizarEstado() {
        String texto = switch (reproductor.getEstado()) {
            case REPRODUCIENDO -> "Reproduciendo";
            case PAUSADO -> "Pausado";
            default -> "Detenido";
        };
        lblEstado.setText("Estado: " + texto);
    }

    private void actualizarProgreso() {
        if (reproductor.terminoCancion()) {
            reproductor.stop();
            actualizarEstado();
        }
        long posicion = reproductor.getPosicionSegundos();
        long duracion = reproductor.getDuracionSegundos();
        barraProgreso.setMaximum((int) Math.max(duracion, 1));
        barraProgreso.setValue((int) posicion);
        lblTiempo.setText(Cancion.formatearTiempo(posicion) + " / " + Cancion.formatearTiempo(duracion));
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}