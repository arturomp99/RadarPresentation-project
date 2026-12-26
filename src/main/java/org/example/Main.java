package org.example;

import antenna.AntennaBeast;
import org.example.GraphicalComponents.MapCanvas;
import org.example.GraphicalComponents.TrafficCollection;
import org.example.Traffic.PlotTrafficListener;

import javax.swing.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainForm mainForm = MainForm.getInstance();
            MapCanvas mapCanvas = mainForm.getMapCanvas();

            TrafficCollection trafficCollection = new TrafficCollection();

            PlotTrafficListener plotTrafficListener = new PlotTrafficListener(trafficCollection);

            mainForm.show();

            new AntennaBeast("158.42.40.45", 10003, "TCP", null, plotTrafficListener);
        });
    }

    // En enaire aip
    // En ENR 3.2

    // Se puede dibujar mapas con openmap
    // Habra que obtener los mapas
    //  - Desde NOAA
    //  - Desde https://aip.enaire.es/AIP/#ENR%203
    //  - Desde eurocontrol
    //  - https://insignia.enaire.es/
    //  Preguntar a Angel Rodas


    // Cuales son los datos disponibles de un avión?
    // Abrir TrafficGenerator
    //  - En Traffic estan todos los atributos de un trFICO
    //  - En TrafficBeast estan los especificos de una antena Beast
    //  - No todos los aviones envian todos los datos

    // Pintar el TMA valencia
    // Pintar los puntos de entrada
    // Las aerovias (rutas STAR) desde los puntos de entrada a los IAFs
    // Identificar si una aeronave está siguiendo una aerovía e identificar la aerovía
    // Identificar el destino de las aeronaves
    // Desde la velocidad de tierra se puede estimar cuando llegará la aeronave y se puede ordenar


    // --- PARA EL EXAMEN ---
    // Problemas de consumo de combustible
    // Problemas de indice de coste
    // En el tema de automatizacion del vuelo, el problema de la diapositiva 73, diapo 73
    // En el tema de FMS-08, el problema de la diapo 89
    // En el tema 0, el problema de la diapo 54

    // Seran 3 problemas

}
