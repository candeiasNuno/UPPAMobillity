package mobility.test;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import mobility.Bike;


public class BikeTest {

    //on test si un velo peut etre emprunter
    @Test 
    void bikeCanBeRented(){
        Bike bike1 = new Bike("B-201");
        assertTrue(bike1.canBeRented());

    }

}
