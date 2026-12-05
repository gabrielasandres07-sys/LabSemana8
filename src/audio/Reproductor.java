/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package audio;

/**
 *
 * @author USER
 */

import modelo.Cancion;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;


public class Reproductor {

    public enum Estado { DETENIDO, REPRODUCIENDO, PAUSADO }

    private Clip clip;
    private Cancion actual;
    private Estado estado = Estado.DETENIDO;

    public void cargar(Cancion cancion)throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        cerrar();
        AudioInputStream audio = abrirAudio(new File(cancion.getRutaArchivo()));
        clip = AudioSystem.getClip();
        clip.open(audio);
        actual = cancion;
        estado = Estado.DETENIDO;
    }

    public void play() {
        if (clip == null)
            return;
        if (estaAlFinal()) {
            clip.setFramePosition(0);
        }
        clip.start();
        estado = Estado.REPRODUCIENDO;
    }

    public void pause() {
        if (clip != null && estado == Estado.REPRODUCIENDO) {
            clip.stop();
            estado = Estado.PAUSADO;
        }
    }

    public void stop() {
        if (clip == null) return;
        clip.stop();
        clip.setFramePosition(0);
        estado = Estado.DETENIDO;
    }

    public void cerrar() {
        if (clip != null) {
            clip.stop();
            clip.close();
        }
        clip = null;
        actual = null;
        estado = Estado.DETENIDO;
    }

    public boolean terminoCancion() {
        return clip != null && estado == Estado.REPRODUCIENDO && !clip.isRunning() && estaAlFinal();
    }

    private boolean estaAlFinal() {
        return clip.getFramePosition() >= clip.getFrameLength() - 1;
    }

    public long getPosicionSegundos() {
        return clip == null ? 0 : clip.getMicrosecondPosition() / 1_000_000;
    }

    public long getDuracionSegundos() {
        return clip == null ? 0 : clip.getMicrosecondLength() / 1_000_000;
    }

    public Cancion getActual() {
        return actual;
    }
    public Estado getEstado() {
        return estado; 
    }

    public static long calcularDuracion(File archivo)throws UnsupportedAudioFileException, IOException {
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(archivo)) {
            AudioFormat formato = audio.getFormat();
            long frames = audio.getFrameLength();
            if (frames <= 0 || formato.getFrameRate() <= 0) return 0;
            return Math.round(frames / formato.getFrameRate());
        }
    }

    private static AudioInputStream abrirAudio(File archivo)throws UnsupportedAudioFileException, IOException {
        AudioInputStream original = AudioSystem.getAudioInputStream(archivo);
        AudioFormat base = original.getFormat();
        AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,base.getSampleRate(), 16, base.getChannels(),base.getChannels() * 2, base.getSampleRate(), false);
        if (base.matches(pcm) || !AudioSystem.isConversionSupported(pcm, base)) {
            return original;
        }
        return AudioSystem.getAudioInputStream(pcm, original);
    }
}
