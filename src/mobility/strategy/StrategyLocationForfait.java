package mobility.strategy;
import mobility.Rental;

public class StrategyLocationForfait implements RentalPricingStrategy{
/* VARIABLES */
    private double priceForfait;

/* CONSTRUCTEUR */
    public StrategyLocationForfait(){
        this.priceForfait = 2;
    }
    public StrategyLocationForfait(double priceForfait){
        if(priceForfait < 0){
            throw new IllegalArgumentException("Price forfait cannot be negative");
        }
        this.priceForfait = priceForfait;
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
        return this.priceForfait;
    }

}
