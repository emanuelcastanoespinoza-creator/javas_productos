import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {
    public static Connection obtener() throws Exception {
        return DriverManager.getConnection("jdbc:sqlite:basedatos.db");
    }
}