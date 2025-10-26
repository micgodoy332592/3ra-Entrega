import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class MainApp {
    private static Scanner scanner = new Scanner(System.in);
    private static ProductoDAO productoDAO = new ProductoDAO();
    
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("🌿 VIVERO ETERNA PRIMAVERA - Sistema de Gestión 🌿");
        System.out.println("==================================================");
        
        int opcion = -1;
        
        while (opcion != 0) {
            mostrarMenu();
            try {
                System.out.print("Ingrese su opción: ");
                opcion = scanner.nextInt();
                scanner.nextLine();
                
                switch (opcion) {
                    case 1:
                        registrarProducto();
                        break;
                    case 2:
                        registrarVenta();
                        break;
                    case 3:
                        listarInventario();
                        break;
                    case 0:
                        System.out.println("👋 Saliendo del sistema. ¡Hasta pronto!");
                        break;
                    default:
                        System.out.println("⚠️ Opción no válida. Intente de nuevo.");
                }
            } catch (InputMismatchException e) {
                System.err.println("❌ Error: Por favor, ingrese un número entero para la opción.");
                scanner.nextLine();
                opcion = -1;
            }
        }
        scanner.close();
    }
    
    private static void mostrarMenu() {
        System.out.println("\n--- MENÚ PRINCIPAL ---");
        System.out.println("1. Registrar Nuevo Producto");
        System.out.println("2. Registrar Venta");
        System.out.println("3. Listar Inventario");
        System.out.println("0. Salir");
        System.out.println("----------------------");
    }
    
    private static void listarInventario() {
        System.out.println("\n--- INVENTARIO ACTUAL ---");
        try {
            List<Producto> productos = productoDAO.obtenerTodos();
            if (productos.isEmpty()) {
                System.out.println("El inventario está vacío.");
            } else {
                for (Producto p : productos) {
                    System.out.println(p.toString());
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al acceder a la lista de productos.");
        }
    }
    
    private static void registrarProducto() {
        System.out.println("\n--- REGISTRAR NUEVO PRODUCTO ---");
        try {
            System.out.print("Nombre: ");
            String nombre = scanner.nextLine();
            
            System.out.print("Precio unitario: ");
            double precio = scanner.nextDouble();
            
            System.out.print("Stock inicial: ");
            int stock = scanner.nextInt();
            scanner.nextLine();
            
            Producto nuevoProducto = new Producto(nombre, precio, stock);
            productoDAO.guardar(nuevoProducto);
            
        } catch (InputMismatchException e) {
            System.err.println("❌ Error de entrada: Precio y stock deben ser números.");
            scanner.nextLine();
        } catch (SQLException e) {
            System.err.println("❌ Falló la operación de base de datos. " + e.getMessage());
        }
    }
    
    private static void registrarVenta() {
        System.out.println("\n--- REGISTRO DE VENTA ---");
        listarInventario();
        
        try {
            System.out.print("ID del producto a vender: ");
            int idProducto = scanner.nextInt();
            
            System.out.print("Cantidad a vender: ");
            int cantidad = scanner.nextInt();
            scanner.nextLine();
            
            Producto producto = productoDAO.obtenerPorId(idProducto);
            
            if (producto == null) {
                System.err.println("❌ Producto con ID " + idProducto + " no encontrado.");
                return;
            }
            
            double totalVenta = producto.getPrecio() * cantidad;
            
            productoDAO.descontarStock(idProducto, cantidad);
            
            System.out.println("\n✅ VENTA REGISTRADA:");
            System.out.println("   - Producto: " + producto.getNombre());
            System.out.println("   - Cantidad: " + cantidad);
            System.out.println("   - Total: $" + String.format("%.2f", totalVenta));
            System.out.println("   (Stock actualizado correctamente)");
            
        } catch (InputMismatchException e) {
            System.err.println("❌ Error de entrada: ID y Cantidad deben ser números enteros.");
            scanner.nextLine();
        } catch (SQLException e) {
            System.err.println("❌ Falló la operación de Venta por error de DB. " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("❌ Error de Lógica: " + e.getMessage());
        }
    }
}