package com.ecommerce.moviebooking.Service;

import com.ecommerce.moviebooking.DTO.BookingDTO;
import com.ecommerce.moviebooking.Entity.Booking;
import com.ecommerce.moviebooking.Entity.BookingStatus;
import com.ecommerce.moviebooking.Entity.Show;
import com.ecommerce.moviebooking.Entity.User;
import com.ecommerce.moviebooking.Repository.BookingRepository;
import com.ecommerce.moviebooking.Repository.ShowRepository;
import com.ecommerce.moviebooking.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private UserRepository userRepository;

    public Booking createBooking(BookingDTO bookingDTO){

        Show show = showRepository.findById(bookingDTO.getShowId()).
                orElseThrow(() -> new RuntimeException("Show not found"));

        if(!isSeatsAvaialble(show.getId(), bookingDTO.getNumberOfSeats())){
            throw new RuntimeException("Not enough seats avaialble");
        }

        if(bookingDTO.getSeatNumbers().size() != bookingDTO.getNumberOfSeats()){
            throw new RuntimeException("Number of seats does not match");
        }

        validateDuplicateSeats(show.getId() , bookingDTO.getSeatNumbers());

        User user = userRepository.findById(bookingDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setNumberOfSeats(bookingDTO.getNumberOfSeats());
        booking.setSeatNumbers(bookingDTO.getSeatNumbers());
        booking.setPrice(calculateTotalAmount(show.getPrice(),bookingDTO.getNumberOfSeats()));
        booking.setBookingDate(LocalDateTime.now());
        booking.setBookingStatus(BookingStatus.PENDING);

        return bookingRepository.save(booking);
    }

    public boolean isSeatsAvaialble(Long showId, Integer numberOfSeats){
        Show show = showRepository.findById(showId).
                orElseThrow(() -> new RuntimeException("Show not found"));

        int bookedSeats = show.getBookings().stream()
                .filter(booking -> booking.getBookingStatus() != BookingStatus.CANCELLED)
                .mapToInt(Booking :: getNumberOfSeats)
                .sum();

        return (show.getTheater().getTheaterCapacity() - bookedSeats) >= numberOfSeats;
    }

    public void validateDuplicateSeats(Long showId, List<String> seatNumbers){
        Show show = showRepository.findById(showId).
                orElseThrow(() -> new RuntimeException("Show not found"));

        Set<String> occupiedSeats = show.getBookings().stream()
                .filter(b -> b.getBookingStatus() != BookingStatus.CANCELLED)
                .flatMap(b -> b.getSeatNumbers().stream())
                .collect(Collectors.toSet());

        List<String> duplicateSeats = seatNumbers.stream()
                                         .filter(occupiedSeats::contains)
                                        .collect(Collectors.toList());

        if(!duplicateSeats.isEmpty()){
            throw new RuntimeException("Seats are already booked");
        }
    }

    public Double calculateTotalAmount(Double price ,Integer numberOfSeats){
        return price * numberOfSeats;
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Booking> getShowBookings(Long showId) {
        return bookingRepository.findByShowId(showId);
    }

    public Booking confirmBooking(Long bookingid) {
        Booking booking = bookingRepository.findById(bookingid)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if(booking.getBookingStatus() != BookingStatus.PENDING){
            throw new RuntimeException("Booking is not PENDING");
        }

        //Ask Payment
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(Long bookingid) {
        Booking booking = bookingRepository.findById(bookingid)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        validateCancellation(booking);

        booking.setBookingStatus(BookingStatus.CANCELLED);

        return bookingRepository.save(booking);
    }

    public void validateCancellation(Booking booking){
        LocalDateTime showTime = booking.getShow().getShowTime();
        LocalDateTime deadLineTime = showTime.minusHours(2);

        if(LocalDateTime.now().isAfter(deadLineTime)){
            throw new RuntimeException("Cannot cancel the booking");
        }

        if(booking.getBookingStatus() == BookingStatus.CANCELLED){
            throw new RuntimeException("Booking is  already been cancelled");
        }
    }
}
