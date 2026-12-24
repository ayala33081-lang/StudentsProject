package dao.daodb;

import dao.DaoException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** פונקציות עזר משותפות להרצת שאילתות. */
final class Db {
    private Db() { }

    interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    static int update(String sql, Object... params) throws DaoException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection con = pool.getConnection();
        try (PreparedStatement ps = prepare(con, sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("DB error: " + e.getMessage(), e);
        } finally {
            pool.returnConnection(con);
        }
    }

    static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) throws DaoException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection con = pool.getConnection();
        try (PreparedStatement ps = prepare(con, sql, params);
             ResultSet rs = ps.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rs.next()) result.add(mapper.map(rs));
            return result;
        } catch (SQLException e) {
            throw new DaoException("DB error: " + e.getMessage(), e);
        } finally {
            pool.returnConnection(con);
        }
    }

    private static PreparedStatement prepare(Connection con, String sql, Object[] params)
            throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
        return ps;
    }
}
