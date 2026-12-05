/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author USER
 */

import modelo.Cancion;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;


public class DialogoAgregar extends JDialog {

    private static final String[] GENEROS = {"Pop", "Rock", "Reggaetón", "Salsa", "Bachata", "Electrónica", "Hip Hop", "Jazz", "Clásica", "Balada", "Otro"};
    private static final int TAMANIO_PREVIEW = 120;

    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtArtista = new JTextField(20);
    private final JComboBox<String> cmbGenero = new JComboBox<>(GENEROS);
    private final JLabel lblImagen = new JLabel("Sin imagen", SwingConstants.CENTER);

    private final File archivoAudio;
    private final long duracionSegundos;
    private byte[] imagen;
    private Cancion cancion;   

    public DialogoAgregar(Frame padre, File archivoAudio, long duracionSegundos) {
        super(padre, "Agregar canción", true);  
        this.archivoAudio = archivoAudio;
        this.duracionSegundos = duracionSegundos;

        txtNombre.setText(quitarExtension(archivoAudio.getName()));
        cmbGenero.setEditable(true);   
        lblImagen.setPreferredSize(new Dimension(TAMANIO_PREVIEW, TAMANIO_PREVIEW));
        lblImagen.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        setLayout(new BorderLayout(10, 10));
        add(crearFormulario(), BorderLayout.CENTER);
        add(crearBotones(), BorderLayout.SOUTH);
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        pack();
        setResizable(false);
        setLocationRelativeTo(padre);
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        agregarFila(panel, c, 0, "Nombre:", txtNombre);
        agregarFila(panel, c, 1, "Artista:", txtArtista);
        agregarFila(panel, c, 2, "Género:", cmbGenero);
        agregarFila(panel, c, 3, "Duración:", new JLabel(Cancion.formatearTiempo(duracionSegundos)));

        JButton btnImagen = new JButton("Elegir imagen...");
        btnImagen.addActionListener(e -> elegirImagen());
        agregarFila(panel, c, 4, "Imagen:", btnImagen);

        c.gridx = 1;
        c.gridy = 5;
        panel.add(lblImagen, c);
        return panel;
    }

    private void agregarFila(JPanel panel, GridBagConstraints c, int fila,String etiqueta, JComponent campo) {
        c.gridx = 0;
        c.gridy = fila;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = 1;
        panel.add(campo, c);
    }

    private JPanel crearBotones() {
        JButton btnAceptar = new JButton("Aceptar");
        JButton btnCancelar = new JButton("Cancelar");
        btnAceptar.addActionListener(e -> aceptar());
        btnCancelar.addActionListener(e -> dispose());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.add(btnAceptar);
        panel.add(btnCancelar);
        return panel;
    }

    private void elegirImagen() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            imagen = Files.readAllBytes(selector.getSelectedFile().toPath());
            lblImagen.setText(null);
            lblImagen.setIcon(Imagenes.escalar(imagen, TAMANIO_PREVIEW));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo leer la imagen: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aceptar() {
        String nombre = txtNombre.getText().trim();
        String artista = txtArtista.getText().trim();
        Object generoElegido = cmbGenero.getSelectedItem();
        String genero = generoElegido == null ? "" : generoElegido.toString().trim();

        if (nombre.isEmpty() || artista.isEmpty() || genero.isEmpty()) {
            mostrarAviso("Completa el nombre, el artista y el género.");
            return;
        }
        if (imagen == null) {
            mostrarAviso("Elige una imagen para la canción.");
            return;
        }
        cancion = new Cancion(nombre, artista, duracionSegundos, genero,
                archivoAudio.getAbsolutePath(), imagen);
        dispose();
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Faltan datos", JOptionPane.WARNING_MESSAGE);
    }

    private static String quitarExtension(String nombreArchivo) {
        int punto = nombreArchivo.lastIndexOf('.');
        return punto > 0 ? nombreArchivo.substring(0, punto) : nombreArchivo;
    }

    
    public Cancion mostrar() {
        setVisible(true);   
        return cancion;
    }
}