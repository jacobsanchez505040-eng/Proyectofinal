package modelo;


public class ProductoNoPerecedero extends modelo.Producto {

    private int    garantiaMeses;  // 0 = sin garantía
    private String proveedor;
    private String ubicacionBodega; // ej. "Estante A-3"

    public ProductoNoPerecedero(String codigo, String nombre, int cantidad,
                                double precioUnitario, String categoria,
                                int garantiaMeses, String proveedor,
                                String ubicacionBodega) {
        super(codigo, nombre, cantidad, precioUnitario, categoria);
        if (garantiaMeses < 0)
            throw new IllegalArgumentException("Los meses de garantía no pueden ser negativos.");
        this.garantiaMeses   = garantiaMeses;
        this.proveedor       = (proveedor == null || proveedor.isBlank()) ? "Sin proveedor" : proveedor.trim();
        this.ubicacionBodega = (ubicacionBodega == null || ubicacionBodega.isBlank()) ? "Sin ubicación" : ubicacionBodega.trim();
    }

    @Override
    public String obtenerDetalles() {
        String garantiaStr = garantiaMeses == 0 ? "Sin garantía" : garantiaMeses + " mes(es)";
        return String.format("No Perecedero | Garantía: %s | Proveedor: %s | Bodega: %s",
                garantiaStr, proveedor, ubicacionBodega);
    }


    public int    getGarantiaMeses()   { return garantiaMeses; }
    public String getProveedor()       { return proveedor; }
    public String getUbicacionBodega() { return ubicacionBodega; }

    public void setGarantiaMeses(int meses) {
        if (meses < 0) throw new IllegalArgumentException("Los meses de garantía no pueden ser negativos.");
        this.garantiaMeses = meses;
    }
    public void setProveedor(String proveedor) {
        this.proveedor = (proveedor == null || proveedor.isBlank()) ? "Sin proveedor" : proveedor.trim();
    }
    public void setUbicacionBodega(String ubicacion) {
        this.ubicacionBodega = (ubicacion == null || ubicacion.isBlank()) ? "Sin ubicación" : ubicacion.trim();
    }
}