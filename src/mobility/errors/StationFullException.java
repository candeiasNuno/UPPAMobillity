package mobility.errors;

public class StationFullException 
extends RentalRejectedException {
    public StationFullException(){
        super("Station Full", null);
    }
}
