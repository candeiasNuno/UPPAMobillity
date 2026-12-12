package mobility.observer;
import mobility.Rental;

public class RentalStatsObserver implements RentalObserver{
/* VARIABLES */
    private int nbRentalSucess;
    private int nbReturnSucess;

/* CONSTRUCTEUR */
    public RentalStatsObserver(){
        this.nbRentalSucess = 0;
        this.nbReturnSucess = 0;
    }

/* METHODES */
    @Override
    public void onRentalValid(Rental rent){
        if(rent == null){
            throw new IllegalArgumentException("Rental est null");
        }
        this.nbRentalSucess++;
    }
    @Override
    public void onReturnRentalValid(Rental rent){
        if(rent == null){
            throw new IllegalArgumentException("Rental est null");
        }
        this.nbReturnSucess++;
    }

/* GETTERS */
    public int getSuccesRental(){ return this.nbRentalSucess; }
    public int getSuccesReturn(){ return this.nbReturnSucess; }
}
