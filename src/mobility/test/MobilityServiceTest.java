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

    //test l'emprunt d'un velo classique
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

    //test l'emprunt d'un velo electrique
    @Test 
    void testEmpruntVeloElectrique(){
        Bike bike = new ElectricBike("EB-201", 50);
        campusNord.addBike(bike);
        Rental rent = service.rentBike(alice, bike, campusNord, start);
        assertTrue(rent.isActive());
        

    }

    //test la restitution d'un velo dans une station valide et test le bon arret de la location
    @Test 
    void testRestitutionVelo(){
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        assertTrue(rent.isActive());

        service.returnBike(rent, bibliotheque,  end);
        assertTrue(bibliotheque.containsBike(b104));
        assertTrue(b104.isAvailable());
        assertFalse(rent.isActive());
    }

    //test l'emprunt d'un velo electrique en dessous du seuil et verifie que les valeur reste dans leur etat initial
    @Test 
    void batterieInsuffusante(){
        Bike bike = new ElectricBike("EB-201", 5);
        campusNord.addBike(bike);
        assertThrows(IllegalStateException.class,
        () -> service.rentBike(alice, bike, campusNord, start));
        assertTrue(campusNord.containsBike(bike));
        assertTrue(bike.isAvailable());

        
    }

    //test d'emprunt d'un meme velo par deux utilisateur et verifie que la premiere location reste active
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

    //test d'un velo indisponible, que le velo reste dans la station et que aucune location n'est etait cree 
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


    //test qu'un velo ne peut pas etre restituer dans une station pleinne, la location reste active et le velo n'est pas disponible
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


    //test si le calcule de prix par minute calcule correctement
    @Test
    void calculPrixMinuteDixMinutes(){
        LocalDateTime finDixMin = start.plusMinutes(10); // Rajoute 10min par rapport start
        Rental rent = service.rentBike(alice, b104, campusNord, start);
        service.returnBike(rent, bibliotheque, finDixMin);

        double prix = service.costOfRentalFinish(rent, new StrategyLocationMinute());
        assertEquals(0.50, prix, 1e-6);//1e-6 c est pour les nombre apres la virgule
        assertFalse(rent.isActive());
    }


    //test pour un emprunt de moins d'une minute que le prix de base est de 2 et que aucune valeur de prix par minute sois ajouter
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


    //test si deux strategy peuvent etre evaluer separement sur la meme location et que tout se termine sans modifier l'état de base, de plus il verifie que les heure de début et de fin reste coherante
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

    //test qu'une location active ne peut pas encore avoir de prix de location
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

    //test si pour les valeur des trategy , ne peuvent etre egale a null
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

    //test si les deux observateur ne s'ecrase pas ou ne se bloque pas l'un avec l'autre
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

    //test qu'un observateur retiré du service ne reçoit plus les notifications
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

    //test qu'un observateur n'incrementent pas les conteur en cas de refus et ne touche pas au valeur deja enregistrees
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

    //test si un observeur defaillant ne bloque pas le reste du code l'operation location/retour et les notification de l'autre observeur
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

}
