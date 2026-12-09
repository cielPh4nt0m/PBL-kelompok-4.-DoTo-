package id.ac.polinema.backend;

import java.sql.*;

public class DBHelper {
    private static final String URL = "jdbc:postgresql://" + "aws-1-ap-southeast-2.pooler.supabase.com:5432/postgres" + "?sslmode=require";
    private static final String USER = "postgres.wjdfjgqhldgnuasotcwd";
    private static final String PASSWORD = "dotokelompok4";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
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
