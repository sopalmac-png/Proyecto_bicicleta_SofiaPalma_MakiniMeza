package cl.duoc.ruedalibre.model;

public class Cliente {

    private int id;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(int id, String nombreCompleto, String telefono, String correo) {
        this.id = id;
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del cliente no puede estar vacio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El telefono debe tener 9 digitos.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("El correo electronico no es valido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + correo + ")";
    }
}
