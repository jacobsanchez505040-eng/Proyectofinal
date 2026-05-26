package modelo;


public abstract class Producto {

    private String  codigo;
    private String  nombre;
    private int     cantidad;
    private double  precioUnitario;
    private String  categoria;


    public Producto(String codigo, String nombre, int cantidad,
                    double precioUnitario, String categoria) {
        validarCodigo(codigo);
        validarNombre(nombre);
        validarCantidad(cantidad);
        validarPrecio(precioUnitario);

        this.codigo         = codigo.trim();
        this.nombre         = nombre.trim();
        this.cantidad       = cantidad;
        this.precioUnitario = precioUnitario;
        this.categoria      = (categoria == null || categoria.isBlank()) ? "General" : categoria.trim();
    }


    private void validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank())
            throw new IllegalArgumentException("El código del producto no puede estar vacío.");
    }
    private void validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
    }
    private void validarCantidad(int cantidad) {
        if (cantidad < 0)
            throw new IllegalArgumentException("La cantidad no puede ser negativa.");
    }
    private void validarPrecio(double precio) {
        if (precio < 0)
            throw new IllegalArgumentException("El precio no puede ser negativo.");
    }

    public double calcularValorTotal() {
        return cantidad * precioUnitario;
    }


    public String getCodigo()         { return codigo; }
    public String getNombre()         { return nombre; }
    public int    getCantidad()       { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public String getCategoria()      { return categoria; }

    public void setCantidad(int cantidad) {
        validarCantidad(cantidad);
        this.cantidad = cantidad;
    }
    public void setPrecioUnitario(double precio) {
        validarPrecio(precio);
        this.precioUnitario = precio;
    }
    public void setNombre(String nombre) {
        validarNombre(nombre);
        this.nombre = nombre.trim();
    }
    public void setCategoria(String categoria) {
        this.categoria = (categoria == null || categoria.isBlank()) ? "General" : categoria.trim();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Cant: %d | Precio: $%.2f | Valor: $%.2f | %s",
                codigo, nombre, cantidad, precioUnitario, calcularValorTotal(), obtenerDetalles());
    }
}