package cl.duoc.ruedalibre.model;

import java.util.Arrays;
import java.util.List;

public class BicicletaMontana extends Bicicleta implements Garantizable {

    public static final String TIPO = "Montaña";
    public static final List<String> SUSPENSIONES = Arrays.asList("Rígida", "Delantera", "Doble");
    public static final List<Double> RODADOS = Arrays.asList(26.0, 27.5, 29.0);

    private String tipoSuspension;
    private double rodado;

    public BicicletaMontana(String codigo, String marca, String modelo, int anio, String talla,
                            int precioLista, String estado, Cliente cliente,
                            String tipoSuspension, double rodado) {
        super(codigo, marca, modelo, anio, talla, precioLista, estado, cliente);
        setTipoSuspension(tipoSuspension);
        setRodado(rodado);
    }

    @Override
    public void setCodigo(String codigo) {
        super.setCodigo(codigo);
        if (!getCodigo().startsWith("MON-")) {
            throw new IllegalArgumentException("El codigo de una bicicleta de Montaña debe iniciar con MON-.");
        }
    }

    public String getTipoSuspension() {
        return tipoSuspension;
    }

    public void setTipoSuspension(String tipoSuspension) {
        if (tipoSuspension == null || !SUSPENSIONES.contains(tipoSuspension)) {
            throw new IllegalArgumentException("La suspension debe ser Rígida, Delantera o Doble.");
        }
        this.tipoSuspension = tipoSuspension;
    }

    public double getRodado() {
        return rodado;
    }

    public void setRodado(double rodado) {
        if (!RODADOS.contains(rodado)) {
            throw new IllegalArgumentException("El rodado debe ser 26, 27.5 o 29.");
        }
        this.rodado = rodado;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    // Recargo del 5% si tiene suspension doble
    @Override
    public double calcularPrecioFinal() {
        double total = getPrecioLista();
        if ("Doble".equalsIgnoreCase(tipoSuspension)) {
            total = total + (total * 0.05);
        }
        return total;
    }

    @Override
    public int calcularMesesGarantia() {
        return 12;
    }
}
