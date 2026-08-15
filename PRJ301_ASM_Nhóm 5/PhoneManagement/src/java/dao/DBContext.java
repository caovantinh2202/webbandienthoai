package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import utils.DBCPUtils;

public class DBContext {

    protected Connection connection;

    public DBContext() {
        try {
            connection = DBCPUtils.getConnection();
        } catch (SQLException ex) {
            Logger.getLogger(DBContext.class.getName()).log(Level.SEVERE, null, ex);
            throw new IllegalStateException("Cannot get database connection from pool", ex);
        }
    }

    public Connection getConnection() {
        return connection;
    }
}
