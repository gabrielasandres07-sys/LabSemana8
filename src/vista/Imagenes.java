/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author USER
 */
import javax.swing.*;
import java.awt.*;

public final class Imagenes {

    private Imagenes() { }

    public static ImageIcon escalar(byte[] bytes, int tamanio) {
        Image original = new ImageIcon(bytes).getImage();
        Image escalada = original.getScaledInstance(tamanio, tamanio, Image.SCALE_SMOOTH);
        return new ImageIcon(escalada);
    }
}