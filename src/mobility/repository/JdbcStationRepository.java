package mobility.repository;
import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;
import mobility.errors.PersistenceException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
}
