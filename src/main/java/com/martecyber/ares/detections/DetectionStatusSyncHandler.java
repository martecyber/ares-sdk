package com.martecyber.ares.detections;

/**
 * Plugin extension point: writes a status change made in Ares back to the source tool. Declare
 * implementations in {@code META-INF/services/com.martecyber.ares.detections.DetectionStatusSyncHandler}.
 *
 * <p>Only called for detections ingested with a {@link RemoteRecord} and an integration id, and
 * only when the target differs from the record's last known status.
 */
public interface DetectionStatusSyncHandler {

    /** The {@code sourceType} this plugin ingests its detections under. */
    String sourceType();

    /**
     * @return the record's {@link RemoteRecord#scope()} after the change
     * @throws Exception when the source did not accept the change; the message is shown to the user
     */
    String push(Long integrationId, RemoteRecord record, RemoteStatus target) throws Exception;
}
