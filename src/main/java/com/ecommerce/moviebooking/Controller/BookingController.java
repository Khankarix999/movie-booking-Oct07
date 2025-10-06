package com.ecommerce.moviebooking.Controller;


import com.ecommerce.moviebooking.DTO.BookingDTO;
import com.ecommerce.moviebooking.Entity.Booking;
import com.ecommerce.moviebooking.Entity.BookingStatus;
import com.ecommerce.moviebooking.Service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/booking")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping("/createbooking")
    public ResponseEntity<Booking> createBooking(@RequestBody BookingDTO bookingDTO){
        return ResponseEntity.ok(bookingService.createBooking(bookingDTO));
    }

    @GetMapping("/getuserbookings/{id}")
    public ResponseEntity<List<Booking>> getUserBoookings(@PathVariable Long id){
        return ResponseEntity.ok(bookingService.getUserBookings(id));
    }

    @GetMapping("/getShowbookings/{id}")
    public ResponseEntity<List<Booking>> getShowBoookings(@PathVariable Long id){
        return ResponseEntity.ok(bookingService.getShowBookings(id));
    }

    @PutMapping("{id}/confirm")
    public ResponseEntity<Booking> confirmBooking(@PathVariable Long id){
        return ResponseEntity.ok(bookingService.confirmBooking(id));
    }

    @PutMapping("{id}/cancel")
    public ResponseEntity<Booking> cancelBooking(@PathVariable Long id){
        return ResponseEntity.ok(bookingService.cancelBooking(id));
    }

//    @GetMapping("/getBookingByStatus/{bookingStatus}")
//    public ResponseEntity<List<Booking>> getBookingByStatus(@PathVariable BookingStatus bookingstatus){
//
//        return ResponseEntity.ok(bookingStatus.getBookingByStatus(bookingStatus));
//
//    }

}
