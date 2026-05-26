package interfaz;

import modelo.Producto;
import modelo.ProductoPerecedero;
import modelo.ProductoNoPerecedero;
import negocio.GestorInventario;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;


public class
MenuPrincipal {

    private static final DateTimeFormatter FMT     = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Scanner           SCANNER = new Scanner(System.in);
    private static       GestorInventario  gestor;

    public static void main(String[] args) {
        System.out.println("SISTEMA DE GESTIÓN DE INVENTARIOS ");


        System.out.print("Ingrese el presupuesto máximo del inventario ($): ");
        double presupuesto = leerDouble();
        gestor = new GestorInventario(presupuesto);
        System.out.printf("Presupuesto configurado: $%.2f%n%n", presupuesto);

        cargarDatosDemostracion();

        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero();
            procesarOpcion(opcion);
        } while (opcion != 0);

        System.out.println("Sistema finalizado. ¡Hasta pronto!");
        SCANNER.close();
    }


    private static void mostrarMenu() {
        System.out.println("\n══════════════ MENÚ PRINCIPAL ══════════════");
        System.out.println(" 1. Registrar producto perecedero");
        System.out.println(" 2. Registrar producto no perecedero");
        System.out.println(" 3. Buscar producto por código");
        System.out.println(" 4. Listar todos los productos");
        System.out.println(" 5. Actualizar cantidad de producto");
        System.out.println(" 6. Eliminar producto");
        System.out.println(" 7. Ver reporte de inventario");
        System.out.println(" 8. Productos críticos (vencidos/próximos a vencer)");
        System.out.println(" 9. Productos sin stock");
        System.out.println(" 0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private static void procesarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> registrarPerecedero();
            case 2 -> registrarNoPerecedero();
            case 3 -> buscarProducto();
            case 4 -> listarTodos();
            case 5 -> actualizarCantidad();
            case 6 -> eliminarProducto();
            case 7 -> mostrarReporte();
            case 8 -> mostrarCriticos();
            case 9 -> mostrarSinStock();
            case 0 -> {}
            default -> System.out.println("⚠ Opción inválida. Intente de nuevo.");
        }
    }


    private static void registrarPerecedero() {
        System.out.println("\n── Registrar Producto Perecedero ──");
        try {
            String    codigo    = leerTextoObligatorio("Código: ");
            String    nombre    = leerTextoObligatorio("Nombre: ");
            int       cantidad  = leerEnteroPositivo("Cantidad: ");
            double    precio    = leerDoublePositivo("Precio unitario ($): ");
            String    categoria = leerTextoOpcional("Categoría (opcional): ", "General");
            LocalDate fecha     = leerFecha("Fecha de vencimiento (dd/MM/yyyy): ");
            String    condicion = leerTextoOpcional("Condición de almacenamiento: ", "Temperatura ambiente");

            ProductoPerecedero p = new ProductoPerecedero(
                    codigo, nombre, cantidad, precio, categoria, fecha, condicion);
            gestor.registrarProducto(p);
            System.out.println("✔ Producto perecedero registrado correctamente.");
        } catch (Exception e) {
            System.out.println("✘ Error: " + e.getMessage());
        }
    }


    private static void registrarNoPerecedero() {
        System.out.println("\n── Registrar Producto No Perecedero ──");
        try {
            String codigo    = leerTextoObligatorio("Código: ");
            String nombre    = leerTextoObligatorio("Nombre: ");
            int    cantidad  = leerEnteroPositivo("Cantidad: ");
            double precio    = leerDoublePositivo("Precio unitario ($): ");
            String categoria = leerTextoOpcional("Categoría (opcional): ", "General");
            int    garantia  = leerEnteroPositivo("Meses de garantía (0 = sin garantía): ");
            String proveedor = leerTextoOpcional("Proveedor: ", "Sin proveedor");
            String ubicacion = leerTextoOpcional("Ubicación en bodega: ", "Sin ubicación");

            ProductoNoPerecedero p = new ProductoNoPerecedero(
                    codigo, nombre, cantidad, precio, categoria, garantia, proveedor, ubicacion);
            gestor.registrarProducto(p);
            System.out.println("✔ Producto no perecedero registrado correctamente.");
        } catch (Exception e) {
            System.out.println("✘ Error: " + e.getMessage());
        }
    }


    private static void buscarProducto() {
        System.out.print("\nIngrese el código a buscar: ");
        String codigo = SCANNER.nextLine().trim();
        Optional<Producto> resultado = gestor.buscarPorCodigo(codigo);
        if (resultado.isPresent()) {
            System.out.println("✔ Producto encontrado:");
            System.out.println("  " + resultado.get());
        } else {
            System.out.println("✘ No se encontró el producto con código: " + codigo);
        }
    }


    private static void listarTodos() {
        List<Producto> lista = gestor.listarTodos();
        if (lista.isEmpty()) {
            System.out.println("El inventario está vacío.");
            return;
        }
        System.out.printf("%n══ INVENTARIO (%d productos) ══%n", lista.size());
        lista.forEach(p -> System.out.println("  " + p));
    }

    private static void actualizarCantidad() {
        System.out.print("\nCódigo del producto: ");
        String codigo = SCANNER.nextLine().trim();
        try {
            int nuevaCantidad = leerEnteroPositivo("Nueva cantidad: ");
            gestor.actualizarCantidad(codigo, nuevaCantidad);
            System.out.println("✔ Cantidad actualizada correctamente.");
        } catch (Exception e) {
            System.out.println("✘ Error: " + e.getMessage());
        }
    }


    private static void eliminarProducto() {
        System.out.print("\nCódigo del producto a eliminar: ");
        String codigo = SCANNER.nextLine().trim();
        if (gestor.eliminarProducto(codigo))
            System.out.println("✔ Producto eliminado.");
        else
            System.out.println("✘ No se encontró el producto con código: " + codigo);
    }


    private static void mostrarReporte() {
        System.out.println("\n══════════ REPORTE DE INVENTARIO ══════════");
        System.out.printf("  Total de productos  : %d%n",    gestor.totalProductos());
        System.out.printf("  Valor del inventario: $%.2f%n", gestor.calcularValorInventario());
        System.out.printf("  Presupuesto máximo  : $%.2f%n", gestor.getPresupuestoMaximo());
        System.out.printf("  Presupuesto usado   : %.1f%%%n",
                (gestor.calcularValorInventario() / gestor.getPresupuestoMaximo()) * 100);
        System.out.printf("  Productos críticos  : %d%n",    gestor.obtenerProductosCriticos().size());
        System.out.printf("  Productos sin stock : %d%n",    gestor.obtenerProductosSinStock().size());
    }──

    private static void mostrarCriticos() {
        List<ProductoPerecedero> criticos = gestor.obtenerProductosCriticos();
        if (criticos.isEmpty()) {
            System.out.println("No hay productos críticos.");
            return;
        }
        System.out.printf("%n⚠ PRODUCTOS CRÍTICOS (%d):%n", criticos.size());
        criticos.forEach(p -> System.out.println("  " + p));
    }


    private static void mostrarSinStock() {
        List<Producto> sinStock = gestor.obtenerProductosSinStock();
        if (sinStock.isEmpty()) {
            System.out.println("No hay productos sin stock.");
            return;
        }
        System.out.printf("%n⚠ PRODUCTOS SIN STOCK (%d):%n", sinStock.size());
        sinStock.forEach(p -> System.out.println("  " + p));
    }


    private static void cargarDatosDemostracion() {
        try {
            gestor.registrarProducto(new ProductoPerecedero("L001", "Leche entera",   50, 1.20,
                    "Lácteos", LocalDate.now().plusDays(5), "Refrigerado"));
            gestor.registrarProducto(new ProductoPerecedero("Y001", "Yogur de fresa", 30, 0.90,
                    "Lácteos", LocalDate.now().plusDays(15), "Refrigerado"));
            gestor.registrarProducto(new ProductoNoPerecedero("H001", "Martillo",      20, 8.50,
                    "Ferretería", 12, "FerroPro S.A.", "Estante B-2"));
            gestor.registrarProducto(new ProductoNoPerecedero("T001", "Tornillo 3/8",  500, 0.05,
                    "Ferretería", 0, "FerroPro S.A.", "Estante A-1"));
            gestor.registrarProducto(new ProductoPerecedero("P001", "Pan integral",    0, 1.50,
                    "Panadería", LocalDate.now().plusDays(3), "Temperatura ambiente"));
            System.out.println("✔ Datos de demostración cargados (5 productos).\n");
        } catch (Exception e) {
            System.out.println("Advertencia al cargar datos demo: " + e.getMessage());
        }
    }

    // ─── Helpers de lectura ───────────────────────────────────────────────────

    private static String leerTextoObligatorio(String prompt) {
        String texto;
        do {
            System.out.print(prompt);
            texto = SCANNER.nextLine().trim();
            if (texto.isEmpty()) System.out.println("  ✘ Este campo es obligatorio.");
        } while (texto.isEmpty());
        return texto;
    }

    private static String leerTextoOpcional(String prompt, String defecto) {
        System.out.print(prompt);
        String texto = SCANNER.nextLine().trim();
        return texto.isEmpty() ? defecto : texto;
    }

    private static int leerEntero() {
        while (true) {
            try   { return Integer.parseInt(SCANNER.nextLine().trim()); }
            catch (NumberFormatException e) {
                System.out.print("  ✘ Ingrese un número entero válido: ");
            }
        }
    }

    private static int leerEnteroPositivo(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(SCANNER.nextLine().trim());
                if (v >= 0) return v;
                System.out.println("  ✘ El valor debe ser mayor o igual a 0.");
            } catch (NumberFormatException e) {
                System.out.println("  ✘ Ingrese un número entero válido.");
            }
        }
    }

    private static double leerDouble() {
        while (true) {
            try   { return Double.parseDouble(SCANNER.nextLine().trim()); }
            catch (NumberFormatException e) {
                System.out.print("  ✘ Ingrese un número válido: ");
            }
        }
    }

    private static double leerDoublePositivo(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double v = Double.parseDouble(SCANNER.nextLine().trim());
                if (v >= 0) return v;
                System.out.println("  ✘ El valor debe ser mayor o igual a 0.");
            } catch (NumberFormatException e) {
                System.out.println("  ✘ Ingrese un número válido.");
            }
        }
    }

    private static LocalDate leerFecha(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try   { return LocalDate.parse(input, FMT); }
            catch (DateTimeParseException e) {
                System.out.println("  ✘ Formato inválido. Use dd/MM/yyyy (ej. 31/12/2025).");
            }
        }
    }
}