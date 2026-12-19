package mobility.repository;
import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;
import mobility.errors.PersistenceException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.sql.*;

public class JdbcStationRepository  implements StationRepository{
/* VARIABLES */
    private final String jdbcUrl; //Chemin vers notre bd

/* CONSTRUCTEUR */
    public JdbcStationRepository(String jdbcUrl){
        if (jdbcUrl == null || jdbcUrl.isBlank()){
            throw new IllegalArgumentException("jdbcUrl ne doit pas être vide");
        }
        this.jdbcUrl = jdbcUrl;
    }

/* METHODES */
    private void initSchema(Connection conn) throws SQLException {
        /*
            Statement sert a pouvoir execute des requetes en sql
            Connection a ouvrir un points d entre sql
        */
        try (Statement st = conn.createStatement()){
            st.execute("PRAGMA foreign_keys = ON");
        st.execute("""
            CREATE TABLE IF NOT EXISTS stations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                cap_max INTEGER NOT NULL CHECK (cap_max > 0)
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS bikes (
                id TEXT PRIMARY KEY,
                station_id INTEGER NOT NULL,
                bike_type TEXT NOT NULL CHECK (bike_type IN ('BIKE', 'ELECTRIC_BIKE')),
                battery_level INTEGER CHECK (
                    battery_level IS NULL OR (battery_level >= 0 AND battery_level <= 100)
                ),
                position_order INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (station_id) REFERENCES stations(id) ON DELETE CASCADE
            )
            """);
        st.execute("""
            CREATE INDEX IF NOT EXISTS idx_bikes_station_order
                ON bikes(station_id, position_order)
            """);
        }
    }
    private int insertStationAndGetId(Connection conn, Station station) throws SQLException {
        String sql = "INSERT INTO stations (name, cap_max) VALUES (?, ?)"; //Preparation de la commande a executer
        /*
            PreparedStatement sert a executer une commande avec des arguments que l on mets a la place des ? dans la requete prepare
            Statement.RETURN_GENERATED_KEYS sert a indique que l on va return l id
        */
        try(PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, station.getName()); // On mets dasn le 1 er ? le name de la station
            ps.setInt(2, station.getCapMax()); // On met dasn le 2 eme ? la capacite max de la station
            ps.executeUpdate(); // On execute la commande Update

            /*
                Sert a return l id de la station
                ResultSet est une sorte de tab que l on peut deplace d indice en indice
                keys.next() avance d 1 ligne et renvoi true si l id est la
            */
            try(ResultSet keys = ps.getGeneratedKeys()){
                if(keys.next()){
                    return keys.getInt(1); // Return l id
                }
            }
        }
        /*
            2eme maniere de renvoyer l'indice au cas ou la 1 er marche pas
        */
        String lookupSql = "SELECT id FROM stations WHERE name = ?"; // Prepare la requete sql qui servira a trouve l id
        try (PreparedStatement ps = conn.prepareStatement(lookupSql)){
            ps.setString(1, station.getName());
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return rs.getInt("id"); //return l id
                }
            }
        }
        throw new SQLException("Impossible de récupérer l'id de la station " + station.getName());
    }
    private void insertBike(Connection conn, int stationId, Bike bike, int positionOrder) throws SQLException{
        /*
            Preparation de la commande sql
        */
        String sql = """
        INSERT INTO bikes (id, station_id, bike_type, battery_level, position_order)
        VALUES (?, ?, ?, ?, ?)
        """;
        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, bike.getId()); // On insert l id
            ps.setInt(2, stationId); // On insert l id de la station
            if(bike instanceof ElectricBike eb){
                ps.setString(3, "ELECTRIC_BIKE");
                ps.setInt(4, eb.getBatteryLevel());
            } else {
                ps.setString(3, "BIKE");
                ps.setNull(4, Types.INTEGER); // on mets null a la place de battery level vu que c est un bike classique 
            }
            ps.setInt(5, positionOrder);
            ps.executeUpdate(); //Executer commande
        }
    }
    private Bike toBike(ResultSet rs) throws SQLException, PersistenceException {
        String id = rs.getString("id");
        String bikeType = rs.getString("bike_type");
        int batteryLevel = rs.getInt("battery_level");
        boolean batteryNull = rs.wasNull(); // Boolean pour savoir si la battery est null ou pas

        if ("ELECTRIC_BIKE".equals(bikeType)) {
            if (batteryNull) {
                throw new PersistenceException(
                    "Niveau de batterie manquant pour le velo électrique " + id);
            }
            try {
                return new ElectricBike(id, batteryLevel); //Creation du Electric Bike
            } catch (RuntimeException e) {
                throw new PersistenceException(
                    "Niveau de batterie invalide pour le velo electrique " + id + " : " + batteryLevel, e);
            }
        }
        if ("BIKE".equals(bikeType)) {
            if (!batteryNull) {
                throw new PersistenceException(
                    "Niveau de batterie inattendu pour le velo classique " + id);
            }
            return new Bike(id);// Creation du bike
        }
        throw new PersistenceException("Type de velo inconnu en base : " + bikeType);
    }
    @Override
    public void save(List<Station> stations) throws PersistenceException{
        if (stations == null){
            throw new PersistenceException("stations = null");
        }
        /*
            Connection conn = DriverManager.getConnection(jdbcUrl) PERMET D OUVRIR LA SESSION SQLITE
        */
        try(Connection conn = openConnection()){
            this.initSchema(conn); // On appel init pour s assure que les tables soit bien cree
            conn.setAutoCommit(false); // Desactive l auto commit pour que l on le fasse manuellement
            try{
                /*
                    On ouvre un statements pour execute du code sql
                    On vide la base pour repartir d une base vide
                */
                try(Statement st = conn.createStatement()){
                    st.execute("DELETE FROM bikes"); 
                    st.execute("DELETE FROM stations");
                }
                
                for(Station station : stations){
                    int stationId = insertStationAndGetId(conn, station); // On recupere l id de la station
                    List<Bike> bikes = station.getBikes(); // On recupere la list des bike de la sations en cours
                    for (int i = 0; i < bikes.size(); i++) {
                        insertBike(conn, stationId, bikes.get(i), i); // On insert chaque bike dans la table Bike
                    }
                }
                conn.commit(); // Sauvegarde
            }catch(SQLException | RuntimeException e){
                try{
                    conn.rollback();
                } catch(SQLException rollbackEx){
                    e.addSuppressed(rollbackEx);
                }
                throw new PersistenceException("Erreur lors de la sauvegarde JDBC", e);
            } finally{
                conn.setAutoCommit(true);
            }
        } catch (SQLException e){
            throw new PersistenceException("Connexion JDBC impossible : " + jdbcUrl, e);
        }
    }
    @Override
    public List<Station> load() throws PersistenceException {
        Map<Integer, Station> stationById = new LinkedHashMap<>(); //Dictionnaire id/stations

        try (Connection conn = openConnection()) {
            initSchema(conn);

            String stationSql = "SELECT id, name, cap_max FROM stations ORDER BY id ASC"; // Preparation de la requete
            /*
                ResultSet sert represent le resulta d une requete SELECT sql
                On execute la requete
            */
            try (PreparedStatement ps = conn.prepareStatement(stationSql); 
            ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    /* recuperation des valeurs de station */
                    int id = rs.getInt("id"); // acces au res id de la requetes , etc
                    String name = rs.getString("name");
                    int capMax = rs.getInt("cap_max");
                    stationById.put(id, new Station(name, capMax)); // On cree l objet stations dans le dict et on l associe a sont ID
                }
            }
            //Preparation de la requetes pour recupere les bikes
            String bikeSql = """
                SELECT id, station_id, bike_type, battery_level, position_order
                FROM bikes
                ORDER BY station_id ASC, position_order ASC, id ASC
                """;
            try (PreparedStatement ps = conn.prepareStatement(bikeSql);
                ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int stationId = rs.getInt("station_id");
                    Station station = stationById.get(stationId); //On recupere la station dans laquelle est range le bike
                    if (station == null) {
                        throw new PersistenceException("Velo orphelin detecte pour station_id = " + stationId);
                    }
                    Bike bike = toBike(rs); // execute la methode to bike
                    try {
                        station.addBike(bike); // add le bike dans la station
                    } catch (RuntimeException e) {
                        throw new PersistenceException(
                            "Impossible d'ajouter le velo " + bike.getId() + " a la station " + station.getName(),
                            e
                        );
                    }
                }
            }

            return new ArrayList<>(stationById.values()); // on return la list de stations
        } catch (SQLException e) {
            throw new PersistenceException("Erreur lors du chargement JDBC", e);
        }
    }
    private Connection openConnection() throws SQLException, PersistenceException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new PersistenceException("Driver SQLite JDBC introuvable dans le classpath", e);
        }
        return DriverManager.getConnection(jdbcUrl);
    }
}
