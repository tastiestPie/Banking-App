import config.PostgreSQLConnection;
import dao.PostgreSQLBankingDAO;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class PostgreSQLBankingDAOTest {

    @Test
    void testConnection() throws SQLException {
        try(Connection conn = PostgreSQLConnection.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

}
