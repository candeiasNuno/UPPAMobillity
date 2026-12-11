package mobility;
import java.time.LocalDateTime;

import mobility.errors.RentalProcessingException;
import mobility.errors.RentalRejectedException;
import mobility.errors.StationFullException;
import mobility.logging.*;

public class MobilityService{
/* VARIABLES */
    private final EventLogger logger;

/* CONSTRUCTEUR */
    public MobilityService(EventLogger logger){
        if(logger == null){
            this.logger = new FileEventLogger(java.nio.file.Path.of("mobility.log"));
        } else{
            this.logger = logger;
        }
    }
    public MobilityService(){
        this.logger = new FileEventLogger(java.nio.file.Path.of("mobility.log"));
    }
/* METHODES */
    public  Rental rentBike(User user, Bike bike, Station station, LocalDateTime startTime){
        Rental rent = null;
        if(bike.canBeRented()){
            if(station.containsBike(bike)){
                station.removeBike(bike);
                bike.setAvailable(false);
                rent = new Rental(user, bike, startTime);
                /* CAS D'ERREUR TECHNIQUE */
                if(!station.containsBike(bike) && !bike.isAvailable() && rent != null){
                    System.out.println(user.getName() + " rents " + bike.getId() + "at " + startTime);
                } else {
                    throw new RentalProcessingException("Erreur technique dans rentBike !", null);
                }
                
            } else{
                throw new IllegalStateException(" Bike does not belong to this station !");
            }
        } else{
            throw new RentalRejectedException("Bike cannot be rented!", new Throwable("Battery < 10 or avaible = false"));
        }
        return rent;
    }    
    public void returnBike(Rental rent,Station station,  LocalDateTime returnTime){
        if(rent.isActive()){
            if(!station.isFull()){

                Bike bike = rent.getBike();
                User user = rent.getUser();
                rent.finish(returnTime);
                station.addBike(bike);
                bike.setAvailable(true);

                /* CAS D'ERREUR TECHNIQUE */
                if(station.containsBike(bike) && bike.isAvailable() && !rent.isActive()){
                    System.out.println(user.getName() + " returns " + bike.getId() + " at " + station.getName() + " at " + returnTime);
                } else {
                    throw new RentalProcessingException("Erreur technique dans returnBike !", null);
                }

                
            } else{
                throw new StationFullException();
            }
        } else{
            throw new IllegalStateException(" Location not actif !");
        }
    }
}