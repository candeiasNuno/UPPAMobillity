package mobility;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ElectricBikeTest {
    @Test
    void batteryAtThresholdAllowsRental() {
        Bike bike = new ElectricBike("EB-201", 10);
        assertTrue(bike.canBeRented());
    }
}