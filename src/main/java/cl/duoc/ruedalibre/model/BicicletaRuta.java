package cl.duoc.ruedalibre.model;

import java.util.Arrays;
import java.util.List;

public class BicicletaRuta extends Bicicleta {

    public static final String TIPO = "Ruta";
    public static final List<String> MATERIALES = Arrays.asList("Aluminio", "Carbono", "Acero");

    private int velocidades;
    private String materialCuadro;

    public BicicletaRuta(String codigo, String marca, String modelo, int anio, String talla,
                         int precioLista, String estado, Cliente cliente,
                         int velocidades, String materialCuadro) {
        super(codigo, marca, modelo, anio, talla, precioLista, estado, cliente);
        setVelocidades(velocidades);
        setMaterialCuadro(materialCuadro);
    }

    @Override
    public void setCodigo(String codigo) {
        super.setCodigo(codigo);
        if (!getCodigo().startsWith("CAR-")) {
            throw new IllegalArgumentException("El codigo de una bicicleta de Ruta debe iniciar con CAR-.");
        }
    }

    public int getVelocidades() {
        return velocidades;
    }

    public void setVelocidades(int velocidades) {
        if (velocidades < 8 || velocidades > 24) {
            throw new IllegalArgumentException("Las velocidades deben estar entre 8 y 24.");
        }
        this.velocidades = velocidades;
    }

    public String getMaterialCuadro() {
        return materialCuadro;
    }

    public void setMaterialCuadro(String materialCuadro) {
        if (materialCuadro == null || !MATERIALES.contains(materialCuadro)) {
            throw new IllegalArgumentException("El material del cuadro debe ser Aluminio, Carbono o Acero.");
        }
        this.materialCuadro = materialCuadro;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    // Recargo del 12% si el cuadro es de carbono
    @Override
    public double calcularPrecioFinal() {
        double total = getPrecioLista();
        if ("Carbono".equalsIgnoreCase(materialCuadro)) {
            total = total + (total * 0.12);
        }
        return total;
    }
}
