/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USER
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ListaReproduccion {

    private final List<Cancion> canciones = new ArrayList<>();

    public void agregar(Cancion cancion) {
        canciones.add(cancion);
    }

    public Cancion eliminar(int indice) {
        return canciones.remove(indice);
    }

    public Cancion obtener(int indice) {
        return canciones.get(indice);
    }

    public int tamanio() {
        return canciones.size();
    }

    public boolean estaVacia() {
        return canciones.isEmpty();
    }
    public List<Cancion> getCanciones() {
        return Collections.unmodifiableList(canciones);
    }
    public void reemplazarTodo(List<Cancion> nuevas) {
        canciones.clear();
        canciones.addAll(nuevas);
    }
}