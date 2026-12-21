package com.mycompany.proyecto1;

/** Un producto registrado (modelo de datos). */
public class Producto {

    private String codigo;
    private String nombre;
    private String categoria;
    private double precio;
    private int stock;
    private String descripcion;

    public Producto(String codigo, String nombre, String categoria,
                    double precio, int stock, String descripcion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.descripcion = descripcion;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getDescripcion() { return descripcion; }

    public String precioTexto() {
        return String.format(java.util.Locale.US, "$%,.2f", precio);
    }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
}
