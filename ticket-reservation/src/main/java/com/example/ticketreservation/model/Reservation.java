package com.example.ticketreservation.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "reservations")
public class Reservation {

    @Id
    private String id;

    private String reservationCode;

    private String customer;

    private String eventId;

    private String eventName;

    private int seats;

    private double amount;

    private ReservationStatus status;

    public Reservation() {
    }

    public Reservation(String id, String reservationCode, String customer, String eventId, String eventName, int seats, double amount, ReservationStatus status) {
        this.id = id;
        this.reservationCode = reservationCode;
        this.customer = customer;
        this.eventId = eventId;
        this.eventName = eventName;
        this.seats = seats;
        this.amount = amount;
        this.status = status;
    }

    public static ReservationBuilder builder() {
        return new ReservationBuilder();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReservationCode() {
        return reservationCode;
    }

    public void setReservationCode(String reservationCode) {
        this.reservationCode = reservationCode;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEvent() {
        return eventId;
    }

    public void setEvent(String event) {
        this.eventId = event;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public static class ReservationBuilder {
        private String id;
        private String reservationCode;
        private String customer;
        private String eventId;
        private String eventName;
        private int seats;
        private double amount;
        private ReservationStatus status;

        public ReservationBuilder id(String id) {
            this.id = id;
            return this;
        }

        public ReservationBuilder reservationCode(String reservationCode) {
            this.reservationCode = reservationCode;
            return this;
        }

        public ReservationBuilder customer(String customer) {
            this.customer = customer;
            return this;
        }

        public ReservationBuilder eventId(String eventId) {
            this.eventId = eventId;
            return this;
        }

        public ReservationBuilder eventName(String eventName) {
            this.eventName = eventName;
            return this;
        }

        public ReservationBuilder seats(int seats) {
            this.seats = seats;
            return this;
        }

        public ReservationBuilder amount(double amount) {
            this.amount = amount;
            return this;
        }

        public ReservationBuilder status(ReservationStatus status) {
            this.status = status;
            return this;
        }

        public Reservation build() {
            return new Reservation(id, reservationCode, customer, eventId, eventName, seats, amount, status);
        }
    }

}
