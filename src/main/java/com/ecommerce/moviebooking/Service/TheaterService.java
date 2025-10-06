package com.ecommerce.moviebooking.Service;

import com.ecommerce.moviebooking.DTO.TheaterDTO;
import com.ecommerce.moviebooking.Entity.Theater;
import com.ecommerce.moviebooking.Repository.TheaterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TheaterService {

    @Autowired
    private TheaterRepository theaterRepository;

        public Theater addTheater(TheaterDTO theaterDTO){
            Theater theater = new Theater();

            theater.setTheaterName(theaterDTO.getTheaterName());
            theater.setTheaterLocation(theaterDTO.getTheaterLocation());
            theater.setTheaterCapacity(theaterDTO.getTheaterCapacity());
            theater.setTheaterScreenType(theaterDTO.getTheaterScreenType());

            return theaterRepository.save(theater);
        }

    public List<Theater> getTheaterByLocation(String location){
        Optional<List<Theater>> listofTheaterBox = theaterRepository.findByTheaterLocation(location);

        if(listofTheaterBox.isPresent()){
            return listofTheaterBox.get();
        }
        else throw new RuntimeException("No theater found for the entered location" + location);

    }

    public Theater updateTheater(Long id ,TheaterDTO theaterDTO){
        Theater theater = theaterRepository.findById(id).
                orElseThrow(() -> new RuntimeException("No theater found for id" + id));

        theater.setTheaterName(theaterDTO.getTheaterName());
        theater.setTheaterLocation(theaterDTO.getTheaterLocation());
        theater.setTheaterCapacity(theaterDTO.getTheaterCapacity());
        theater.setTheaterScreenType(theaterDTO.getTheaterScreenType());

        return theaterRepository.save(theater);

    }

    public void deleteTheater(Long id){
        theaterRepository.deleteById(id);

    }
}
