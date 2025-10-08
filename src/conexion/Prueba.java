package conexion;

public class Prueba {

    public static void main(String[] args) {
        conexion cnx = new conexion();
        cnx.conectar();

        if (cnx.cnx != null) {
            System.out.println("Conexion exitosa");
        } else {
            System.out.println("Conexion Fallo");
        }
    }
}
