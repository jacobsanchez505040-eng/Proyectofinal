package negocio;

import modelo.Producto;
import modelo.ProductoPerecedero;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class GestorInventario {

    private final List<Producto> inventario;
    private final double         presupuestoMaximo;

    public GestorInventario(double presupuestoMaximo) {
        if (presupuestoMaximo <= 0)
            throw new IllegalArgumentException("El presupuesto máximo debe ser positivo.");
        this.inventario        = new ArrayList<>();
        this.presupuestoMaximo = presupuestoMaximo;
    }

    public void registrarProducto(Producto producto) {
        if (producto == null)
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        if (existeCodigo(producto.getCodigo()))
            throw new IllegalArgumentException("Ya existe un producto con el código: " + producto.getCodigo());

        double nuevoTotal = calcularValorInventario() + producto.calcularValorTotal();
        if (nuevoTotal > presupuestoMaximo)
            throw new IllegalArgumentException(
                    String.format("Supera el presupuesto máximo ($%.2f). Valor actual: $%.2f + nuevo: $%.2f",
                            presupuestoMaximo, calcularValorInventario(), producto.calcularValorTotal()));

        inventario.add(producto);
    }

    public Optional<Producto> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) return Optional.empty();
        return inventario.stream()
                .filter(p -> p.getCodigo().equalsIgnoreCase(codigo.trim()))
                .findFirst();
    }

    public void actualizarCantidad(String codigo, int nuevaCantidad) {
        Producto p = buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + codigo));
        p.setCantidad(nuevaCantidad);
    }

    public boolean eliminarProducto(String codigo) {
        return inventario.removeIf(p -> p.getCodigo().equalsIgnoreCase(codigo));
    }

    public List<Producto> listarTodos() {
        return new ArrayList<>(inventario);
    }


    public double calcularValorInventario() {
        return inventario.stream().mapToDouble(Producto::calcularValorTotal).sum();
    }

    public List<ProductoPerecedero> obtenerProductosCriticos() {
        return inventario.stream()
                .filter(p -> p instanceof ProductoPerecedero)
                .map(p -> (ProductoPerecedero) p)
                .filter(p -> p.diasParaVencimiento() <= 7)
                .collect(Collectors.toList());
    }


    public List<Producto> obtenerProductosSinStock() {
        return inventario.stream()
                .filter(p -> p.getCantidad() == 0)
                .collect(Collectors.toList());
    }


    public int totalProductos() { return inventario.size(); }


    private boolean existeCodigo(String codigo) {
        return inventario.stream().anyMatch(p -> p.getCodigo().equalsIgnoreCase(codigo));
    }


    public double getPresupuestoMaximo() { return presupuestoMaximo; }
}