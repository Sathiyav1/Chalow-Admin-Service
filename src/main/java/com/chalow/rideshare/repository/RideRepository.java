package com.chalow.rideshare.repository;

import com.chalow.rideshare.entity.Ride;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {
    @Query("SELECT r FROM Ride r WHERE r.createdAt < :cutoffDate AND r.status = 'COMPLETED'")
    List<Ride> findOldCompletedRides(LocalDateTime cutoffDate);
}
