package mobility.strategy;
import mobility.Rental;

public interface RentalPricingStrategy {
    double computePrice(Rental rent);
}
