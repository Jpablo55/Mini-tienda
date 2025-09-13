import javax.swing.*;
import java.util.ArrayList;
import java.util.HashMap;

public class Main {
    static ArrayList<String> nombres = new ArrayList<>();
    static double[] precios = new double[0];
    static HashMap<String, Integer> stocks = new HashMap<>();
    static double precioTotal = 0;

    public static void main(String[] args) {
        boolean exit = false;
        while (!exit) {
            String opcMenu = JOptionPane.showInputDialog(null,
                    """
                            1. Agregar producto.
                            2. Listar inventario.
                            3. Comprar producto.
                            4. Mostrar estadísticas.
                            5. Buscar producto por nombre.
                            6. Salir con ticket final.
                            """,
                    "Mini tienda",
                    JOptionPane.PLAIN_MESSAGE
            );
            if (opcMenu == null) {
                exit = true;
                continue;
            }
            switch (opcMenu) {
                case "1":
                    agregarProducto();
                    break;
                case "2":
                    listarInventario();
                    break;
                case "3":
                    comprarProducto();
                    break;
                case "4":
                    mostrarEstadisticas();
                    break;
                case "5":
                    buscarProducto();
                    break;
                case "6":
                    ticketFinal();
                    exit = true;
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Opción no válida", "Error", JOptionPane.WARNING_MESSAGE);
                    break;
            }
        }
    }

    public static void agregarProducto() {
        int longitudPrecios = precios.length;

        try {
            String nombre = JOptionPane.showInputDialog(null, "Ingrese el nombre del producto", "Nombre", JOptionPane.PLAIN_MESSAGE);
            if (nombre == null || nombre.isEmpty()) {
                JOptionPane.showMessageDialog(null, "'Nombre' no puede estar vacío", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            nombre = nombre.toLowerCase();

            if (nombres.contains(nombre)) {
                JOptionPane.showMessageDialog(null, "Este producto ya existe", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String precioStr = JOptionPane.showInputDialog(null, "Ingrese el precio del producto", "Precio", JOptionPane.PLAIN_MESSAGE);
            double precioDouble = Double.parseDouble(precioStr);

            String stockStr = JOptionPane.showInputDialog(null, "Ingrese el stock del producto", "Stock", JOptionPane.PLAIN_MESSAGE);
            int stockInt = Integer.parseInt(stockStr);

            nombres.add(nombre);

            double[] nuevosPrecios = new double[longitudPrecios + 1];
            for (int i = 0; i < longitudPrecios; i++) {
                nuevosPrecios[i] = precios[i];
            }
            precios = nuevosPrecios;
            precios[longitudPrecios] = precioDouble;

            stocks.put(nombre, stockInt);

            JOptionPane.showMessageDialog(null, "Producto agregado con éxito");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Precio o stock inválido", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void listarInventario() {
        if (nombres.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay productos en el inventario.");
            return;
        }

        StringBuilder sb = new StringBuilder("Inventario:\n");
        for (int i = 0; i < nombres.size(); i++) {
            String nombre = nombres.get(i);
            double precio = precios[i];
            int stock = stocks.get(nombre);
            sb.append(String.format("%d. %s - $%.2f - Stock: %d\n", i + 1, nombre, precio, stock));
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    public static void comprarProducto() {
        if (nombres.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay productos disponibles para comprar.");
            return;
        }

        String producto = JOptionPane.showInputDialog(null, "Ingrese el nombre del producto a comprar:");
        if (producto == null || producto.isEmpty()) return;

        producto = producto.toLowerCase();
        int index = nombres.indexOf(producto);

        if (index == -1) {
            JOptionPane.showMessageDialog(null, "Producto no encontrado.");
            return;
        }

        int stockActual = stocks.get(producto);
        String cantidadStr = JOptionPane.showInputDialog(null, "Ingrese la cantidad a comprar:");
        try {
            int cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(null, "La cantidad debe ser mayor a 0.");
                return;
            }
            if (cantidad > stockActual) {
                JOptionPane.showMessageDialog(null, "Stock insuficiente. Disponible: " + stockActual);
                return;
            }

            double subtotal = precios[index] * cantidad;
            precioTotal += subtotal;
            stocks.put(producto, stockActual - cantidad);

            JOptionPane.showMessageDialog(null, "Compra realizada.\nProducto: " + producto +
                    "\nCantidad: " + cantidad +
                    "\nSubtotal: $" + String.format("%.2f", subtotal));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Cantidad inválida.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void mostrarEstadisticas() {
        if (nombres.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay productos para estadísticas.");
            return;
        }

        double min = precios[0];
        double max = precios[0];
        int minIndex = 0;
        int maxIndex = 0;

        for (int i = 1; i < precios.length; i++) {
            if (precios[i] < min) {
                min = precios[i];
                minIndex = i;
            }
            if (precios[i] > max) {
                max = precios[i];
                maxIndex = i;
            }
        }

        JOptionPane.showMessageDialog(null, String.format(
                "Producto más barato: %s ($%.2f)\nProducto más caro: %s ($%.2f)",
                nombres.get(minIndex), min, nombres.get(maxIndex), max
        ));
    }

    public static void buscarProducto() {
        if (nombres.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay productos para buscar.");
            return;
        }

        String query = JOptionPane.showInputDialog(null, "Ingrese el nombre o parte del nombre a buscar:");
        if (query == null || query.isEmpty()) return;

        query = query.toLowerCase();
        StringBuilder sb = new StringBuilder("Resultados de búsqueda:\n");
        boolean found = false;

        for (int i = 0; i < nombres.size(); i++) {
            if (nombres.get(i).contains(query)) {
                found = true;
                sb.append(String.format("%s - $%.2f - Stock: %d\n",
                        nombres.get(i), precios[i], stocks.get(nombres.get(i))));
            }
        }

        if (!found) {
            JOptionPane.showMessageDialog(null, "No se encontraron coincidencias.");
        } else {
            JOptionPane.showMessageDialog(null, sb.toString());
        }
    }

    public static void ticketFinal() {
        JOptionPane.showMessageDialog(null, "Gracias por su compra.\nTotal acumulado: $" +
                String.format("%.2f", precioTotal));
    }
}
