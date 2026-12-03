package com.serviciotecnico;

/**
 * Punto de entrada. Se usa una clase que NO extiende Application para que
 * el proyecto (no modular) arranque desde IntelliJ sin configurar --module-path.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
