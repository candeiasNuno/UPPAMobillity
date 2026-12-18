package mobility.repository;
import java.util.ArrayList;
import java.util.List;
import mobility.Station;
import mobility.errors.PersistenceException;
import mobility.repository.composant.StationSerializer;

public class InMemoryStationRepository implements StationRepository{
/* VARIABLES */    
    private final StationSerializer serializer;
    private String saveInmemory;

/* CONSTRUCTEUR */
    public InMemoryStationRepository(){
        this.serializer = new StationSerializer();
        this.saveInmemory = null;
    }

/* METHODES */
    @Override
    public void save(List<Station> stations) throws PersistenceException{
        this.saveInmemory = this.serializer.serializer(stations);
    }

    @Override
    public List<Station> load() throws PersistenceException{
        if (this.saveInmemory == null){
            return new ArrayList<>();
        }

        return this.serializer.deSerializer(this.saveInmemory);
    }

}
