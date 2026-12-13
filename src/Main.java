import mobility.*;
import mobility.errors.PersistenceException;
import mobility.repository.FileStationRepository;
import mobility.repository.StationRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args){
        Path saveFile = Paths.get("stationsTp6.txt"); //Chemin vers notre fichier 
        StationRepository repository = new FileStationRepository(saveFile); // Cretaion du repositoire de sauvegarde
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
                repository.save(stations);
            } else{
                System.out.println("==== SCENARIO CHARGE ====");
                stations = repository.load(); // On recupere les stations
            }
        List<Station> reloaded = repository.load(); // On les reload dans un autre objet comme demande dans le TP6
        System.out.println("--- Nombre de Stations recharge : " + reloaded.size() + " ---");
        for(Station s : reloaded){
            System.out.println(" -- Station " + s.getName() + " (capacite max : " + s.getCapMax() + ")");
            for(Bike b : s.getBikes()){
                if(b instanceof ElectricBike eb){
                    System.out.println("  - Electrique Bike | ID : " + eb.getId() + " Batterie : " + eb.getBatteryLevel() + "%");
                } else{
                    System.out.println("  - Bike | ID : " + b.getId());
                }
            }
        }
        
    } catch (PersistenceException e){
        System.err.println("Erreur de persistance : " + e.getMessage());
    }
        

    }
        

}
