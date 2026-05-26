package modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class ProductoPerecedero extends modelo.Producto {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private LocalDate fechaVencimiento;
    private String    condicionAlmacenamiento; // ej. "Refrigerado", "Temperatura ambiente"

    public ProductoPerecedero(String codigo, String nombre, int cantidad,
                              double precioUnitario, String categoria,
                              LocalDate fechaVencimiento,
                              String condicionAlmacenamiento) {
        super(codigo, nombre, cantidad, precioUnitario, categoria);
        if (fechaVencimiento == null)
            throw new IllegalArgumentException("La fecha de vencimiento no puede ser nula.");
        this.fechaVencimiento        = fechaVencimiento;
        this.condicionAlmacenamiento = (condicionAlmacenamiento == null || condicionAlmacenamiento.isBlank())
                ? "Temperatura ambiente" : condicionAlmacenamiento.trim();
    }

    @Override
    public String obtenerDetalles() {
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
        String estado;
        if (diasRestantes < 0)           estado = "⚠ VENCIDO";
        else if (diasRestantes <= 7)     estado = "⚠ PRÓXIMO A VENCER (" + diasRestantes + " días)";
        else                             estado = "OK (" + diasRestantes + " días restantes)";

        return String.format("Perecedero | Vence: %s | %s | Almacén: %s",
                fechaVencimiento.format(FMT), estado, condicionAlmacenamiento);
    }

    /**
     * Indica si el producto ya venció respecto a la fecha actual.
     *
     * @return {@code true} si la fecha de vencimiento ya pasó.
     */
    public boolean estaVencido() {
        return LocalDate.now().isAfter(fechaVencimiento);
    }

    /**
     * Días que faltan para el vencimiento (negativo si ya venció).
     */
    public long diasParaVencimiento() {
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    // ─── Getters y Setters ────────────────────────────────────────────────────
    public LocalDate getFechaVencimiento()        { return fechaVencimiento; }
    public String    getCondicionAlmacenamiento() { return condicionAlmacenamiento; }

    public void setFechaVencimiento(LocalDate fecha) {
        if (fecha == null) throw new IllegalArgumentException("La fecha no puede ser nula.");
        this.fechaVencimiento = fecha;
    }
    public void setCondicionAlmacenamiento(String condicion) {
        this.condicionAlmacenamiento = (condicion == null || condicion.isBlank())
                ? "Temperatura ambiente" : condicion.trim();
    }
}