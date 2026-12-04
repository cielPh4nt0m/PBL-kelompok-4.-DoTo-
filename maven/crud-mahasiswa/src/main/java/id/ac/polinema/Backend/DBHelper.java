package id.ac.polinema.backend;

import java.sql.*;

public class DBHelper {
<<<<<<< HEAD
    private static final String URL = "jdbc:postgresql://localhost:5432/database_pbl_pbo";
=======
    // Ganti db_mahasiswa & password sesuai settingan PostgreSQL kamu
    private static final String URL = "jdbc:postgresql://localhost:5432/databse_pbl_pbo";
>>>>>>> 5a77f085f9ea4160a4e7ff7a2ca45dc448c5a358
    private static final String USER = "postgres";
    private static final String PASS = "12345678";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static void isiParameter(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    public static boolean executeQuery(String sql, Object... params) {
        try (var c = getConnection();
                var ps = c.prepareStatement(sql)) {
            isiParameter(ps, params);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}