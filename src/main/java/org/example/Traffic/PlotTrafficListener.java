package org.example.Traffic;

import org.example.GraphicalComponents.TrafficCollection;
import org.example.GraphicalComponents.TrafficPlot;
import traffic.Traffic;

public class PlotTrafficListener implements traffic.TrafficListener {
    private TrafficCollection trafficCollection;

    public PlotTrafficListener(TrafficCollection trafficCollection) {
        this.trafficCollection = trafficCollection;
    }

    @Override
    public void putTraffic(Traffic traffic) {
        this.trafficCollection.put(traffic.getICAO24(), new TrafficPlot(traffic));
    }

    @Override
    public void updateTraffic(Traffic traffic) {
        // TODO: Check if An update can also be the first event with a usable position for an aircraft.
       this.trafficCollection.compute(traffic.getICAO24(), (key, old) -> {
           if (old == null) {
               // First time the radar sees this aircraft
               return new TrafficPlot(traffic);
           }
           // TODO: Update the traffic, it can be merged with the old reading so that no info is lost if less info is sent
           return new TrafficPlot(traffic);
       });
    }

    @Override
    public void removeTraffic(Traffic traffic) {
        if (traffic == null) {
            return;
        }
        trafficCollection.remove(traffic.getICAO24());
    }

    @Override
    public void stop() {
        // No Swing resources are owned by the listener; the antenna has stopped sending events.
    }
}
