package capadatos.factory;


import capadatos.*;

import capadatos.Interface.*;

// CREA E INSTANCIA LOS DAO 
//SE IMPLEMENTA TODO LOS DAOFACTORY PARA PODER DEVOLVER UN DAO REAL CORRESPONDIENTE A POSGRET

public class PostgresDAOFactory extends DAOFactory {

    @Override
    public CategoriaInterface getCategoriaDAO() {
        return new CategoriaDAO();
    }

    @Override
    public ClienteInterface getClienteDAO() {
        return new ClienteDAO();
    }

    @Override
    public ComprobanteInterface getComprobanteDAO() {
        return new ComprobanteDAO();
    }

    @Override
    public EmpleadoInterface getEmpleadoDAO() {
        return new EmpleadoDAO();
    }

    @Override
    public PagoInterface getPagoDAO() {
        return new PagoDAO();
    }

    @Override
    public PedidoInterface getPedidoDAO() {
        return new PedidoDAO();
    }

    @Override
    public DetalleInterface getPedidoDetalleDAO() {
        return new PedidoDetalleDAO();
    }

    @Override
    public ProductoInterface getProductoDAO() {
        return new ProductoDAO();
    }

    @Override
    public TipoUsuarioInface getTipoUsuarioDAO() {
        return new TipoUsuarioDAO();
    }
}
