package com.trainrouting.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trainrouting.entity.Station;
import com.trainrouting.entity.Train;
import com.trainrouting.entity.TrainRoute;
import com.trainrouting.repository.StationRepository;
import com.trainrouting.repository.TrainRepository;
import com.trainrouting.repository.TrainRouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;

@Service
public class DataLoaderService implements CommandLineRunner {

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private TrainRepository trainRepository;

    @Autowired
    private TrainRouteRepository trainRouteRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void run(String... args) throws Exception {
        // Load data only if tables are empty
        if (stationRepository.count() == 0) {
            System.out.println("Loading initial data...");
            loadStationsData();
            loadSampleTrainData(); // You can replace this with actual train data loading
            System.out.println("Data loading completed!");
        } else {
            System.out.println("Data already exists, skipping initial load.");
        }
    }

    public void loadStationsData() {
        try {
            ClassPathResource resource = new ClassPathResource("data/stations.json");
            if (resource.exists()) {
                InputStream inputStream = resource.getInputStream();
                JsonNode stationsNode = objectMapper.readTree(inputStream);

                System.out.println("Loading " + stationsNode.size() + " stations...");
                
                // Handle both array and object format
                if (stationsNode.isArray()) {
                    for (JsonNode stationNode : stationsNode) {
                        createAndSaveStation(stationNode);
                    }
                } else {
                    // If it's an object, iterate through its values
                    Iterator<JsonNode> stationIterator = stationsNode.elements();
                    while (stationIterator.hasNext()) {
                        JsonNode stationNode = stationIterator.next();
                        createAndSaveStation(stationNode);
                    }
                }
                System.out.println("Stations data loaded successfully!");
            } else {
                System.out.println("stations.json file not found in resources/data/");
            }
        } catch (Exception e) {
            System.err.println("Error loading stations data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createAndSaveStation(JsonNode stationNode) {
        try {
            Station station = new Station();
            
            // Handle different possible field names
            if (stationNode.has("code")) {
                station.setStationCode(stationNode.get("code").asText());
            } else if (stationNode.has("stationCode")) {
                station.setStationCode(stationNode.get("stationCode").asText());
            }
            
            if (stationNode.has("name")) {
                station.setStationName(stationNode.get("name").asText());
            } else if (stationNode.has("stationName")) {
                station.setStationName(stationNode.get("stationName").asText());
            }
            
            if (stationNode.has("state")) {
                station.setState(stationNode.get("state").asText());
            }
            if (stationNode.has("zone")) {
                station.setZone(stationNode.get("zone").asText());
            }
            
            // Handle latitude
            if (stationNode.has("lat")) {
                station.setLatitude(stationNode.get("lat").asDouble());
            } else if (stationNode.has("latitude")) {
                station.setLatitude(stationNode.get("latitude").asDouble());
            }
            
            // Handle longitude
            if (stationNode.has("lng")) {
                station.setLongitude(stationNode.get("lng").asDouble());
            } else if (stationNode.has("longitude")) {
                station.setLongitude(stationNode.get("longitude").asDouble());
            }

            // Validate required fields
            if (station.getStationCode() != null && station.getStationName() != null && 
                station.getLatitude() != null && station.getLongitude() != null) {
                stationRepository.save(station);
                System.out.println("Loaded station: " + station.getStationCode() + " - " + station.getStationName());
            } else {
                System.err.println("Skipping station due to missing required fields: " + stationNode.toString());
            }
        } catch (Exception e) {
            System.err.println("Error processing station: " + stationNode.toString() + " - " + e.getMessage());
        }
    }

    public void loadTrainData(String trainDataFilePath) {
        try {
            ClassPathResource resource = new ClassPathResource(trainDataFilePath);
            if (resource.exists()) {
                InputStream inputStream = resource.getInputStream();
                JsonNode trainsNode = objectMapper.readTree(inputStream);

                System.out.println("Loading train data from: " + trainDataFilePath);
                
                // Handle both array and object format
                if (trainsNode.isArray()) {
                    for (JsonNode trainNode : trainsNode) {
                        createAndSaveTrain(trainNode);
                    }
                } else {
                    // If it's an object, iterate through its values
                    Iterator<JsonNode> trainIterator = trainsNode.elements();
                    while (trainIterator.hasNext()) {
                        JsonNode trainNode = trainIterator.next();
                        createAndSaveTrain(trainNode);
                    }
                }
                System.out.println("Train data loaded successfully!");
            } else {
                System.out.println("Train data file not found: " + trainDataFilePath);
            }
        } catch (Exception e) {
            System.err.println("Error loading train data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createAndSaveTrain(JsonNode trainNode) {
        try {
            // Create or get train
            String trainNumber = null;
            if (trainNode.has("trainNumber")) {
                trainNumber = trainNode.get("trainNumber").asText();
            } else if (trainNode.has("number")) {
                trainNumber = trainNode.get("number").asText();
            } else if (trainNode.has("train_number")) {
                trainNumber = trainNode.get("train_number").asText();
            }

            if (trainNumber == null) {
                System.err.println("Skipping train due to missing train number: " + trainNode.toString());
                return;
            }

            Train train = trainRepository.findByTrainNumber(trainNumber)
                    .orElse(new Train());
            
            train.setTrainNumber(trainNumber);
            
            // Set train name
            if (trainNode.has("trainName")) {
                train.setTrainName(trainNode.get("trainName").asText());
            } else if (trainNode.has("name")) {
                train.setTrainName(trainNode.get("name").asText());
            } else if (trainNode.has("train_name")) {
                train.setTrainName(trainNode.get("train_name").asText());
            } else {
                train.setTrainName("Train " + trainNumber);
            }
            
            // Set train type
            if (trainNode.has("trainType")) {
                train.setTrainType(trainNode.get("trainType").asText());
            } else if (trainNode.has("type")) {
                train.setTrainType(trainNode.get("type").asText());
            } else if (trainNode.has("train_type")) {
                train.setTrainType(trainNode.get("train_type").asText());
            }
            
            train = trainRepository.save(train);
            System.out.println("Loaded train: " + train.getTrainNumber() + " - " + train.getTrainName());

            // Load route data if available
            JsonNode routeNode = null;
            if (trainNode.has("route")) {
                routeNode = trainNode.get("route");
            } else if (trainNode.has("stops")) {
                routeNode = trainNode.get("stops");
            } else if (trainNode.has("stations")) {
                routeNode = trainNode.get("stations");
            }

            if (routeNode != null && routeNode.isArray()) {
                loadTrainRoute(train, routeNode);
            }
        } catch (Exception e) {
            System.err.println("Error processing train: " + trainNode.toString() + " - " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadTrainRoute(Train train, JsonNode routeNode) {
        try {
            int sequenceNumber = 1;
            
            for (JsonNode stationNode : routeNode) {
                String stationCode = null;
                
                // Get station code
                if (stationNode.has("stationCode")) {
                    stationCode = stationNode.get("stationCode").asText();
                } else if (stationNode.has("code")) {
                    stationCode = stationNode.get("code").asText();
                } else if (stationNode.has("station_code")) {
                    stationCode = stationNode.get("station_code").asText();
                }
                
                if (stationCode == null) {
                    System.err.println("Skipping route entry due to missing station code: " + stationNode.toString());
                    continue;
                }
                
                Station station = stationRepository.findByStationCode(stationCode)
                        .orElse(null);
                
                if (station != null) {
                    TrainRoute trainRoute = new TrainRoute();
                    trainRoute.setTrain(train);
                    trainRoute.setStation(station);
                    trainRoute.setSequenceNumber(sequenceNumber++);
                    
                    // Parse times
                    if (stationNode.has("arrivalTime")) {
                        trainRoute.setArrivalTime(parseTime(stationNode.get("arrivalTime").asText()));
                    } else if (stationNode.has("arrival")) {
                        trainRoute.setArrivalTime(parseTime(stationNode.get("arrival").asText()));
                    }
                    
                    if (stationNode.has("departureTime")) {
                        trainRoute.setDepartureTime(parseTime(stationNode.get("departureTime").asText()));
                    } else if (stationNode.has("departure")) {
                        trainRoute.setDepartureTime(parseTime(stationNode.get("departure").asText()));
                    }
                    
                    // Parse other fields
                    if (stationNode.has("haltTime")) {
                        trainRoute.setHaltDurationMinutes(stationNode.get("haltTime").asInt());
                    } else if (stationNode.has("halt")) {
                        trainRoute.setHaltDurationMinutes(stationNode.get("halt").asInt());
                    }
                    
                    if (stationNode.has("distance")) {
                        trainRoute.setDistanceFromSource(new BigDecimal(stationNode.get("distance").asText()));
                    }
                    
                    if (stationNode.has("day")) {
                        trainRoute.setDayNumber(stationNode.get("day").asInt());
                    }
                    
                    // Set fare information
                    setFareInformation(trainRoute, stationNode);

                    trainRouteRepository.save(trainRoute);
                } else {
                    System.err.println("Station not found for code: " + stationCode);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading train route: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setFareInformation(TrainRoute trainRoute, JsonNode stationNode) {
        if (stationNode.has("fareSleeper")) {
            trainRoute.setFareSleeper(new BigDecimal(stationNode.get("fareSleeper").asText()));
        } else if (stationNode.has("fare_sleeper")) {
            trainRoute.setFareSleeper(new BigDecimal(stationNode.get("fare_sleeper").asText()));
        }
        
        if (stationNode.has("fareAc3")) {
            trainRoute.setFareAc3(new BigDecimal(stationNode.get("fareAc3").asText()));
        } else if (stationNode.has("fare_ac3")) {
            trainRoute.setFareAc3(new BigDecimal(stationNode.get("fare_ac3").asText()));
        }
        
        if (stationNode.has("fareAc2")) {
            trainRoute.setFareAc2(new BigDecimal(stationNode.get("fareAc2").asText()));
        } else if (stationNode.has("fare_ac2")) {
            trainRoute.setFareAc2(new BigDecimal(stationNode.get("fare_ac2").asText()));
        }
        
        if (stationNode.has("fareAc1")) {
            trainRoute.setFareAc1(new BigDecimal(stationNode.get("fareAc1").asText()));
        } else if (stationNode.has("fare_ac1")) {
            trainRoute.setFareAc1(new BigDecimal(stationNode.get("fare_ac1").asText()));
        }
    }

    // Public method to load all available data files
    public void loadAllData() {
        System.out.println("Starting manual data load...");
        
        // Load stations first
        loadStationsData();
        
        // Look for train data files
        String[] possibleTrainFiles = {
            "data/trains.json",
            "data/train_data.json", 
            "data/routes.json",
            "data/train_routes.json"
        };
        
        for (String fileName : possibleTrainFiles) {
            try {
                ClassPathResource resource = new ClassPathResource(fileName);
                if (resource.exists()) {
                    System.out.println("Found train data file: " + fileName);
                    loadTrainData(fileName);
                }
            } catch (Exception e) {
                System.out.println("Could not check file: " + fileName);
            }
        }
        
        System.out.println("Manual data load completed!");
    }

    private LocalTime parseTime(String timeStr) {
        try {
            if (timeStr == null || timeStr.trim().isEmpty()) {
                return null;
            }
            
            // Handle various time formats
            if (timeStr.contains(":")) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
                return LocalTime.parse(timeStr, formatter);
            }
            
            return null;
        } catch (Exception e) {
            System.err.println("Error parsing time: " + timeStr);
            return null;
        }
    }

    private void loadSampleTrainData() {
        // Create sample train data for testing
        try {
            // Sample stations for testing
            Station guntur = stationRepository.findByStationCode("GNT").orElse(null);
            Station vijayawada = stationRepository.findByStationCode("BZA").orElse(null);
            Station bangalore = stationRepository.findByStationCode("SBC").orElse(null);

            if (guntur == null) {
                guntur = new Station("GNT", "Guntur Junction", "Andhra Pradesh", "SCR", 16.3067, 80.4365);
                guntur = stationRepository.save(guntur);
            }
            
            if (vijayawada == null) {
                vijayawada = new Station("BZA", "Vijayawada Junction", "Andhra Pradesh", "SCR", 16.5193, 80.6305);
                vijayawada = stationRepository.save(vijayawada);
            }
            
            if (bangalore == null) {
                bangalore = new Station("SBC", "Bangalore City", "Karnataka", "SWR", 12.9716, 77.5946);
                bangalore = stationRepository.save(bangalore);
            }

            // Create sample train
            Train sampleTrain = new Train("12759", "Charminar Express", "Express");
            sampleTrain = trainRepository.save(sampleTrain);

            // Create sample route
            TrainRoute route1 = new TrainRoute(sampleTrain, guntur, 1, 
                LocalTime.of(10, 0), LocalTime.of(10, 5), 5, new BigDecimal("0"));
            route1.setFareSleeper(new BigDecimal("100"));
            route1.setFareAc3(new BigDecimal("300"));
            trainRouteRepository.save(route1);

            TrainRoute route2 = new TrainRoute(sampleTrain, vijayawada, 2, 
                LocalTime.of(11, 30), LocalTime.of(11, 40), 10, new BigDecimal("65"));
            route2.setFareSleeper(new BigDecimal("150"));
            route2.setFareAc3(new BigDecimal("450"));
            trainRouteRepository.save(route2);

            TrainRoute route3 = new TrainRoute(sampleTrain, bangalore, 3, 
                LocalTime.of(21, 15), null, 0, new BigDecimal("565"));
            route3.setFareSleeper(new BigDecimal("400"));
            route3.setFareAc3(new BigDecimal("1200"));
            trainRouteRepository.save(route3);

            System.out.println("Sample train data created!");
        } catch (Exception e) {
            System.err.println("Error creating sample data: " + e.getMessage());
        }
    }
}
