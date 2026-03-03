package com.Booking.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.Booking.model.Booking;
import com.Booking.service.BookingService;

@RestController
@RequestMapping("/booking")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService service;

    // ✅ CONTACT FORM API
    @PostMapping
    public Booking contact(@RequestBody Booking booking) {
        booking.setSource("CONTACT");
        return service.save(booking);
    }

    // ✅ ADMIN VIEW ALL
    @GetMapping("/admin")
    public List<Booking> allBookings() {
        return service.all();
    }

    // ✅ DELETE BOOKING
    @DeleteMapping("/{id}")
    public void deleteBooking(@PathVariable Long id) {
        service.delete(id);
    }

    // ✅ DASHBOARD STATS
    @GetMapping("/stats")
    public Map<String, Long> stats() {

        Map<String, Long> map = new HashMap<>();

        map.put("total", service.totalBookings());
        map.put("pending", service.pendingBookings());
        map.put("newMessages", service.newBookings());

        return map;
    }
}