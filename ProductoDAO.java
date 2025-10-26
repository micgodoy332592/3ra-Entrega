import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    private static List<Producto> inventario = new ArrayList<>();
    private static int nextId = 1; 

    static {
        inventario.add(new Producto(nextId++, "Rosa Roja", 1500.00, 50));
        inventario.add(new Producto(nextId++, "Jazmín Blanco", 900.50, 15));
        inventario.add(new Producto(nextId++, "Tierra Fertilizada (Bolsa)", 500.00, 100));
    }

    public void guardar(Producto producto) throws SQLException {
        try {
            producto.setId(nextId++);
            inventario.add(producto);
            System.out.println("\n✅ Producto registrado con éxito: " + producto.getNombre());
        } catch (Exception e) {
            System.err.println("❌ ERROR: Falló al guardar el producto.");
            throw new SQLException("Error de DB simulado al guardar: " + e.getMessage());
        }
    }

    public List<Producto> obtenerTodos() throws SQLException {
        return new ArrayList<>(inventario);
    }

    public Producto obtenerPorId(int id) throws SQLException {
        for (Producto p : inventario) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }
    
    public void descontarStock(int idProducto, int cantidadVendida) throws SQLException {
        try {
            Producto producto = obtenerPorId(idProducto);
            
            if (producto == null) {
                throw new RuntimeException("Producto con ID " + idProducto + " no encontrado.");
            }
            
            if (producto.getStock() < cantidadVendida) {
                throw new RuntimeException("Stock insuficiente. Solo quedan " + producto.getStock() + " unidades de " + producto.getNombre());
            }
            
            producto.setStock(producto.getStock() - cantidadVendida);
            
        } catch (RuntimeException e) {
            throw e; 
        } catch (Exception e) {
            System.err.println("❌ ERROR: Falló la actualización de stock.");
            throw new SQLException("Error de DB simulado al descontar stock: " + e.getMessage());
        }
    }
}