package mobility.strategy;
import mobility.Rental;
import java.time.Duration; // Permet de calcul la dure de la location en Minutes

public class StrategyLocationMinute implements RentalPricingStrategy{
/* VARIABLES */
    private double priceMinute;

/* CONSTRUCTEUR */
    public StrategyLocationMinute(){
        this.priceMinute = 0.05;
    }
    public StrategyLocationMinute(double priceMinute){
        if(priceMinute < 0){
            throw new IllegalArgumentException("Price per minutes cannot be negative");
        }
        this.priceMinute = priceMinute;
    }

/* METHODES */    
    @Override
    public double computePrice(Rental rent){
        if(rent == null){
            throw new IllegalArgumentException("Rental is Null");
        }
        if(rent.isActive()){
            throw new IllegalStateException("Rental is Active");
        }
        if(rent.getStartTime() == null || rent.getReturnTime() == null){
            throw new IllegalArgumentException("StartTime or ReturnTime == null");
        }
        /* 
            Calcul de la duree entre 2 objet LocalDataTime
            .toMinutes() renvoi un nb entier en utilisant du nb de minutes
        */ 
        long minutes = Duration.between(rent.getStartTime(), rent.getReturnTime()).toMinutes();
        return this.priceMinute * minutes;
    }


}
