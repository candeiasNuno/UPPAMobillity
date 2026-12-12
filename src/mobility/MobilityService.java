package mobility;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import mobility.errors.RentalProcessingException;
import mobility.errors.RentalRejectedException;
import mobility.errors.StationFullException;
import mobility.logging.*;
import mobility.observer.RentalObserver;
import mobility.strategy.*;

public class MobilityService{
/* VARIABLES */
    private List<Rental> listRental;
    private final EventLogger logger;
    private final List<RentalObserver> observers; // List pour stock les observateur

/* CONSTRUCTEUR */
    public MobilityService(EventLogger logger){
        if(logger == null){
            this.logger = new FileEventLogger(java.nio.file.Path.of("mobility.log"));
        } else{
            this.logger = logger;
        }
        this.listRental = new ArrayList<>();
        this.observers = new ArrayList<>();
    }
    public MobilityService(){
        this.logger = new FileEventLogger(java.nio.file.Path.of("mobility.log"));
        this.listRental = new ArrayList<>();
        this.observers = new ArrayList<>();
    }
/* METHODES */
    public  Rental rentBike(User user, Bike bike, Station station, LocalDateTime startTime){
        Rental rent = null;
        //Si paramettre = null alors erreur
        if(user == null || bike == null || station == null || startTime == null){
            try{
                logger.logError("- Rental refused: Paramettre null");
            } catch(java.io.IOException e){
                System.err.println("Erreur de journalisation : " + e.getMessage());
            }
            throw new IllegalArgumentException("1 des paramettres de base est = null");
        }
        //Parcours de la liste des locations
        for (Rental b : listRental) {
            //Si 1 location actif avec notre Bike existe alors erreur
            if(b.getBike().getId().equals(bike.getId()) && b.isActive()){
                try{
                    logger.logError("- Rental refused: Bike deja en LOcation");
                } catch(java.io.IOException e){
                    System.err.println("Erreur de journalisation : " + e.getMessage());
                }
                throw new RentalRejectedException("1 location est deja en cours avec se Bike", null);
            }
        }
        if(bike.canBeRented()){
            if(station.containsBike(bike)){
                station.removeBike(bike);
                bike.setAvailable(false);
                rent = new Rental(user, bike, startTime);
                /* CAS D'ERREUR TECHNIQUE */
                if(!station.containsBike(bike) && !bike.isAvailable() && rent != null){
                    try{
                        logger.logInfo("- Rental accepted : " + bike.getId());
                    } catch (java.io.IOException e){
                        System.err.println("Erreur de journalisation : " + e.getMessage());
                    }
                    listRental.add(rent); //Ajout de la location dans la list
                    notifyRentalSucces(rent);// Appel de la notification Rental Succes
                    System.out.println(user.getName() + " rents " + bike.getId() + "at " + startTime);
                } else {
                    try{
                        logger.logError("- Rental refused: Erreur technique");
                    } catch(java.io.IOException e){
                        System.err.println("Erreur de journalisation : " + e.getMessage());
                    }
                    throw new RentalProcessingException("Erreur technique dans rentBike !", null);
                }
                
            } else{
                try{
                    logger.logError("- Rental refused: Station ne contient pas bike");
                } catch(java.io.IOException e){
                    System.err.println("Erreur de journalisation : " + e.getMessage());
                }
                throw new RentalRejectedException(" Bike does not belong to this station !", null);
            }
        } else{
            try{
                logger.logError("- Rental refused: Bike pas disponible");
            } catch(java.io.IOException e){
                System.err.println("Erreur de journalisation : " + e.getMessage());
            }
            throw new RentalRejectedException("Bike cannot be rented!", new Throwable("Battery < 10 or avaible = false"));
        }
        return rent;
    }    
    public void returnBike(Rental rent, Station station,  LocalDateTime returnTime){
        //Verification des parametres
        if(rent == null || station == null || returnTime == null){
            try{
                logger.logError("- Return refused: Paramettre null");
            } catch(java.io.IOException e){
                System.err.println("Erreur de journalisation : " + e.getMessage());
            }
            throw new IllegalArgumentException("1 des paramettres de base est = null");
        }
        if(rent.isActive()){
            if(returnTime.isBefore(rent.getStartTime())){
                try{
                    logger.logError("- Return refused: returnTime < strartTime");
                } catch(java.io.IOException e){
                    System.err.println("Erreur de journalisation : " + e.getMessage());
                }
                throw new RentalRejectedException("returnTime < strartTime", null);
            }
            if(!station.isFull()){
                Bike bike = rent.getBike();
                User user = rent.getUser();
                rent.finish(returnTime);
                station.addBike(bike);
                bike.setAvailable(true);
                /* CAS D'ERREUR TECHNIQUE */
                if(station.containsBike(bike) && bike.isAvailable() && !rent.isActive()){
                    try{
                        logger.logInfo("Return accepted: " + rent.getBike().getId());
                    } catch(java.io.IOException e){
                        System.err.println("Erreur de journalisation : " + e.getMessage());
                    }
                    notifyRentalReturned(rent); // notification de retour reussit
                    System.out.println(user.getName() + " returns " + bike.getId() + " at " + station.getName() + " at " + returnTime);
                } else {
                    try{
                        logger.logError("- Return refused: Erreur techique dans le returnBikes");
                    } catch(java.io.IOException e){
                        System.err.println("Erreur de journalisation : " + e.getMessage());
                    }
                    throw new RentalProcessingException("Erreur technique dans returnBike !", null);
                }
            } else{
                try{
                    logger.logError("- Return refused: Station Full");
                } catch(java.io.IOException e){
                    System.err.println("Erreur de journalisation : " + e.getMessage());
                }
                throw new StationFullException();
            }
        } else{
            try{
                logger.logError("- Return refused: Location non Actif");
            } catch(java.io.IOException e){
                System.err.println("Erreur de journalisation : " + e.getMessage());
            }
            throw new IllegalStateException(" Location not actif !");
        }
    }
    /* On a decide d'integre le calcul du prix de la location hors de returnBike pour evite de la surcharges */
    public double costOfRentalFinish(Rental rent, RentalPricingStrategy strategy){
        if (strategy == null) {
            throw new IllegalArgumentException("Pricing strategy cannot be null");
        }
        return strategy.computePrice(rent);
    }

/* METHODES OBSERVATEUR */
    public void addObserver(RentalObserver o){
        if(o != null && !this.observers.contains(o)){
            this.observers.add(o);
        }
    }
    public void removeObserver(RentalObserver o){
        this.observers.remove(o);
    }
    private void notifyRentalSucces(Rental rent){
        for(RentalObserver o : this.observers){
            try{
                o.onRentalValid(rent);
            } catch(Exception e){
                System.err.println("Erreur dans un observateur (rent) : " + e.getMessage());
            }
        }
    }
    private void notifyRentalReturned(Rental rent){
        for(RentalObserver o : this.observers){
            try{
                o.onReturnRentalValid(rent);
            } catch(Exception e){
                System.err.println("Erreur dans un observateur (return) :" + e.getMessage());
            }
        }
    }
}