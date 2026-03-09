package model.simulation;

import model.entity.Machine;
import model.entity.Part;

public interface SimulationListener {

    void onPartArrived(Part part, Machine machine, double time);

    void onPartFinished(Part part, Machine machine, double time);

    void onLogEvent(String message, double time);
}
