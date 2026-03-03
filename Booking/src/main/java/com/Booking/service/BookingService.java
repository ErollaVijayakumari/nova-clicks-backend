package com.Booking.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.Booking.model.Booking;
import com.Booking.repository.BookingRepository;

@Service
public class BookingService {

    @Autowired
    private BookingRepository repo;

    public Booking save(Booking booking) {
        booking.setStatus("NEW");
        return repo.save(booking);
    }

    public List<Booking> all() {
        return repo.findAll();
    }

    public long totalBookings() {
        return repo.count();
    }

    public long pendingBookings() {
        return repo.countByStatus("PENDING");
    }

    public long newBookings() {
        return repo.countByStatus("NEW");
    }
    public void delete(Long id) {
        repo.deleteById(id);
    }
}