package com.ecommerce.moviebooking.Service;

import com.ecommerce.moviebooking.DTO.ShowDTO;
import com.ecommerce.moviebooking.Entity.Booking;
import com.ecommerce.moviebooking.Entity.Movie;
import com.ecommerce.moviebooking.Entity.Show;
import com.ecommerce.moviebooking.Entity.Theater;
import com.ecommerce.moviebooking.Repository.MovieRepository;
import com.ecommerce.moviebooking.Repository.ShowRepository;
import com.ecommerce.moviebooking.Repository.TheaterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ShowService {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private TheaterRepository theaterRepository;

     public Show createShow(ShowDTO showDTO){
         Movie movie = movieRepository.findById(showDTO.getMovieId()).
                 orElseThrow(() -> new RuntimeException("Movie not found for id "+showDTO.getMovieId()));

         Theater theater = theaterRepository.findById(showDTO.getTheaterId()).
                 orElseThrow(() -> new RuntimeException("Theater not found for id "+showDTO.getTheaterId()));

         Show show = new Show();
         show.setShowTime(showDTO.getShowTime());
         show.setPrice(showDTO.getPrice());
         show.setTheater(theater);
         show.setMovie(movie);

         return showRepository.save(show);
     }

     public List<Show> getAllShows(){
         return showRepository.findAll();
     }

     public List<Show> getShowsByMovie(Long movieId){
        Optional<List<Show>> showListBox = showRepository.findByMovieId(movieId);

        if(showListBox.isPresent()){
            return showListBox.get();
        }
        else throw new RuntimeException("Show not found for id "+movieId);
    }

    public List<Show> getShowsByTheater(Long theaterId){
        Optional<List<Show>> showListBox = showRepository.findByTheaterId(theaterId);

        if(showListBox.isPresent()){
            return showListBox.get();
        }
        else throw new RuntimeException("Show not found for id "+theaterId);
    }

    public Show updateShow(Long id, ShowDTO showDTO){
         Show show = showRepository.findById(id)
                 .orElseThrow(() -> new RuntimeException("Show not found for id "+id));

        Movie movie = movieRepository.findById(showDTO.getMovieId()).
                orElseThrow(() -> new RuntimeException("Movie not found for id "+showDTO.getMovieId()));

        Theater theater = theaterRepository.findById(showDTO.getTheaterId()).
                orElseThrow(() -> new RuntimeException("Theater not found for id "+showDTO.getTheaterId()));

        show.setShowTime(showDTO.getShowTime());
        show.setPrice(showDTO.getPrice());
        show.setTheater(theater);
        show.setMovie(movie);

        return showRepository.save(show);
    }

    public void deleteShow(Long id){
         if(!showRepository.existsById(id)){
             throw new RuntimeException("Show not found for id "+id);
         }

         List<Booking> bookings = showRepository.findById(id).get().getBookings();
         if(bookings.isEmpty()){
             throw new RuntimeException("Cant delete show with existing bookings");
         }

         showRepository.deleteById(id);
    }


}
