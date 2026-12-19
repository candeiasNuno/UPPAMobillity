package mobility.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;
import mobility.errors.PersistenceException;
import mobility.repository.composant.StationSerializer;

class StationSerializerTest {

    //test que l'on garde station avec leur capacite et bike avec le niveau de battery pour les velo electrique 
    @Test
    void roundTripPreservesStationsAndBikeTypes() throws PersistenceException {
        StationSerializer serializer = new StationSerializer();

        Station s1 = new Station("Campus Nord", 5);
        s1.addBike(new Bike("B-101"));
        s1.addBike(new ElectricBike("EB-201", 80));

        Station s2 = new Station("Bibliotheque", 2);

        String serialized = serializer.serializer(List.of(s1, s2));
        List<Station> loaded = serializer.deSerializer(serialized);

        assertEquals(2, loaded.size());

        Station loadedS1 = loaded.get(0);
        assertEquals("Campus Nord", loadedS1.getName());
        assertEquals(5, loadedS1.getCapMax());
        assertEquals(2, loadedS1.getBikes().size());
        assertEquals("B-101", loadedS1.getBikes().get(0).getId());
        assertFalse(loadedS1.getBikes().get(0) instanceof ElectricBike);

        assertEquals("EB-201", loadedS1.getBikes().get(1).getId());
        assertInstanceOf(ElectricBike.class, loadedS1.getBikes().get(1));
        assertEquals(80, ((ElectricBike) loadedS1.getBikes().get(1)).getBatteryLevel());

        Station loadedS2 = loaded.get(1);
        assertEquals("Bibliotheque", loadedS2.getName());
        assertEquals(2, loadedS2.getCapMax());
        assertTrue(loadedS2.getBikes().isEmpty());
    }

    //test si une exeption est lever sur des entre null
    @Test
    void invalidDataOrCapacityThrowsPersistenceException() {
        StationSerializer serializer = new StationSerializer();

        assertThrows(PersistenceException.class, () -> serializer.serializer(null));
        assertThrows(PersistenceException.class, () -> serializer.deSerializer(null));
        assertThrows(PersistenceException.class, () -> serializer.deSerializer("-Station;abc"));
        assertThrows(
                PersistenceException.class,
                () -> serializer.deSerializer("-Station;1|B-1;Bike;-1|B-2;Bike;-1"));
        assertThrows(
                PersistenceException.class,
                () -> serializer.deSerializer("-Station;3|EB-1;ElectricBike;150"));
    }
}
