package mobility.test;

import org.junit.jupiter.api.Test;

import mobility.Bike;
import mobility.ElectricBike;

import static org.junit.jupiter.api.Assertions.*;

class ElectricBikeTest {
    @Test
    void batteryAtThresholdAllowsRental() {
        Bike bike1 = new ElectricBike("EB-201", 10);
        assertTrue(bike1.canBeRented());
    }
    @Test
    void batteryBelowThresholdDeniesRental() {
        Bike bike2 = new ElectricBike("EB-202", 5);
        assertFalse(bike2.canBeRented());
    }
    @Test
    void batteryAboveThresholdAllowsRental() {
        Bike bike3 = new ElectricBike("EB-203", 50);
        assertTrue(bike3.canBeRented());
    }
    @Test
    void batteryPositive(){
        assertThrows(IllegalArgumentException.class,
        () -> new ElectricBike("EB-NEG", -1));
    }
    @Test 
    void batteryAboveMaxThrowsException(){
        assertThrows(IllegalArgumentException.class,
        () -> new ElectricBike("EB-NEG",101));
    }

}