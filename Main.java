import javax.swing.JOptionPane;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;

public class Main {

    static void crearTablas() throws Exception {
        Connection con = Conexion.obtener();
        Statement st = con.createStatement();
        st.execute("CREATE TABLE IF NOT EXISTS usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, password TEXT)");
        st.execute("CREATE TABLE IF NOT EXISTS productos (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, precio REAL)");
        st.execute("INSERT OR IGNORE INTO usuarios (id, username, password) VALUES (1, 'pacho', '7777')");
        con.close();
    }

    static boolean login() throws Exception {
        for (int i = 0; i < 3; i++) {
            String user = JOptionPane.showInputDialog("Usuario:");
            String pass = JOptionPane.showInputDialog("Contraseña:");
            Connection con = Conexion.obtener();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM usuarios WHERE username=? AND password=?");
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                con.close();
                JOptionPane.showMessageDialog(null, "Bienvenido, " + user + "!");
                return true;
            }
            con.close();
            JOptionPane.showMessageDialog(null, "Credenciales incorrectas. Intento " + (i+1) + " de 3.");
        }
        return false;
    }

    static void crear() throws Exception {
        String nombre = JOptionPane.showInputDialog("Nombre del producto:");
        String precioTexto = JOptionPane.showInputDialog("Precio del producto:");
        double precio = Double.parseDouble(precioTexto);
        Connection con = Conexion.obtener();
        PreparedStatement ps = con.prepareStatement("INSERT INTO productos (nombre, precio) VALUES (?, ?)");
        ps.setString(1, nombre);
        ps.setDouble(2, precio);
        ps.execute();
        con.close();
        JOptionPane.showMessageDialog(null, "Producto creado exitosamente.");
    }

    static void leer() throws Exception {
        Connection con = Conexion.obtener();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM productos");
        String lista = "--- PRODUCTOS ---\n";
        while (rs.next()) {
            Producto p = new Producto(rs.getInt("id"), rs.getString("nombre"), rs.getDouble("precio"));
            lista += p.toString() + "\n";
        }
        con.close();
        JOptionPane.showMessageDialog(null, lista);
    }

    static void actualizar() throws Exception {
        String idTexto = JOptionPane.showInputDialog("ID del producto a actualizar:");
        String nuevoNombre = JOptionPane.showInputDialog("Nuevo nombre:");
        String nuevoPrecioTexto = JOptionPane.showInputDialog("Nuevo precio:");
        double nuevoPrecio = Double.parseDouble(nuevoPrecioTexto);
        Connection con = Conexion.obtener();
        PreparedStatement ps = con.prepareStatement("UPDATE productos SET nombre=?, precio=? WHERE id=?");
        ps.setString(1, nuevoNombre);
        ps.setDouble(2, nuevoPrecio);
        ps.setInt(3, Integer.parseInt(idTexto));
        ps.execute();
        con.close();
        JOptionPane.showMessageDialog(null, "Producto actualizado exitosamente.");
    }

    static void eliminar() throws Exception {
        String idTexto = JOptionPane.showInputDialog("ID del producto a eliminar:");
        Connection con = Conexion.obtener();
        PreparedStatement ps = con.prepareStatement("DELETE FROM productos WHERE id=?");
        ps.setInt(1, Integer.parseInt(idTexto));
        ps.execute();
        con.close();
        JOptionPane.showMessageDialog(null, "Producto eliminado exitosamente.");
    }

    public static void main(String[] args) throws Exception {
        crearTablas();
        if (!login()) {
            JOptionPane.showMessageDialog(null, "Demasiados intentos fallidos. Cerrando.");
            return;
        }
        String[] opciones = {"Crear", "Ver todos", "Actualizar", "Eliminar", "Salir"};
        while (true) {
            int opcion = JOptionPane.showOptionDialog(null, "¿Qué deseas hacer?", "Menú Productos",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
            if (opcion == 0) crear();
            else if (opcion == 1) leer();
            else if (opcion == 2) actualizar();
            else if (opcion == 3) eliminar();
            else break;
        }
    }
}