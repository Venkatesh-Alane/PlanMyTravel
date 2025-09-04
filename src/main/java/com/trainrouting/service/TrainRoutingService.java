package com.trainrouting.service;

import com.trainrouting.dto.RouteSearchRequest;
import com.trainrouting.dto.RouteSearchResponse;
import com.trainrouting.dto.RouteSearchResponse.Journey;
import com.trainrouting.dto.RouteSearchResponse.TrainSegment;
import com.trainrouting.entity.Station;
import com.trainrouting.entity.TrainRoute;
import com.trainrouting.repository.StationRepository;
import com.trainrouting.repository.TrainRouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TrainRoutingService {

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private TrainRouteRepository trainRouteRepository;

    public RouteSearchResponse findRoutes(RouteSearchRequest request) {
        // Find source and destination stations
        Optional<Station> sourceStation = stationRepository.findByStationCode(request.getSourceStationCode());
        Optional<Station> destinationStation = stationRepository.findByStationCode(request.getDestinationStationCode());

        if (!sourceStation.isPresent() || !destinationStation.isPresent()) {
            return new RouteSearchResponse(new ArrayList<>(), "Invalid station codes", 0);
        }

        List<Journey> allJourneys = new ArrayList<>();

        // 1. Find direct trains
        List<Journey> directJourneys = findDirectTrains(sourceStation.get(), destinationStation.get(), request);
        allJourneys.addAll(directJourneys);

        // 2. Find connecting trains (if maxConnections > 0)
        if (request.getMaxConnections() > 0) {
            List<Journey> connectingJourneys = findConnectingTrains(
                sourceStation.get(), destinationStation.get(), request);
            allJourneys.addAll(connectingJourneys);
        }

        // 3. Filter by cost if specified
        if (request.getMaxCost() != null) {
            allJourneys = allJourneys.stream()
                .filter(journey -> journey.getTotalCost().compareTo(request.getMaxCost()) <= 0)
                .collect(Collectors.toList());
        }

        // 4. Sort by total cost and then by number of connections
        allJourneys.sort(Comparator
            .comparing(Journey::getTotalCost)
            .thenComparing(Journey::getNumberOfConnections));

        String summary = String.format("Found %d routes from %s to %s", 
            allJourneys.size(), request.getSourceStationCode(), request.getDestinationStationCode());

        return new RouteSearchResponse(allJourneys, summary, allJourneys.size());
    }

    private List<Journey> findDirectTrains(Station source, Station destination, RouteSearchRequest request) {
        List<Journey> directJourneys = new ArrayList<>();
        
        // Get all trains that pass through both stations
        List<TrainRoute> directRoutes = trainRouteRepository.findDirectTrainsBetweenStations(
            source.getId(), destination.getId());
        
        // Group by train
        Map<Long, List<TrainRoute>> routesByTrain = directRoutes.stream()
            .collect(Collectors.groupingBy(route -> route.getTrain().getId()));
        
        for (Map.Entry<Long, List<TrainRoute>> entry : routesByTrain.entrySet()) {
            List<TrainRoute> trainRoutes = entry.getValue();
            trainRoutes.sort(Comparator.comparing(TrainRoute::getSequenceNumber));
            
            TrainRoute sourceRoute = trainRoutes.stream()
                .filter(route -> route.getStation().getId().equals(source.getId()))
                .findFirst().orElse(null);
                
            TrainRoute destinationRoute = trainRoutes.stream()
                .filter(route -> route.getStation().getId().equals(destination.getId()))
                .findFirst().orElse(null);
            
            if (sourceRoute != null && destinationRoute != null && 
                sourceRoute.getSequenceNumber() < destinationRoute.getSequenceNumber()) {
                
                BigDecimal fare = calculateFare(sourceRoute, destinationRoute, request.getPreferredClass());
                if (fare != null) {
                    TrainSegment segment = createTrainSegment(sourceRoute, destinationRoute, fare, request.getPreferredClass());
                    LocalTime duration = calculateDuration(sourceRoute.getDepartureTime(), destinationRoute.getArrivalTime());
                    
                    Journey journey = new Journey(
                        Arrays.asList(segment), 
                        fare, 
                        duration, 
                        0, 
                        "DIRECT"
                    );
                    directJourneys.add(journey);
                }
            }
        }
        
        return directJourneys;
    }

    private List<Journey> findConnectingTrains(Station source, Station destination, RouteSearchRequest request) {
        List<Journey> connectingJourneys = new ArrayList<>();
        
        // Find all stations that can serve as intermediate points
        List<Station> allStations = stationRepository.findAll();
        
        for (Station intermediate : allStations) {
            if (intermediate.getId().equals(source.getId()) || intermediate.getId().equals(destination.getId())) {
                continue;
            }
            
            // Find routes from source to intermediate
            List<Journey> firstLeg = findDirectTrains(source, intermediate, request);
            
            // Find routes from intermediate to destination
            List<Journey> secondLeg = findDirectTrains(intermediate, destination, request);
            
            // Combine compatible journeys
            for (Journey first : firstLeg) {
                for (Journey second : secondLeg) {
                    if (isCompatibleConnection(first, second)) {
                        Journey combinedJourney = combineJourneys(first, second);
                        if (combinedJourney.getNumberOfConnections() <= request.getMaxConnections()) {
                            connectingJourneys.add(combinedJourney);
                        }
                    }
                }
            }
        }
        
        // For multi-hop connections (if maxConnections > 1), we can recursively find more connections
        if (request.getMaxConnections() > 1) {
            connectingJourneys.addAll(findMultiHopConnections(source, destination, request, 2));
        }
        
        return connectingJourneys;
    }

    private List<Journey> findMultiHopConnections(Station source, Station destination, 
                                                RouteSearchRequest request, int currentHops) {
        if (currentHops > request.getMaxConnections()) {
            return new ArrayList<>();
        }
        
        List<Journey> multiHopJourneys = new ArrayList<>();
        List<Station> allStations = stationRepository.findAll();
        
        for (Station intermediate : allStations) {
            if (intermediate.getId().equals(source.getId()) || intermediate.getId().equals(destination.getId())) {
                continue;
            }
            
            // Find direct routes to intermediate
            List<Journey> firstLeg = findDirectTrains(source, intermediate, request);
            
            // Recursively find routes from intermediate to destination
            RouteSearchRequest intermediateRequest = new RouteSearchRequest();
            intermediateRequest.setSourceStationCode(intermediate.getStationCode());
            intermediateRequest.setDestinationStationCode(destination.getStationCode());
            intermediateRequest.setMaxConnections(request.getMaxConnections() - 1);
            intermediateRequest.setMaxCost(request.getMaxCost());
            intermediateRequest.setPreferredClass(request.getPreferredClass());
            
            List<Journey> remainingLeg = findConnectingTrains(intermediate, destination, intermediateRequest);
            
            // Combine compatible journeys
            for (Journey first : firstLeg) {
                for (Journey remaining : remainingLeg) {
                    if (isCompatibleConnection(first, remaining)) {
                        Journey combinedJourney = combineJourneys(first, remaining);
                        if (combinedJourney.getNumberOfConnections() <= request.getMaxConnections()) {
                            multiHopJourneys.add(combinedJourney);
                        }
                    }
                }
            }
        }
        
        return multiHopJourneys;
    }

    private boolean isCompatibleConnection(Journey first, Journey second) {
        // Check if there's enough time for connection (minimum 30 minutes)
        TrainSegment lastSegmentFirst = first.getSegments().get(first.getSegments().size() - 1);
        TrainSegment firstSegmentSecond = second.getSegments().get(0);
        
        LocalTime arrivalTime = lastSegmentFirst.getArrivalTime();
        LocalTime departureTime = firstSegmentSecond.getDepartureTime();
        
        // Simple time difference check (this could be enhanced for day changes)
        long minutesDifference = ChronoUnit.MINUTES.between(arrivalTime, departureTime);
        return minutesDifference >= 30; // Minimum 30 minutes for connection
    }

    private Journey combineJourneys(Journey first, Journey second) {
        List<TrainSegment> combinedSegments = new ArrayList<>();
        combinedSegments.addAll(first.getSegments());
        combinedSegments.addAll(second.getSegments());
        
        BigDecimal totalCost = first.getTotalCost().add(second.getTotalCost());
        int totalConnections = first.getNumberOfConnections() + second.getNumberOfConnections() + 1;
        
        // Calculate total travel time (simplified)
        LocalTime totalTime = first.getTotalTravelTime();
        if (second.getTotalTravelTime() != null) {
            totalTime = totalTime.plusHours(second.getTotalTravelTime().getHour())
                               .plusMinutes(second.getTotalTravelTime().getMinute());
        }
        
        String journeyType = totalConnections == 1 ? "ONE_CONNECTION" : "MULTI_CONNECTION";
        
        return new Journey(combinedSegments, totalCost, totalTime, totalConnections, journeyType);
    }

    private BigDecimal calculateFare(TrainRoute source, TrainRoute destination, String travelClass) {
        BigDecimal fare = null;
        
        switch (travelClass.toUpperCase()) {
            case "SLEEPER":
                fare = destination.getFareSleeper();
                break;
            case "AC3":
                fare = destination.getFareAc3();
                break;
            case "AC2":
                fare = destination.getFareAc2();
                break;
            case "AC1":
                fare = destination.getFareAc1();
                break;
            default:
                fare = destination.getFareSleeper(); // Default to sleeper
        }
        
        return fare;
    }

    private TrainSegment createTrainSegment(TrainRoute source, TrainRoute destination, 
                                          BigDecimal fare, String travelClass) {
        LocalTime duration = calculateDuration(source.getDepartureTime(), destination.getArrivalTime());
        
        return new TrainSegment(
            source.getTrain().getTrainNumber(),
            source.getTrain().getTrainName(),
            source.getStation().getStationCode(),
            source.getStation().getStationName(),
            destination.getStation().getStationCode(),
            destination.getStation().getStationName(),
            source.getDepartureTime(),
            destination.getArrivalTime(),
            fare,
            travelClass,
            duration
        );
    }

    private LocalTime calculateDuration(LocalTime departure, LocalTime arrival) {
        if (departure == null || arrival == null) {
            return LocalTime.of(0, 0);
        }
        
        long minutes = ChronoUnit.MINUTES.between(departure, arrival);
        if (minutes < 0) {
            minutes += 24 * 60; // Add 24 hours for next day arrival
        }
        
        return LocalTime.of((int) (minutes / 60), (int) (minutes % 60));
    }
}
