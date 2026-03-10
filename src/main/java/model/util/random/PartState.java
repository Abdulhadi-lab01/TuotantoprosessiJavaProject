package model.util.random;

/**
 * Enumeration of possible quality control outcomes for a part.
 * Represents the final state of a part after quality inspection.
 */
public enum PartState {
    /** Part passed quality control and is accepted */
    Accepting,

    /** Part failed quality control and is sent to trash (scrapped) */
    ToTrash,

    /** Part failed quality control but can be recycled/reworked */
    Recycle,
}
