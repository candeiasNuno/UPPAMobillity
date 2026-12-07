package mobility.mobility_errors;

public class RentalRejectedException 
extends IllegalStateException{
    public RentalRejectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
