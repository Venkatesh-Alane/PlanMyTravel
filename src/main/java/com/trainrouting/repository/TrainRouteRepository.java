package com.trainrouting.repository;

import com.trainrouting.entity.TrainRoute;
import com.trainrouting.entity.Station;
import com.trainrouting.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainRouteRepository extends JpaRepository<TrainRoute, Long> {
    
    List<TrainRoute> findByTrainOrderBySequenceNumber(Train train);
    
    List<TrainRoute> findByStation(Station station);
    
    @Query("SELECT tr FROM TrainRoute tr WHERE tr.train = :train AND tr.station = :station")
    List<TrainRoute> findByTrainAndStation(@Param("train") Train train, @Param("station") Station station);
    
    @Query("SELECT tr FROM TrainRoute tr WHERE tr.train.id = :trainId ORDER BY tr.sequenceNumber")
    List<TrainRoute> findByTrainIdOrderBySequenceNumber(@Param("trainId") Long trainId);
    
    @Query("SELECT DISTINCT tr.train FROM TrainRoute tr WHERE tr.station = :station")
    List<Train> findTrainsByStation(@Param("station") Station station);
    
    @Query("SELECT tr FROM TrainRoute tr WHERE tr.station.id = :stationId")
    List<TrainRoute> findByStationId(@Param("stationId") Long stationId);
    
    @Query("SELECT tr FROM TrainRoute tr " +
           "WHERE tr.train.id IN (" +
           "    SELECT tr1.train.id FROM TrainRoute tr1 WHERE tr1.station.id = :sourceStationId" +
           ") AND tr.train.id IN (" +
           "    SELECT tr2.train.id FROM TrainRoute tr2 WHERE tr2.station.id = :destinationStationId" +
           ") AND tr.station.id IN (:sourceStationId, :destinationStationId) " +
           "ORDER BY tr.train.id, tr.sequenceNumber")
    List<TrainRoute> findDirectTrainsBetweenStations(@Param("sourceStationId") Long sourceStationId, 
                                                   @Param("destinationStationId") Long destinationStationId);
}
