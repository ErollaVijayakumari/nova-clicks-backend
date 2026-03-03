package com.Booking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.Booking.model.Booking;
import com.Booking.service.BookingService;

@RestController
@RequestMapping("/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotController {

    @Autowired
    private BookingService bookingService;

    @PostMapping("/booking")
    public Booking chatbotBooking(@RequestBody Booking booking) {
        booking.setSource("CHATBOT");
        return bookingService.save(booking);
    }
}