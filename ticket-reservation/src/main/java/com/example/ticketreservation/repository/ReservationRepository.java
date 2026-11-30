package com.example.ticketreservation.repository;

import com.example.ticketreservation.model.Reservation;
import com.example.ticketreservation.model.ReservationStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepository extends MongoRepository<Reservation, String> {

    List<Reservation> findByCustomer(String customer);

    List<Reservation> findByEventId(String eventId);

    boolean existsByEventId(String eventId);

    List<Reservation> findByEventIdIn(List<String> eventIds);

    List<Reservation> findByStatus(ReservationStatus status);

}
