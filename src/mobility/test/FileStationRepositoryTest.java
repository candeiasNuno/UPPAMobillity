package mobility.test;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;
import mobility.errors.PersistenceException;
import mobility.repository.FileStationRepository;
import mobility.repository.StationRepository;

class FileStationRepositoryTest {

    //test la sauvegarde et le rechargement de plusieurs station avec des velo classique electrique et en preservant les types
    @Test
    void saveAndLoadScenarioWithMultipleStationsAndBikes(@TempDir Path tempDir) throws PersistenceException {
        Path file = tempDir.resolve("stations.txt");
        StationRepository repository = new FileStationRepository(file);

        Station stationA = new Station("Campus Nord", 5);
        stationA.addBike(new Bike("B-101"));
        stationA.addBike(new ElectricBike("EB-201", 85));

        Station stationB = new Station("Bibliotheque", 3);
        stationB.addBike(new ElectricBike("EB-202", 40));

        repository.save(List.of(stationA, stationB));
        List<Station> loaded = repository.load();

        assertEquals(2, loaded.size());

        Station loadedA = loaded.get(0);
        assertEquals("Campus Nord", loadedA.getName());
        assertEquals(5, loadedA.getCapMax());
        assertEquals(2, loadedA.getBikes().size());
        assertEquals("B-101", loadedA.getBikes().get(0).getId());
        assertFalse(loadedA.getBikes().get(0) instanceof ElectricBike);
        assertEquals("EB-201", loadedA.getBikes().get(1).getId());
        assertInstanceOf(ElectricBike.class, loadedA.getBikes().get(1));
        assertEquals(85, ((ElectricBike) loadedA.getBikes().get(1)).getBatteryLevel());

        Station loadedB = loaded.get(1);
        assertEquals("Bibliotheque", loadedB.getName());
        assertEquals(3, loadedB.getCapMax());
        assertEquals(1, loadedB.getBikes().size());
        assertEquals("EB-202", loadedB.getBikes().get(0).getId());
        assertInstanceOf(ElectricBike.class, loadedB.getBikes().get(0));
        assertEquals(40, ((ElectricBike) loadedB.getBikes().get(0)).getBatteryLevel());
    }

    //test que load n'echoue pas alors que le fichier de persistance n'existe pas encore
    @Test
    void loadWhenFileDoesNotExistReturnsEmptyList(@TempDir Path tempDir) throws PersistenceException {
        Path missingFile = tempDir.resolve("inexistant.txt");
        StationRepository repository = new FileStationRepository(missingFile);

        List<Station> loaded = repository.load();

        assertNotNull(loaded);
        assertTrue(loaded.isEmpty());
    }

    //test si load leve une exeption lorsqu'un fichier contient une ligne invalide
    @Test
    void loadInvalidFileThrowsPersistenceException(@TempDir Path tempDir) throws Exception {
        Path invalidFile = tempDir.resolve("corrompu.txt");
        Files.writeString(invalidFile, "#Campus Nord;1|B-101;Bike;-1|EB-201;ElectricBike;50");

        StationRepository repository = new FileStationRepository(invalidFile);

        assertThrows(PersistenceException.class, repository::load);
    }
}