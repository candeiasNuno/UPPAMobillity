package mobility.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;
import mobility.errors.PersistenceException;
import mobility.repository.InMemoryStationRepository;
import mobility.repository.StationRepository;

class InMemoryStationRepositoryTest {

    //test que InMemoryStationRepository garde une station l'odre des velo , le type et le niveau de battery apres save/load
    @Test
    void saveAndLoadPreservesStationsAndBikes() throws PersistenceException {
        StationRepository repo = new InMemoryStationRepository();

        Station s1 = new Station("Universite Pau Nord", 10);
        s1.addBike(new Bike("B-002"));
        s1.addBike(new ElectricBike("B-001", 100));

        repo.save(List.of(s1));
        List<Station> loaded = repo.load();

        assertEquals(1, loaded.size());
        assertEquals("Universite Pau Nord", loaded.get(0).getName());
        assertEquals(2, loaded.get(0).getBikes().size());
        assertInstanceOf(ElectricBike.class, loaded.get(0).getBikes().get(1));
        assertEquals(100, ((ElectricBike) loaded.get(0).getBikes().get(1)).getBatteryLevel());
    }

    //test si la modification apres save ne modifie les val conserver
    @Test
    void modifyingOriginalAfterSaveDoesNotMutateSnapshot() throws PersistenceException {
        StationRepository repo = new InMemoryStationRepository();

        Station s1 = new Station("Parc Verdun", 5);
        s1.addBike(new Bike("B-004"));

        repo.save(List.of(s1));
        s1.addBike(new Bike("B-999")); // Modification après save

        List<Station> loaded = repo.load();
        assertEquals(1, loaded.get(0).getBikes().size());
        assertEquals("B-004", loaded.get(0).getBikes().get(0).getId());
    }

    //test que repo renvoie une liste vide lorsqu'aucune donnée n'a etait sauvegardée
    @Test
    void loadBeforeSaveReturnsEmptyList() throws PersistenceException {
        StationRepository repo = new InMemoryStationRepository();
        assertTrue(repo.load().isEmpty());
    }

    //test renvoie un exeption si la valeur sauvegarder vaut null
    @Test
    void saveNullThrowsPersistenceException() {
        StationRepository repo = new InMemoryStationRepository();
        assertThrows(PersistenceException.class, () -> repo.save(null));
    }

    //test si un second save remplace les valeur précédente au lieu de le fusionner
    @Test
    void secondSaveReplacesPreviousSnapshot() throws PersistenceException {
        StationRepository repo = new InMemoryStationRepository();

        Station s1 = new Station("Station 1", 2);
        s1.addBike(new Bike("B-1"));
        repo.save(List.of(s1));

        Station s2 = new Station("Station 2", 4);
        s2.addBike(new ElectricBike("EB-2", 75));
        repo.save(List.of(s2));

        List<Station> loaded = repo.load();
        assertEquals(1, loaded.size());
        assertEquals("Station 2", loaded.get(0).getName());
        assertEquals(4, loaded.get(0).getCapMax());
        assertEquals("EB-2", loaded.get(0).getBikes().get(0).getId());
        assertEquals(75, ((ElectricBike) loaded.get(0).getBikes().get(0)).getBatteryLevel());
    }
}