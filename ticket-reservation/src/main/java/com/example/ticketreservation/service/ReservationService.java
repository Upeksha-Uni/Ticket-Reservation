package com.example.ticketreservation.service;

import com.example.ticketreservation.dto.ReservationRequest;
import com.example.ticketreservation.dto.ReservationResponse;
import com.example.ticketreservation.exception.ApiException;
import com.example.ticketreservation.model.Event;
import com.example.ticketreservation.model.Reservation;
import com.example.ticketreservation.model.ReservationStatus;
import com.example.ticketreservation.model.Role;
import com.example.ticketreservation.repository.EventRepository;
import com.example.ticketreservation.repository.ReservationRepository;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final EventRepository eventRepository;
    private final MongoTemplate mongoTemplate;

    public ReservationService(ReservationRepository reservationRepository,
                              EventRepository eventRepository,
                              MongoTemplate mongoTemplate) {
        this.reservationRepository = reservationRepository;
        this.eventRepository = eventRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public ReservationResponse createReservation(ReservationRequest request, String customerUsername) {
        Query query = new Query(Criteria.where("_id").is(request.eventId())
                .and("availableSeats").gte(request.seats()));
        Update update = new Update().inc("availableSeats", -request.seats());

        Event event = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Event.class
        );

        if (event == null) {
            if (!eventRepository.existsById(request.eventId())) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Event not found with id: " + request.eventId());
            }
            throw new ApiException(HttpStatus.BAD_REQUEST, "Not enough available seats");
        }

        String code = "TKT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        double amount = request.seats() * event.getTicketPrice();

        Reservation reservation = Reservation.builder()
                .reservationCode(code)
                .customer(customerUsername)
                .eventId(event.getId())
                .eventName(event.getName())
                .seats(request.seats())
                .amount(amount)
                .status(ReservationStatus.CONFIRMED)
                .build();

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToResponse(savedReservation);
    }

    public List<ReservationResponse> getMyReservations(String customerUsername) {
        return reservationRepository.findByCustomer(customerUsername).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ReservationResponse> getAllReservations(String username, Role role) {
        if (role == Role.ADMIN) {
            return reservationRepository.findAll().stream()
                    .map(this::mapToResponse)
                    .toList();
        }

        if (role == Role.ORGANIZER) {
            List<Event> organizerEvents = eventRepository.findByOrganizer(username);
            List<String> eventIds = organizerEvents.stream().map(Event::getId).toList();
            return reservationRepository.findByEventIdIn(eventIds).stream()
                    .map(this::mapToResponse)
                    .toList();
        }

        throw new ApiException(HttpStatus.FORBIDDEN, "Access is denied");
    }

    public ReservationResponse cancelReservation(String reservationId, String username, Role role) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reservation not found with id: " + reservationId));

        if (role != Role.ADMIN && !reservation.getCustomer().equals(username)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only cancel your own reservations");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Reservation is already cancelled");
        }

        Query query = new Query(Criteria.where("_id").is(reservation.getEventId()));
        Update update = new Update().inc("availableSeats", reservation.getSeats());
        mongoTemplate.updateFirst(query, update, Event.class);

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToResponse(savedReservation);
    }

    public boolean isReservationOwner(String reservationId, String username) {
        return reservationRepository.findById(reservationId)
                .map(reservation -> reservation.getCustomer().equals(username))
                .orElse(false);
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationCode(),
                reservation.getCustomer(),
                reservation.getEventId(),
                reservation.getEventName(),
                reservation.getSeats(),
                reservation.getAmount(),
                reservation.getStatus()
        );
    }

}
