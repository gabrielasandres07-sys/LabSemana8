/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

/**
 *
 * @author USER
 */
import modelo.Cancion;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ArchivoBinario {

    private final File archivo;

    public ArchivoBinario(String ruta) {
        this.archivo = new File(ruta);
    }

    public void guardar(List<Cancion> canciones) throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream( new BufferedOutputStream(new FileOutputStream(archivo)))) {
            salida.writeInt(canciones.size());
            for (Cancion c : canciones) {
                salida.writeObject(c);
            }
        }
    }

    public List<Cancion> cargar() throws IOException, ClassNotFoundException {
        List<Cancion> canciones = new ArrayList<>();
        if (!archivo.exists()) {
            return canciones;
        }
        try (ObjectInputStream entrada = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(archivo)))) {
            int cantidad = entrada.readInt();
            for (int i = 0; i < cantidad; i++) {
                canciones.add((Cancion) entrada.readObject());
            }
        }
        return canciones;
    }
}