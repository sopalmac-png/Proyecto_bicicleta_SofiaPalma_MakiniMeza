package cl.duoc.ruedalibre.model;

import java.time.Year;
import java.util.Arrays;
import java.util.List;

public abstract class Bicicleta {

    public static final List<String> ESTADOS = Arrays.asList(
            "Reservada", "En ensamblaje", "Lista para retiro", "Entregada"
    );
    public static final List<String> TALLAS = Arrays.asList("S", "M", "L");

    private String codigo;
    private String marca;
    private String modelo;
    private int anio;
    private String talla;
    private int precioLista;
    private String estado;
    private Cliente cliente;

    public Bicicleta(String codigo, String marca, String modelo, int anio,
                     String talla, int precioLista, String estado, Cliente cliente) {
        setCodigo(codigo);
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
        setTalla(talla);
        setPrecioLista(precioLista);
        setEstado(estado);
        setCliente(cliente);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^(MON|CAR)-\\d{4}$")) {
            throw new IllegalArgumentException("El codigo debe tener formato MON-0000 o CAR-0000.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacia.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        int anioActual = Year.now().getValue();
        if (anio < 2015 || anio > anioActual) {
            throw new IllegalArgumentException("El anio debe estar entre 2015 y " + anioActual + ".");
        }
        this.anio = anio;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        if (talla == null || !TALLAS.contains(talla.trim().toUpperCase())) {
            throw new IllegalArgumentException("La talla debe ser S, M o L.");
        }
        this.talla = talla.trim().toUpperCase();
    }

    public int getPrecioLista() {
        return precioLista;
    }

    public void setPrecioLista(int precioLista) {
        if (precioLista < 50000 || precioLista > 5000000) {
            throw new IllegalArgumentException("El precio de lista debe estar entre $50.000 y $5.000.000.");
        }
        this.precioLista = precioLista;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("Estado no valido.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente.");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();
}
