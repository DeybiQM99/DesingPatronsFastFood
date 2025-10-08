
package capadatos.Interface;

import capaentidades.Categoria;
import capaentidades.PedidoDetalle;
import capaentidades.TipoUsuario;
import java.util.List;

public interface DetalleInterface {
        public List<PedidoDetalle> listar(String texto);
    public boolean insertar(PedidoDetalle detalle);
    public boolean actualizar(PedidoDetalle detalle);
    public boolean eliminar(PedidoDetalle detalle);
    boolean insertardetalle(PedidoDetalle d);
}
