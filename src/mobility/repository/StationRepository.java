package mobility.repository;
import mobility.Station;
import java.util.List;
import mobility.errors.PersistenceException;

public interface StationRepository {
    void save(List<Station> stations) throws PersistenceException;
    List<Station> load() throws PersistenceException;
}
/*
    FORMAT CONVERTION:
    nomStation;capaciteStation;idVelo;typeVelo;batterieVelo|idVelo;typeVelo;batterieVelo;-nomStation;capaciteStation;-
*/