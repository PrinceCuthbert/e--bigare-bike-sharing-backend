package com.cuthbert.e__bigare_bike_sharing.repository;

import com.cuthbert.e__bigare_bike_sharing.model.Ride;
import com.cuthbert.e__bigare_bike_sharing.model.RideStatus;
import com.cuthbert.e__bigare_bike_sharing.model.Steward;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RideRepository extends JpaRepository<Ride, UUID> {

    List<Ride>findByStatusOrderByRideDateAsc(RideStatus status);

    // Rides in a date range (inclusive), ordered by rideDate Ascending, so hano the key takeaway is that this JPQL is equivalent to
    // select * from ride where ride_date between 'start' AND 'end' ORDER BY ride_date ASC; eg: select * from ride where ride_date between '2026-10-01' AND '2026-10-31' ORDER BY ride_date ASC;
    List<Ride> findByRideDateBetweenOrderByRideDateAsc(LocalDate start,LocalDate end);

    // Check if steward already has a ride on that date whose status is NOT ABORTED
    boolean existsByStewardAndRideDateAndStatusNot(Steward steward,LocalDate rideDate,RideStatus status);


    @Query("SELECT r.status,COUNT(r) FROM Ride r GROUP BY r.status")
    List<Object[]> countRidesByStatus();

    // Iyi izi meant to address the cancel all non-returned rides for a steward on a specific date
    @Modifying
    @Query("UPDATE Ride r SET r.status = com.cuthbert.e__bigare_bike_sharing.model.RideStatus.ABORTED WHERE r.steward.id = :stewardId AND r.rideDate = :date AND r.status != com.cuthbert.e__bigare_bike_sharing.model.RideStatus.RETURNED")
    int cancelRidesForStewardOnDate(@Param("stewardId") UUID stewardId,@Param("date") LocalDate date);


    // This was added later while developing frontend to give a user-friendly message whenever we want to delete a steward who still has rides.
    boolean existsByStewardId(UUID stewardId);

    // BONUS QUESTIONS
    long countByRideDate(LocalDate date);
    long countByStatus(RideStatus status);

    Page<Ride> findAll(Pageable pageable);

}
