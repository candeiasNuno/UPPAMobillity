package mobility.observer;

import mobility.Rental;
import mobility.Station;

public interface RentalObeserver {
    void onRentalValid(Rental rent); // Evenement quand emprunt Reussit
    void onReturnRentalValid(Rental rent, Station sta); // Evenement quand retout Reussit
}
