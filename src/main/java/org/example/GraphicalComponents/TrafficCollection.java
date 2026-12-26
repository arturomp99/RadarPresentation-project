package org.example.GraphicalComponents;

import java.util.concurrent.ConcurrentHashMap;

/** Stores the Swing plot component for each aircraft ICAO address. */
public class TrafficCollection extends ConcurrentHashMap<String, TrafficPlot> {
    //    HashMap: localiza, actualiza y elimina un avión por su ID en $O(1)$ de media.
    //    Versión concurrente: el hilo del radar puede escribir mientras la interfaz lee.
    //    Objetos inmutables (record): la interfaz nunca ve un avión a medio actualizar.

}
