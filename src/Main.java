import mobility.*;
import mobility.errors.PersistenceException;
import mobility.observer.RentalStatsObserver;
import mobility.repository.FileStationRepository;
import mobility.repository.StationRepository;
import mobility.strategy.RentalPricingStrategy;
import mobility.strategy.StrategyLocationForfait;
import mobility.strategy.StrategyLocationMinute;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
/*
    IMPORTANT : POUR LE SCENARIO DE DEMONSTRATION SI VOUS COMPILES PLUSIERS FOIS CE SCENARIO (3 FOIS) CELA VIDERA 1 DES 2 STATIONS 
    ET DONC LES PROCHAIN COMPILATION N AFFICHERONS PAS DE DEMO VU QU UNE STATION EST VIDE

    POUR REGLE SE PROBLEME VEILLEUZ SUPPRIME LE FICHIER "stationsTp7.txt" AINCI VOUS POURRAIS RE COMPILE 3 NOUVEL FOIS
    SE PROBLMEME VIENS DE NOTRE CHOIX DE FAIRE LA DEMO AVEC LE FICHIER TXT ET NON EN MEMOIRE RAM 
    CAR ON TROUVE QUE C EST PLUS VISUELLE D AVOIR ACCES AUX FICHIER TEXTE POUR L EVOLUTION DES STATIONS
*/
public class Main {
    public static void main(String[] args){
        Path saveFile = Paths.get("stationsTp7.txt"); //Chemin vers notre fichier 
        StationRepository repository = new FileStationRepository(saveFile); // Cretaion du repositoire de sauvegarde

        MobilityService service = new MobilityService();
        RentalStatsObserver statsObserver = new RentalStatsObserver();
        service.addObserver(statsObserver);

        List<Station> stations;
        try{
            if(Files.notExists(saveFile)){
                System.out.println("==== SCENARIO CREE ====");
                
                Station stat1 = new Station("Universite Pau Nord", 10);
                Bike eleBike1 = new ElectricBike("B-001", 100);
                Bike bike1 = new Bike("B-002");

                Station stat2 = new Station("Parc Verdun", 7);
                Bike eleBike2 = new ElectricBike("B-003", 88);
                Bike bike2 = new Bike("B-004");

                stat1.addBike(bike1);
                stat1.addBike(eleBike1);
                stat2.addBike(bike2);
                stat2.addBike(eleBike2);

                stations = List.of(stat1, stat2);
            } else{
                System.out.println("==== SCENARIO CHARGE ====");
                stations = repository.load(); // On recupere les stations
            }
        if (stations.size() >= 2 && !stations.get(0).getBikes().isEmpty()){
            Station origine = stations.get(0);
            Station destination = stations.get(1);
            Bike veloEmprunte = origine.getBikes().get(0);
            User alice = new User("U-001", "Alice");

            LocalDateTime debut = LocalDateTime.of(2026, 12, 18, 9, 0);
            LocalDateTime fin = debut.plusMinutes(25);

            System.out.println("=== DEMO LOCATION ===");
            Rental location = service.rentBike(alice, veloEmprunte, origine, debut);
            service.returnBike(location, destination, fin);
            
            RentalPricingStrategy strategieMinute = new StrategyLocationMinute();
            RentalPricingStrategy strategieForfait = new StrategyLocationForfait();

            double coutMinute = service.costOfRentalFinish(location, strategieMinute);
            double coutForfait = service.costOfRentalFinish(location, strategieForfait);

            System.out.println("  - Cout (minute)  | Prix : " + coutMinute + " EUR");
            System.out.println("  - Cout (forfait) | Prix : " + coutForfait + " EUR");
            System.out.println("  - Stats observateur | Emprunts : " + statsObserver.getSuccesRental() + " | Retours : " + statsObserver.getSuccesReturn());
        }
        repository.save(stations);

        List<Station> reloaded = repository.load();
            System.out.println("\n==== ETAT RECHARGE DEPUIS " + saveFile.getFileName() + " ====");
            System.out.println("Nombre de stations : " + reloaded.size());
            for (Station s : reloaded) {
                System.out.println(" - Station " + s.getName() + " (capacite max : " + s.getCapMax() + ")");
                for (Bike b : s.getBikes()) {
                    if (b instanceof ElectricBike eb) {
                        System.out.println(
                            "    * ElectricBike | ID : " + eb.getId()
                                + " | Batterie : " + eb.getBatteryLevel() + "%"
                        );
                    } else {
                        System.out.println("    * Bike | ID : " + b.getId());
                    }
                }
            }
        
    } catch (PersistenceException e){
        System.err.println("Erreur de persistance : " + e.getMessage());
    }
        

    }
        

}
