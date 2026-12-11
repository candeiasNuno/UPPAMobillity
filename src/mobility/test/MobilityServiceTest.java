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
    private Bike b106;
    private MobilityService service;
    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setUp(){
        service = new MobilityService();
        start = LocalDateTime.of(2026, 10, 12, 9, 0);
        b104 = new Bike("B-104");
        b105 = new Bike("B-105");
        b106 = new Bike("B-106");
        b106.setAvailable(false);
        campusNord = new Station("Campus Nord", 10);
        bibliotheque = new Station("Bibliotheque", 1);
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
        assertEquals(alice, rent.getUser());
        assertEquals(b104, rent.getBike());
        assertFalse(b104.isAvailable());
        assertTrue(campusNord.containsBike(b105));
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

    @Test 
    void batterieInsuffusante(){
        Bike bike = new ElectricBike("EB-201", 5);
        campusNord.addBike(bike);
        assertThrows(IllegalStateException.class,
        () -> service.rentBike(alice, bike, campusNord, start));
        assertTrue(campusNord.containsBike(bike));
        assertTrue(bike.isAvailable());

        
    }

    @Test 
    void empruntMemeVelo(){
        Bike bike = new ElectricBike("EB-201", 50);
        User bob = new User("001", "Bob");
        campusNord.addBike(bike);
        Rental rent = service.rentBike(alice, bike, campusNord, start);
        assertThrows(IllegalStateException.class,
        () -> service.rentBike(bob, bike, campusNord, start));
        assertTrue(rent.isActive());
    }

    @Test
    void restitutionStationFull(){
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        bibliotheque.addBike(b105);
        assertThrows(IllegalStateException.class,
        () -> service.returnBike(rent, bibliotheque,  end));
        assertTrue(rent.isActive());
        assertFalse(b104.isAvailable());
        assertTrue(bibliotheque.isFull());
        assertFalse(bibliotheque.containsBike(b104));

    }

    @Test
    void empruntVeloIndisponible(){
        bibliotheque.addBike(b106);
        assertThrows(
            Throwable.class,
            () -> service.rentBike(alice, b106, bibliotheque, start)
        );  
    }

    @Test
    void returnStationFullV2(){
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        bibliotheque.addBike(b106);
        assertThrows(
            Throwable.class,
            () -> service.returnBike(rent, bibliotheque, end)
        );
    }




}
