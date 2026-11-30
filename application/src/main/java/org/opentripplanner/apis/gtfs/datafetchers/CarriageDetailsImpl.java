package org.opentripplanner.apis.gtfs.datafetchers;

import graphql.schema.DataFetcher;
import graphql.schema.DataFetchingEnvironment;
import org.opentripplanner.apis.gtfs.generated.GraphQLDataFetchers;
import org.opentripplanner.apis.gtfs.generated.GraphQLTypes;
import org.opentripplanner.service.realtimevehicles.model.CarriageDetails;

public class CarriageDetailsImpl implements GraphQLDataFetchers.GraphQLCarriageDetails {

  @Override
  public DataFetcher<Integer> carriageSequence() {
    return env -> getSource(env).carriageSequence();
  }

  @Override
  public DataFetcher<String> id() {
    return env -> getSource(env).id();
  }

  @Override
  public DataFetcher<String> label() {
    return env -> getSource(env).label();
  }

  @Override
  public DataFetcher<Integer> occupancyPercentage() {
    return env -> getSource(env).occupancyPercentage();
  }

  @Override
  public DataFetcher<GraphQLTypes.GraphQLOccupancyStatus> occupancyStatus() {
    return env -> {
      var occupancyStatus = getSource(env).occupancyStatus();
      if (occupancyStatus == null) {
        return null;
      }
      return switch (occupancyStatus) {
        case NO_DATA_AVAILABLE -> GraphQLTypes.GraphQLOccupancyStatus.NO_DATA_AVAILABLE;
        case EMPTY -> GraphQLTypes.GraphQLOccupancyStatus.EMPTY;
        case MANY_SEATS_AVAILABLE -> GraphQLTypes.GraphQLOccupancyStatus.MANY_SEATS_AVAILABLE;
        case FEW_SEATS_AVAILABLE -> GraphQLTypes.GraphQLOccupancyStatus.FEW_SEATS_AVAILABLE;
        case STANDING_ROOM_ONLY -> GraphQLTypes.GraphQLOccupancyStatus.STANDING_ROOM_ONLY;
        case CRUSHED_STANDING_ROOM_ONLY -> GraphQLTypes.GraphQLOccupancyStatus.CRUSHED_STANDING_ROOM_ONLY;
        case FULL -> GraphQLTypes.GraphQLOccupancyStatus.FULL;
        case NOT_ACCEPTING_PASSENGERS -> GraphQLTypes.GraphQLOccupancyStatus.NOT_ACCEPTING_PASSENGERS;
      };
    };
  }

  private CarriageDetails getSource(DataFetchingEnvironment environment) {
    return environment.getSource();
  }
}
