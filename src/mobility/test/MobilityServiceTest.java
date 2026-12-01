package mobility.test;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;

import mobility.*;


public class MobilityServiceTest {

    private User alice;
    private Station campusNord;
    private Station bibliotheque;
    private Bike b104;
    private Bike b105;
    private MobilityService service;
    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setUp(){
        service = new MobilityService();
        start = LocalDateTime.of(2026, 10, 12, 9, 0);
        b104 = new Bike("B-104");
        b105 = new Bike("B-105");
        campusNord = new Station("Campus Nord", 10);
        bibliotheque = new Station("Bibliotheque", 10);
        campusNord.addBike(b104);
        campusNord.addBike(b105);
        alice = new User("000", "Alice");
        end = LocalDateTime.of(2026, 10, 12, 11, 30);
    }

    
    @Test
    void testEmpruntVeloClassique(){
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        assertTrue(rent.isActive());
        assertFalse(campusNord.containsBike(b104));
        assertTrue(b105.isAvailable());
    }

    @Test 
    void testEmpruntVeloElectrique(){
        Bike bike = new ElectricBike("EB-201", 50);
        campusNord.addBike(bike);
        Rental rent = service.rentBike(alice, bike, campusNord, start);
        assertTrue(rent.isActive());
    }

    @Test 
    void testRestitutionVelo(){
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        assertTrue(rent.isActive());

        service.returnBike(rent, bibliotheque,  end);
        assertTrue(bibliotheque.containsBike(b104));
        assertTrue(b104.isAvailable());
        assertFalse(rent.isActive());
    }



}
