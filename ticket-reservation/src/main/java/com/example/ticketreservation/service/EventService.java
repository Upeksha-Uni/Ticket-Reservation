package com.example.ticketreservation.service;

import com.example.ticketreservation.dto.EventRequest;
import com.example.ticketreservation.dto.EventResponse;
import com.example.ticketreservation.exception.ApiException;
import com.example.ticketreservation.model.Event;
import com.example.ticketreservation.model.Role;
import com.example.ticketreservation.repository.EventRepository;
import com.example.ticketreservation.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;

    public EventService(EventRepository eventRepository, ReservationRepository reservationRepository) {
        this.eventRepository = eventRepository;
        this.reservationRepository = reservationRepository;
    }

    public EventResponse createEvent(EventRequest request, String organizerUsername) {
        Event event = Event.builder()
                .name(request.name())
                .description(request.description())
                .venue(request.venue())
                .eventDate(request.eventDate())
                .totalSeats(request.totalSeats())
                .availableSeats(request.totalSeats())
                .ticketPrice(request.ticketPrice())
                .organizer(organizerUsername)
                .build();

        Event savedEvent = eventRepository.save(event);
        return mapToResponse(savedEvent);
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public EventResponse getEventById(String id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found with id: " + id));
        return mapToResponse(event);
    }

    public EventResponse updateEvent(String id, EventRequest request, String username, Role role) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found with id: " + id));

        if (role != Role.ADMIN && !event.getOrganizer().equals(username)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only update your own events");
        }

        int bookedSeats = event.getTotalSeats() - event.getAvailableSeats();
        if (request.totalSeats() < bookedSeats) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Total seats cannot be less than already booked seats (" + bookedSeats + ")");
        }

        event.setName(request.name());
        event.setDescription(request.description());
        event.setVenue(request.venue());
        event.setEventDate(request.eventDate());
        event.setTicketPrice(request.ticketPrice());
        event.setAvailableSeats(request.totalSeats() - bookedSeats);
        event.setTotalSeats(request.totalSeats());

        Event updatedEvent = eventRepository.save(event);
        return mapToResponse(updatedEvent);
    }

    public void deleteEvent(String id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found with id: " + id));

        if (reservationRepository.existsByEventId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot delete event with existing reservations");
        }

        eventRepository.delete(event);
    }

    public List<EventResponse> findByName(String name) {
        return eventRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<EventResponse> findByOrganizer(String organizer) {
        return eventRepository.findByOrganizer(organizer).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public boolean isEventOwner(String eventId, String username) {
        return eventRepository.findById(eventId)
                .map(event -> event.getOrganizer().equals(username))
                .orElse(false);
    }

    private EventResponse mapToResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getVenue(),
                event.getEventDate(),
                event.getTotalSeats(),
                event.getAvailableSeats(),
                event.getTicketPrice(),
                event.getOrganizer()
        );
    }

}
