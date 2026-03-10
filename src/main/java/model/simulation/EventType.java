package model.simulation;

/**
 * Enumeration of event types in the discrete-event simulation.
 * Event types are defined by the requirements of the simulation model.
 */
public enum EventType {
    /** Part finishes processing at a machine */
    FINISH,

    /** New part arrives in the system */
    ARRIVAL,

    /** Heat treatment batch timeout (max wait time exceeded) */
    HEAT_TIMEOUT
    ;
}
