package mobility.test;

import org.junit.jupiter.api.Test;

import mobility.Bike;
import mobility.ElectricBike;

import static org.junit.jupiter.api.Assertions.*;

class ElectricBikeTest {

    //test si un velo éléctrique a pile 10 de battery peut etre emprunter
    @Test
    void batteryAtThresholdAllowsRental() {
        Bike bike1 = new ElectricBike("EB-201", 10);
        assertTrue(bike1.canBeRented());
    }

    //test si un velo en dessous de 10 de batterie peut etre emprunter
    @Test
    void batteryBelowThresholdDeniesRental() {
        Bike bike2 = new ElectricBike("EB-202", 5);
        assertFalse(bike2.canBeRented());
    }

    //test si un velo avec une battery au dessus du seuil demandé peut etre emprunter
    @Test
    void batteryAboveThresholdAllowsRental() {
        Bike bike3 = new ElectricBike("EB-203", 50);
        assertTrue(bike3.canBeRented());
    }

    //test si un velo avec une battery negative peut etre emprunter
    @Test
    void batteryPositive(){
        assertThrows(IllegalArgumentException.class,
        () -> new ElectricBike("EB-NEG", -1));
    }

    //test si un velo avec une batterie supperieur au max peut etre emprunter
    @Test 
    void batteryAboveMaxThrowsException(){
        assertThrows(IllegalArgumentException.class,
        () -> new ElectricBike("EB-NEG",101));
    }

}