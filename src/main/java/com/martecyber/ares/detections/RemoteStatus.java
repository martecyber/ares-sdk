package com.martecyber.ares.detections;

/** State of a detection's record in the source tool, normalised to what Ares can represent. Each
 *  plugin maps its own vocabulary to and from these. */
public enum RemoteStatus {
    /** Still open in the source. */
    ACTIVE,
    /** Remediated. */
    FIXED,
    /** False positive. */
    NOT_AFFECTED,
    /** Risk accepted / deliberately ignored. */
    IGNORED
}
