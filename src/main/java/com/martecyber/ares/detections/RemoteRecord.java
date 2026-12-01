package com.martecyber.ares.detections;

/**
 * The source tool's own record behind a detection.
 *
 * @param externalId the record's id in the source tool
 * @param scope      opaque, plugin-defined location of the record (e.g. an "archived" collection
 *                   with its own endpoints); null when the source has only one
 * @param status     the record's status as last known
 */
public record RemoteRecord(String externalId, String scope, RemoteStatus status) {}
