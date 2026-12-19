package mobility.test;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;
import mobility.errors.PersistenceException;
import mobility.repository.JdbcStationRepository;
import mobility.repository.StationRepository;

class JdbcStationRepositoryTest {

    private String jdbcUrl(Path tempDir) {
        return "jdbc:sqlite:" + tempDir.resolve("test_mobility.db").toAbsolutePath();
    }

    @Test
    void saveAndLoadPreservesStationsOrderAndBikeTypes(@TempDir Path tempDir) throws PersistenceException {
        StationRepository repo = new JdbcStationRepository(jdbcUrl(tempDir));

        Station s1 = new Station("Universite Pau Nord", 10);
        s1.addBike(new Bike("B-002"));
        s1.addBike(new ElectricBike("B-001", 100));

        Station s2 = new Station("Parc Verdun", 7);

        repo.save(List.of(s1, s2));
        List<Station> loaded = repo.load();

        assertEquals(2, loaded.size());

        Station loadedS1 = loaded.get(0);
        assertEquals("Universite Pau Nord", loadedS1.getName());
        assertEquals(10, loadedS1.getCapMax());
        assertEquals(2, loadedS1.getBikes().size());
        assertEquals("B-002", loadedS1.getBikes().get(0).getId());
        assertFalse(loadedS1.getBikes().get(0) instanceof ElectricBike);

        assertEquals("B-001", loadedS1.getBikes().get(1).getId());
        assertInstanceOf(ElectricBike.class, loadedS1.getBikes().get(1));
        assertEquals(100, ((ElectricBike) loadedS1.getBikes().get(1)).getBatteryLevel());

        Station loadedS2 = loaded.get(1);
        assertEquals("Parc Verdun", loadedS2.getName());
        assertEquals(7, loadedS2.getCapMax());
        assertTrue(loadedS2.getBikes().isEmpty());
    }

    @Test
    void loadOnFreshDatabaseReturnsEmptyList(@TempDir Path tempDir) throws PersistenceException {
        StationRepository repo = new JdbcStationRepository(jdbcUrl(tempDir));
        List<Station> loaded = repo.load();
        assertNotNull(loaded);
        assertTrue(loaded.isEmpty());
    }

    @Test
    void saveNullThrowsPersistenceException(@TempDir Path tempDir) {
        StationRepository repo = new JdbcStationRepository(jdbcUrl(tempDir));
        assertThrows(PersistenceException.class, () -> repo.save(null));
    }

    @Test
    void secondSaveReplacesPreviousSnapshot(@TempDir Path tempDir) throws PersistenceException {
        StationRepository repo = new JdbcStationRepository(jdbcUrl(tempDir));

        Station s1 = new Station("Station 1", 3);
        s1.addBike(new Bike("B-10"));
        repo.save(List.of(s1));

        Station s2 = new Station("Station 2", 5);
        s2.addBike(new ElectricBike("EB-20", 75));
        repo.save(List.of(s2));

        List<Station> loaded = repo.load();
        assertEquals(1, loaded.size());
        assertEquals("Station 2", loaded.get(0).getName());
        assertEquals(5, loaded.get(0).getCapMax());
        assertEquals(1, loaded.get(0).getBikes().size());
        assertEquals("EB-20", loaded.get(0).getBikes().get(0).getId());
        assertEquals(75, ((ElectricBike) loaded.get(0).getBikes().get(0)).getBatteryLevel());
    }

    @Test
    void inconsistentBikeRowThrowsPersistenceException(@TempDir Path tempDir) throws Exception {
        String url = jdbcUrl(tempDir);
        StationRepository repo = new JdbcStationRepository(url);
        repo.load(); // Crée le schéma

        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement()) {
            st.execute("INSERT INTO stations (name, cap_max) VALUES ('Station Test', 5)");
            st.execute("""
                INSERT INTO bikes (id, station_id, bike_type, battery_level, position_order)
                VALUES ('EB-NULL', 1, 'ELECTRIC_BIKE', NULL, 0)
                """);
        }

        assertThrows(PersistenceException.class, repo::load);
    }

    @Test
    void classicBikeWithBatteryThrowsPersistenceException(@TempDir Path tempDir) throws Exception {
        String url = jdbcUrl(tempDir);
        StationRepository repo = new JdbcStationRepository(url);
        repo.load(); // Crée le schéma

        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement()) {
            st.execute("INSERT INTO stations (name, cap_max) VALUES ('Station Test', 5)");
            st.execute("""
                INSERT INTO bikes (id, station_id, bike_type, battery_level, position_order)
                VALUES ('B-BAD', 1, 'BIKE', 50, 0)
                """);
        }

        assertThrows(PersistenceException.class, repo::load);
    }

    @Test
    void saveFailureRollsBackPreviousSnapshot(@TempDir Path tempDir) throws PersistenceException {
        StationRepository repo = new JdbcStationRepository(jdbcUrl(tempDir));

        // 1. Sauvegarde initiale valide
        Station s1 = new Station("Campus Nord", 5);
        s1.addBike(new Bike("B-100"));
        repo.save(List.of(s1));

        // 2. Tentative de sauvegarde invalide (même nom de station -> violation UNIQUE)
        Station dup1 = new Station("Doublon", 5);
        Station dup2 = new Station("Doublon", 3);

        assertThrows(PersistenceException.class, () -> repo.save(List.of(dup1, dup2)));

        // 3. Vérifie que le rollback a bien conservé l'état initial
        List<Station> loaded = repo.load();
        assertEquals(1, loaded.size());
        assertEquals("Campus Nord", loaded.get(0).getName());
        assertEquals(1, loaded.get(0).getBikes().size());
        assertEquals("B-100", loaded.get(0).getBikes().get(0).getId());
    }

    @Test
    void duplicateBikeIdRollsBackPreviousSnapshot(@TempDir Path tempDir) throws PersistenceException {
        StationRepository repo = new JdbcStationRepository(jdbcUrl(tempDir));

        Station initiale = new Station("Gare", 4);
        initiale.addBike(new ElectricBike("EB-1", 90));
        repo.save(List.of(initiale));

        // Même ID de vélo dans deux stations -> violation PRIMARY KEY sur bikes.id
        Station sA = new Station("Station A", 5);
        sA.addBike(new Bike("B-DUP"));
        Station sB = new Station("Station B", 5);
        sB.addBike(new Bike("B-DUP"));

        assertThrows(PersistenceException.class, () -> repo.save(List.of(sA, sB)));

        List<Station> loaded = repo.load();
        assertEquals(1, loaded.size());
        assertEquals("Gare", loaded.get(0).getName());
        assertEquals(1, loaded.get(0).getBikes().size());
        assertEquals("EB-1", loaded.get(0).getBikes().get(0).getId());
    }
}