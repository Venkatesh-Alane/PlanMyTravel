package com.trainrouting.repository;

import com.trainrouting.entity.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {
    
    Optional<Station> findByStationCode(String stationCode);
    
    List<Station> findByStationNameContainingIgnoreCase(String stationName);
    
    @Query("SELECT s FROM Station s WHERE " +
           "LOWER(s.stationName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.stationCode) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Station> searchStations(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT s FROM Station s WHERE s.state = :state")
    List<Station> findByState(@Param("state") String state);
    
    @Query("SELECT s FROM Station s WHERE s.zone = :zone")
    List<Station> findByZone(@Param("zone") String zone);
}
