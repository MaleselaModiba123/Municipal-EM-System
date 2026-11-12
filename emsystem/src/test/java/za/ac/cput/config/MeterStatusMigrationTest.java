package za.ac.cput.config;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

class MeterStatusMigrationTest {
    @Test void upgradeBackfillsAvailableMetersPreservesBlocksAndEnforcesAssignment() throws Exception {
        String url = "jdbc:h2:mem:lifecycleMigration;MODE=MySQL;DB_CLOSE_DELAY=-1";
        Flyway.configure().dataSource(url, "sa", "").target("4").load().migrate();
        try (var connection = DriverManager.getConnection(url, "sa", ""); var sql = connection.createStatement()) {
            sql.executeUpdate("INSERT INTO zones(zone_id,district,area) VALUES(1,'Test','Test')");
            sql.executeUpdate("INSERT INTO users(user_id,name,email,password,zone_id) VALUES('9001015800001','Test','migration@example.test','unused',1)");
            sql.executeUpdate("INSERT INTO smart_meters(meter_number,house_id,zone_id,user_id,status) VALUES('UNASSIGNED','P1',1,NULL,'ACTIVE'),('ASSIGNED','P2',1,'9001015800001','ACTIVE'),('BROKEN','P3',1,NULL,'FAULTY'),('OLD','P4',1,NULL,'RETIRED')");
            Flyway.configure().dataSource(url, "sa", "").load().migrate();
            try (var rows = sql.executeQuery("SELECT status FROM smart_meters ORDER BY meter_id")) {
                for (String expected : new String[]{"INACTIVE", "ACTIVE", "FAULTY", "RETIRED"}) {
                    assertTrue(rows.next()); assertEquals(expected, rows.getString(1));
                }
            }
            assertThrows(SQLException.class, () -> sql.executeUpdate("UPDATE smart_meters SET status='ACTIVE' WHERE meter_number='UNASSIGNED'"));
            assertThrows(SQLException.class, () -> sql.executeUpdate("UPDATE smart_meters SET status='INACTIVE' WHERE meter_number='ASSIGNED'"));
            sql.executeUpdate("INSERT INTO smart_meters(meter_number,house_id,zone_id) VALUES('DEFAULT','P5',1)");
            try (var row = sql.executeQuery("SELECT status FROM smart_meters WHERE meter_number='DEFAULT'")) {
                assertTrue(row.next()); assertEquals("INACTIVE", row.getString(1));
            }
        }
    }
}
