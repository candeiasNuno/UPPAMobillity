package mobility.mobility_errors;

public class StationFullException 
extends RentalRejectedException {
    public StationFullException(Throwable cause){
        super("Station Full", cause);
    }
}
