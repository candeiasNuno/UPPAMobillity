package mobility.repository.composant;

import java.util.ArrayList;
import java.util.List;
import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;
import mobility.errors.PersistenceException;

/*
    FORMAT CONVERTION:
    #nomStation;capaciteStation|idVelo;typeVelo;batterieVelo|idVelo;typeVelo;batterieVelo
    MODIFICATION STATION : getCapMax | getBikes
*/
public class StationSerializer {
    public String serializer(List<Station> stations) throws PersistenceException{
        if(stations == null){
            throw new PersistenceException("Stations = null");
        }
        String message = "";
        for(Station sta : stations){
            message += "#" + sta.getName() + ";" + sta.getCapMax(); // nomStation;capaciteStation
            for(Bike b : sta.getBikes()){
                int niveauBatterie = -1;
                String typeVelo = b.getClass().getSimpleName();
                if(b instanceof ElectricBike){
                    niveauBatterie = ((ElectricBike)b).getBatteryLevel(); // On recupere le niveau de batterie
                }
                message += "|" + b.getId() + ";" + typeVelo + ";" + niveauBatterie; 
                // |idVelo;typeVelo;batterieVelo
            }
        }
        return message;
    }
    public List<Station> deSerializer(String message) throws PersistenceException{
        if (message == null) {
            throw new PersistenceException("Message = null");
        }
        if (message.isEmpty()) {
            return new ArrayList<>();
        }
        List<Station> stations = new ArrayList<>();
        /*
            Decoupe en blocks . Chaque block represente 1 station
        */
        String[] blocks = message.split("#");

        for (String block : blocks) {
            if (block.isEmpty()) {
                continue;
            }
            try {
                /* Decoupe le block Stations */
                String[] parts = block.split("\\|");
                String[] stationFields = parts[0].split(";");

                /* Verifie si les 2 champs de Station sont bien present*/
                if (stationFields.length != 2) {
                    throw new PersistenceException("Format de station invalide : " + parts[0]);
                }

                String nomStation = stationFields[0];
                int capaciteStation = Integer.parseInt(stationFields[1]);
                Station station = new Station(nomStation, capaciteStation); // Creation de la station

                for (int i = 1; i < parts.length; i++) {
                    /* Decoupe les en block Les velos */
                    String[] bikeFields = parts[i].split(";");
                    /* Verifie que les 3 champ sont bien present */
                    if (bikeFields.length != 3) {
                        throw new PersistenceException("Format de vélo invalide : " + parts[i]);
                    }

                    String idVelo = bikeFields[0];
                    String typeVelo = bikeFields[1];
                    int batterie = Integer.parseInt(bikeFields[2]);
                    /* Creation du velo selon sont type  */
                    Bike bike;
                    if ("ElectricBike".equals(typeVelo)) {
                        bike = new ElectricBike(idVelo, batterie);
                    } else if ("Bike".equals(typeVelo)) {
                        bike = new Bike(idVelo);
                    } else {
                        throw new PersistenceException("Type de vélo inconnu : " + typeVelo);
                    }

                    station.addBike(bike); // On l ajoute a la sation cree precedaments
                }
                stations.add(station); // Ajout de la station dans la List
            } catch (IllegalArgumentException | IllegalStateException e) {
                throw new PersistenceException("Erreur lors de la désérialisation : " + block, e); 
                // Recupere les erreur possible lords des conversion, etc
            }
        }
        return stations;
    }
}


