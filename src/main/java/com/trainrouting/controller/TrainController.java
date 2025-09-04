package com.trainrouting.controller;

import com.trainrouting.dto.RouteSearchRequest;
import com.trainrouting.dto.RouteSearchResponse;
import com.trainrouting.entity.Station;
import com.trainrouting.entity.Train;
import com.trainrouting.service.TrainRoutingService;
import com.trainrouting.service.DataLoaderService;
import com.trainrouting.repository.StationRepository;
import com.trainrouting.repository.TrainRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/trains")
@CrossOrigin(origins = "*")
public class TrainController {

    @Autowired
    private TrainRoutingService trainRoutingService;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private TrainRepository trainRepository;

    @Autowired
    private DataLoaderService dataLoaderService;

    @PostMapping("/search-routes")
    public ResponseEntity<RouteSearchResponse> searchRoutes(@Valid @RequestBody RouteSearchRequest request) {
        try {
            RouteSearchResponse response = trainRoutingService.findRoutes(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            RouteSearchResponse errorResponse = new RouteSearchResponse();
            errorResponse.setSearchSummary("Error occurred while searching routes: " + e.getMessage());
            errorResponse.setTotalRoutesFound(0);
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/stations")
    public ResponseEntity<List<Station>> getAllStations() {
        List<Station> stations = stationRepository.findAll();
        return ResponseEntity.ok(stations);
    }

    @GetMapping("/stations/search")
    public ResponseEntity<List<Station>> searchStations(@RequestParam String query) {
        List<Station> stations = stationRepository.searchStations(query);
        return ResponseEntity.ok(stations);
    }

    @GetMapping("/stations/{stationCode}")
    public ResponseEntity<Station> getStationByCode(@PathVariable String stationCode) {
        return stationRepository.findByStationCode(stationCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/trains")
    public ResponseEntity<List<Train>> getAllTrains() {
        List<Train> trains = trainRepository.findAll();
        return ResponseEntity.ok(trains);
    }

    @GetMapping("/trains/search")
    public ResponseEntity<List<Train>> searchTrains(@RequestParam String query) {
        List<Train> trains = trainRepository.searchTrains(query);
        return ResponseEntity.ok(trains);
    }

    @GetMapping("/trains/{trainNumber}")
    public ResponseEntity<Train> getTrainByNumber(@PathVariable String trainNumber) {
        return trainRepository.findByTrainNumber(trainNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Train Routing Service is running!");
    }

    // Data loading endpoints
    @PostMapping("/admin/load-stations")
    public ResponseEntity<String> loadStations() {
        try {
            dataLoaderService.loadStationsData();
            return ResponseEntity.ok("Stations data loaded successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error loading stations: " + e.getMessage());
        }
    }

    @PostMapping("/admin/load-trains")
    public ResponseEntity<String> loadTrains(@RequestParam(required = false) String fileName) {
        try {
            if (fileName != null) {
                dataLoaderService.loadTrainData("data/" + fileName);
            } else {
                // Try to load from default locations
                dataLoaderService.loadAllData();
            }
            return ResponseEntity.ok("Train data loaded successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error loading trains: " + e.getMessage());
        }
    }

    @PostMapping("/admin/load-all-data")
    public ResponseEntity<String> loadAllData() {
        try {
            dataLoaderService.loadAllData();
            return ResponseEntity.ok("All data loaded successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error loading data: " + e.getMessage());
        }
    }

    @GetMapping("/admin/data-summary")
    public ResponseEntity<String> getDataSummary() {
        long stationCount = stationRepository.count();
        long trainCount = trainRepository.count();
        
        String summary = String.format(
            "Data Summary:\n- Stations: %d\n- Trains: %d", 
            stationCount, trainCount
        );
        
        return ResponseEntity.ok(summary);
    }
}
