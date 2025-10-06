package com.chalow.rideshare.repository;

import com.chalow.rideshare.entity.RideOffer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RideOfferRepository extends JpaRepository<RideOffer, Long> {
    List<RideOffer> findByRideRequest_IdAndStatusIn(Long rideRequestId, List<RideOffer.OfferStatus> statuses);
}
