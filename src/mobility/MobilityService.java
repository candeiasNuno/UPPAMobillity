package mobility;
import java.time.LocalDateTime;

public class MobilityService{
/* METHODES */
    public  Rental rentBike(User user, Bike bike, Station station, LocalDateTime startTime){
        Rental rent = null;
        if(bike.isAvailable()){
            if(station.containsBike(bike)){
                station.removeBike(bike);
                bike.setAvailable(false);
                rent = new Rental(user, bike, startTime);
                System.out.println(user.getName() + " rents " + bike.getId() + "at " + startTime);
            } else{
                throw new IllegalStateException(" Bike does not belong to this station !");
            }
        } else{
            throw new IllegalStateException(" Bike not available !");
        }
        return rent;
    }    
    public void returnBike(Station station, Rental rent, LocalDateTime returnTime){
        if(rent.isActive()){
            if(!station.isFull()){

                Bike bike = rent.getBike();
                User user = rent.getUser();
                
                rent.finish(returnTime);
                station.addBike(bike);
                bike.setAvailable(true);

                System.out.println(user.getName() + " returns " + bike.getId() + " at " + station.getName() + " at " + returnTime);
            } else{
                throw new IllegalStateException(" Station Full !");
            }
        } else{
            throw new IllegalStateException(" Location not actif !");
        }
    }
}