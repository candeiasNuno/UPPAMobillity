package mobility.test;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import mobility.*;
import mobility.errors.RentalRejectedException;
import mobility.errors.StationFullException;
import mobility.strategy.RentalPricingStrategy;
import mobility.strategy.StrategyLocationForfait;
import mobility.strategy.StrategyLocationMinute;
import mobility.observer.RentalObserver;
import mobility.observer.RentalStatsObserver;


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
    void empruntVeloIndisponible(){
        bibliotheque.addBike(b106);
        assertThrows(
            RentalRejectedException.class,
            () -> service.rentBike(alice, b106, bibliotheque, start)
        ); 
        assertTrue(bibliotheque.containsBike(b106)); 
        assertFalse(b106.isAvailable());
    }

    @Test
    void returnStationFullV2(){
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        bibliotheque.addBike(b106);
        assertThrows(
            StationFullException.class,
            () -> service.returnBike(rent, bibliotheque, end)
        );
        assertTrue(rent.isActive());
        assertFalse(b104.isAvailable());
    }

    @Test
    void calculPrixMinuteDixMinutes(){
        LocalDateTime finDixMin = start.plusMinutes(10); // Rajoute 10min par rapport start
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        service.returnBike(rent, bibliotheque, finDixMin);

        double prix = service.costOfRentalFinish(rent, new StrategyLocationMinute());
        assertEquals(0.50, prix, 1e-6);//1e-6 c est pour les nombre apres la virgule
        assertFalse(rent.isActive());
    }

    @Test
    void dureeInferieureUneMinute() {
        LocalDateTime finTrenteSec = start.plusSeconds(30); // Rajoute 30sec a start
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        service.returnBike(rent, bibliotheque, finTrenteSec);

        double prixMinute = service.costOfRentalFinish(rent, new StrategyLocationMinute()); // StrategyMinute
        double prixForfait = service.costOfRentalFinish(rent, new StrategyLocationForfait()); // StrategyForfait

        assertEquals(0.0, prixMinute, 1e-6);
        assertEquals(2.0, prixForfait, 1e-6);
    }

    @Test
    void memeLocationDeuxStrategies() {
        LocalDateTime finDixMin = start.plusMinutes(10);
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        service.returnBike(rent, bibliotheque, finDixMin);

        RentalPricingStrategy minute = new StrategyLocationMinute();
        RentalPricingStrategy forfait = new StrategyLocationForfait();

        double coutMinute = service.costOfRentalFinish(rent, minute);
        double coutForfait = service.costOfRentalFinish(rent, forfait);

        assertEquals(0.50, coutMinute, 1e-6);
        assertEquals(2.0, coutForfait, 1e-6);
        assertFalse(rent.isActive());
        assertEquals(start, rent.getStartTime());
        assertEquals(finDixMin, rent.getReturnTime());
    }

    @Test
    void calculPrixLocationEncoreActive() {
        Rental rent = service.rentBike(alice, b104, campusNord, start);

        assertThrows(
            IllegalStateException.class,
            () -> service.costOfRentalFinish(rent, new StrategyLocationMinute())
        );
        assertThrows(
            IllegalStateException.class,
            () -> service.costOfRentalFinish(rent, new StrategyLocationForfait())
        );
    }

    @Test
    void calculPrixParametresInvalides() {
        LocalDateTime finDixMin = start.plusMinutes(10);
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        service.returnBike(rent, bibliotheque, finDixMin);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.costOfRentalFinish(rent, null)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> service.costOfRentalFinish(null, new StrategyLocationForfait())
        );
    }

    @Test
    void observerNotifieEnCasDeSuccesAvecPlusieursObservateurs() {
        RentalStatsObserver stats1 = new RentalStatsObserver();
        RentalStatsObserver stats2 = new RentalStatsObserver();

        service.addObserver(stats1);
        service.addObserver(stats2);

        Rental rent = service.rentBike(alice, b104, campusNord, start);
        assertEquals(1, stats1.getSuccesRental());
        assertEquals(0, stats1.getSuccesReturn());
        assertEquals(1, stats2.getSuccesRental());
        assertEquals(0, stats2.getSuccesReturn());

        service.returnBike(rent, bibliotheque, end);
        assertEquals(1, stats1.getSuccesRental());
        assertEquals(1, stats1.getSuccesReturn());
        assertEquals(1, stats2.getSuccesRental());
        assertEquals(1, stats2.getSuccesReturn());
    }

    @Test
    void observerRetireNeRecoitPlusLesNotifications() {
        RentalStatsObserver stats = new RentalStatsObserver();
        service.addObserver(stats);

        Rental rent = service.rentBike(alice, b104, campusNord, start);
        assertEquals(1, stats.getSuccesRental());

        service.removeObserver(stats);
        service.returnBike(rent, bibliotheque, end);
        assertEquals(0, stats.getSuccesReturn());
    }

    @Test
    void observerNonNotifieEnCasDeRefus() {
        RentalStatsObserver stats = new RentalStatsObserver();
        service.addObserver(stats);

        // Refus d emprunt(velo indisponible)
        bibliotheque.addBike(b106);
        assertThrows(
            RentalRejectedException.class,
            () -> service.rentBike(alice, b106, bibliotheque, start)
        );
        assertEquals(0, stats.getSuccesRental());
        assertEquals(0, stats.getSuccesReturn());

        // Emprunt valide puis refus de restitution(station pleine)
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        assertEquals(1, stats.getSuccesRental());

        assertThrows(
            StationFullException.class,
            () -> service.returnBike(rent, bibliotheque, end)
        );
        assertEquals(1, stats.getSuccesRental());
        assertEquals(0, stats.getSuccesReturn());
    }

    @Test
    void defaillanceUnObservateurNeBloquePasOperationNiAutresObservateurs() {
        RentalObserver observateurDefaillant = new RentalObserver() {
            // On cree des erreurs expres pour le teste
            @Override
            public void onRentalValid(Rental rent) {
                throw new RuntimeException("Panne simule sur emprunt");
            }

            @Override
            public void onReturnRentalValid(Rental rent) {
                throw new RuntimeException("Panne simule sur retour");
            }
        };
        RentalStatsObserver stats = new RentalStatsObserver();
        service.addObserver(observateurDefaillant);
        service.addObserver(stats);
        Rental rent = assertDoesNotThrow(() -> service.rentBike(alice, b104, campusNord, start));
        assertTrue(rent.isActive());
        assertEquals(1, stats.getSuccesRental());
        assertDoesNotThrow(() -> service.returnBike(rent, bibliotheque, end));
        assertFalse(rent.isActive());
        assertEquals(1, stats.getSuccesReturn());
    }

    @Test
    void empruntVeloAbsentDeLaStationNeModifiePasEtat() {
        Bike horsStation = new Bike("B-999");
        int tailleAvant = campusNord.getBikes().size();
        assertThrows(
            RentalRejectedException.class,
            () -> service.rentBike(alice, horsStation, campusNord, start)
        );
        assertEquals(tailleAvant, campusNord.getBikes().size());
        assertFalse(campusNord.containsBike(horsStation));
        assertTrue(horsStation.isAvailable());
    }

    @Test
    void empruntAvecParametreNullLeveExceptionSansEffetDeBord() {
        int tailleAvant = campusNord.getBikes().size();
        assertThrows(
            IllegalArgumentException.class,
            () -> service.rentBike(null, b104, campusNord, start)
        );
        assertEquals(tailleAvant, campusNord.getBikes().size());
        assertTrue(campusNord.containsBike(b104));
        assertTrue(b104.isAvailable());
    }

}
