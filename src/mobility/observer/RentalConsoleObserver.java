package mobility.observer;
import mobility.Rental;

public class RentalConsoleObserver implements RentalObserver{
/* METHODES */
    @Override
    public void onRentalValid(Rental rent){
        if(rent == null){
            throw new IllegalArgumentException("Rental est null");
        }
        String message = "[AFFICHAGE][EMPRUNT REUSSIT] : " + rent.getUser().getName() + " a emprunte le velo " + rent.getBike().getId();
        System.out.println(message);
    }
    @Override
    public void onReturnRentalValid(Rental rent){
        if(rent == null){
            throw new IllegalArgumentException("Rental est null");
        }
        String message = "[AFFICHAGE][RETOUR REUSSIT] : " + rent.getUser().getName() + " a restitue le velo " + rent.getBike().getId() 
        + " a l'heure suivante : " + rent.getReturnTime();
        System.out.println(message);
    }
}
