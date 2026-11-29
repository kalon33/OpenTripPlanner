package org.opentripplanner.service.realtimevehicles.model;

import org.opentripplanner.transit.model.timetable.OccupancyStatus;

/**
 * Details about a single carriage of a realtime vehicle, as published through the GTFS-RT
 * {@code multi_carriage_details} field. The first carriage in the direction of travel has
 * {@code carriageSequence} 1.
 */
public record CarriageDetails(
  String id,
  String label,
  OccupancyStatus occupancyStatus,
  Integer occupancyPercentage,
  Integer carriageSequence
) {}
