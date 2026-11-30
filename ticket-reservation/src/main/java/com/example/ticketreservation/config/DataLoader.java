package com.example.ticketreservation.config;

import com.example.ticketreservation.model.AppUser;
import com.example.ticketreservation.model.Event;
import com.example.ticketreservation.model.Role;
import com.example.ticketreservation.repository.EventRepository;
import com.example.ticketreservation.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserRepository userRepository,
                      EventRepository eventRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(AppUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("Administrator")
                    .role(Role.ADMIN)
                    .build());
        }

        if (!userRepository.existsByUsername("organizer")) {
            userRepository.save(AppUser.builder()
                    .username("organizer")
                    .password(passwordEncoder.encode("organizer123"))
                    .fullName("Event Organizer")
                    .role(Role.ORGANIZER)
                    .build());
        }

        if (!userRepository.existsByUsername("customer")) {
            userRepository.save(AppUser.builder()
                    .username("customer")
                    .password(passwordEncoder.encode("customer123"))
                    .fullName("Default Customer")
                    .role(Role.CUSTOMER)
                    .build());
        }

        if (eventRepository.count() == 0) {
            eventRepository.save(Event.builder()
                    .name("Spring Symphony 2030")
                    .description("An orchestral evening of classic and modern compositions.")
                    .venue("Nelum Pokuna Theatre, Colombo")
                    .eventDate(LocalDateTime.of(2030, 5, 20, 19, 0))
                    .totalSeats(100)
                    .availableSeats(100)
                    .ticketPrice(2500.0)
                    .organizer("organizer")
                    .build());

            eventRepository.save(Event.builder()
                    .name("Tech Innovators Summit")
                    .description("Annual conference bringing together software developers and innovators.")
                    .venue("BMICH, Colombo")
                    .eventDate(LocalDateTime.of(2030, 8, 15, 9, 30))
                    .totalSeats(50)
                    .availableSeats(50)
                    .ticketPrice(1500.0)
                    .organizer("organizer")
                    .build());
        }
    }

}
