package mobility.observer;
import mobility.Rental;

public interface RentalObserver {
    void onRentalValid(Rental rent); // Evenement quand emprunt Reussit
    void onReturnRentalValid(Rental rent); // Evenement quand retout Reussit
}
