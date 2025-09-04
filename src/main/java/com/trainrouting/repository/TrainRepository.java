package com.trainrouting.repository;

import com.trainrouting.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainRepository extends JpaRepository<Train, Long> {
    
    Optional<Train> findByTrainNumber(String trainNumber);
    
    List<Train> findByTrainNameContainingIgnoreCase(String trainName);
    
    @Query("SELECT t FROM Train t WHERE " +
           "LOWER(t.trainName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.trainNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Train> searchTrains(@Param("searchTerm") String searchTerm);
    
    List<Train> findByTrainType(String trainType);
}
