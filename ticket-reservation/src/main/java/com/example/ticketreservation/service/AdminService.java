package com.example.ticketreservation.service;

import com.example.ticketreservation.dto.StatsResponse;
import com.example.ticketreservation.dto.UserResponse;
import com.example.ticketreservation.model.Reservation;
import com.example.ticketreservation.model.ReservationStatus;
import com.example.ticketreservation.repository.EventRepository;
import com.example.ticketreservation.repository.ReservationRepository;
import com.example.ticketreservation.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;

    public AdminService(UserRepository userRepository,
                        EventRepository eventRepository,
                        ReservationRepository reservationRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserResponse(user.getId(), user.getUsername(), user.getFullName(), user.getRole()))
                .toList();
    }

    public StatsResponse getSystemStats() {
        long totalUsers = userRepository.count();
        long totalEvents = eventRepository.count();

        List<Reservation> confirmedReservations = reservationRepository.findByStatus(ReservationStatus.CONFIRMED);

        long ticketsSold = confirmedReservations.stream()
                .mapToLong(Reservation::getSeats)
                .sum();

        double totalRevenue = confirmedReservations.stream()
                .mapToDouble(Reservation::getAmount)
                .sum();

        return new StatsResponse(totalUsers, totalEvents, ticketsSold, totalRevenue);
    }

}
