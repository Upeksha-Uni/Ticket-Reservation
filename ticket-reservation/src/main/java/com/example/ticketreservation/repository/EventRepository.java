package com.example.ticketreservation.repository;

import com.example.ticketreservation.model.Event;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends MongoRepository<Event, String> {

    List<Event> findByOrganizer(String organizer);

    List<Event> findByNameContainingIgnoreCase(String name);

}
