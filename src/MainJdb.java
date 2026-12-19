import mobility.*;
import mobility.errors.PersistenceException;
import mobility.observer.RentalStatsObserver;
import mobility.repository.JdbcStationRepository;
import mobility.repository.StationRepository;
import mobility.strategy.RentalPricingStrategy;
import mobility.strategy.StrategyLocationForfait;
import mobility.strategy.StrategyLocationMinute;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

public class MainJdb {
    public static void main(String[] args){
        Path dbFile = Paths.get("mobility_demo.db"); // Creation du fichier .db
        String jdbcUrl = "jdbc:sqlite:" + dbFile.toAbsolutePath();
        StationRepository repository = new JdbcStationRepository(jdbcUrl); // Initialisation de la base de donnees 

        MobilityService service = new MobilityService();
        RentalStatsObserver statsObserver = new RentalStatsObserver();
        service.addObserver(statsObserver);

        List<Station> stations;
        try{
            if(Files.notExists(dbFile)){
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
            System.out.println("\n==== ETAT RECHARGE DEPUIS " + dbFile.getFileName() + " ====");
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
