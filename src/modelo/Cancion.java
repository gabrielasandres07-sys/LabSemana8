/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USER
 */
import java.io.Serializable;

public class Cancion implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private String artista;
    private long duracionSegundos;
    private String genero;
    private String rutaArchivo;
    private byte[] imagen;   

    public Cancion(String nombre, String artista, long duracionSegundos,String genero, String rutaArchivo, byte[] imagen) {
        this.nombre = nombre;
        this.artista = artista;
        this.duracionSegundos = duracionSegundos;
        this.genero = genero;
        this.rutaArchivo = rutaArchivo;
        this.imagen = imagen;
    }

    public String getNombre() { 
        return nombre; }
    public String getArtista() {
        return artista; }
    public long getDuracionSegundos() { 
        return duracionSegundos; }
    public String getGenero() { 
        return genero; }
    public String getRutaArchivo() { 
        return rutaArchivo; }
    public byte[] getImagen() { 
        return imagen; }

    public String getDuracionTexto() {
        return formatearTiempo(duracionSegundos);
    }
    public static String formatearTiempo(long segundos) {
        return String.format("%02d:%02d", segundos / 60, segundos % 60);
    }

    @Override
    public String toString() {
        return nombre + " - " + artista;
    }
}