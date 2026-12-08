package org.opentripplanner.updater.trip.gtfs.model;

import com.google.transit.realtime.GtfsRealtime;
import com.google.transit.realtime.GtfsRealtime.TripDescriptor.ScheduleRelationship;
import java.text.ParseException;
import java.util.regex.Pattern;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.DateTimeException;
import java.util.Optional;
import org.opentripplanner.updater.spi.UpdateErrorType;
import org.opentripplanner.updater.spi.UpdateException;
import org.opentripplanner.utils.lang.StringUtils;
import org.opentripplanner.utils.time.ServiceDateUtils;
import org.opentripplanner.utils.time.TimeUtils;

/**
 * Specify which trip a real-time update applies and how it should be applied.
 */
public class TripDescriptor {

  public static final DateTimeFormatter GTFS_LOCAL_TIME_FORMATTER = DateTimeFormatter.ofPattern(
    "[HH:mm:ss][HH:mm]"
  );

  /** HH:MM[:SS] with up to two-digit hours, which GTFS-RT allows at or past 24. */
  private static final Pattern START_TIME_PATTERN = Pattern.compile(
    "^[0-9]{1,2}:[0-9]{2}(?::[0-9]{2})?$"
  );
  private final GtfsRealtime.TripDescriptor tripDescriptor;

  TripDescriptor(GtfsRealtime.TripDescriptor tripDescriptor) {
    this.tripDescriptor = tripDescriptor;
  }

  Optional<String> routeId() {
    return tripDescriptor.hasRouteId()
      ? Optional.of(tripDescriptor.getRouteId())
      : Optional.empty();
  }

  Optional<LocalDate> startDate() {
    try {
      return tripDescriptor.hasStartDate()
        ? Optional.of(ServiceDateUtils.parseString(tripDescriptor.getStartDate()))
        : Optional.empty();
    } catch (ParseException e) {
      throw UpdateException.of(UpdateErrorType.INVALID_INPUT_STRUCTURE);
    }
  }

  Optional<LocalTime> startTime() {
    try {
      if (tripDescriptor.hasStartTime() && StringUtils.hasValue(tripDescriptor.getStartTime())) {
        var text = tripDescriptor.getStartTime();
        // GTFS-RT allows start_time at or past 24:00:00 for trips running
        // past midnight, which LocalTime.parse rejects (seen live
        // 2026-12-08: "24:41:20"). Reject anything but HH:MM[:SS], parse
        // as seconds of day and wrap into the day.
        if (!START_TIME_PATTERN.matcher(text).matches()) {
          throw UpdateException.of(UpdateErrorType.INVALID_INPUT_STRUCTURE);
        }
        return Optional.of(LocalTime.ofSecondOfDay(Math.floorMod(TimeUtils.time(text), 86_400)));
      }
      return Optional.empty();
    } catch (DateTimeException | NumberFormatException _) {
      throw UpdateException.of(UpdateErrorType.INVALID_INPUT_STRUCTURE);
    }
  }

  ScheduleRelationship scheduleRelationship() {
    return tripDescriptor.hasScheduleRelationship()
      ? tripDescriptor.getScheduleRelationship()
      : ScheduleRelationship.SCHEDULED;
  }

  Optional<String> tripId() {
    return tripDescriptor.hasTripId()
      ? Optional.of(tripDescriptor.getTripId()).filter(StringUtils::hasValue)
      : Optional.empty();
  }

  GtfsRealtime.TripDescriptor original() {
    return tripDescriptor;
  }
}
