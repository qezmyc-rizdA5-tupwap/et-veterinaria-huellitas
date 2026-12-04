package cl.duoc.huellitas.model;

public class Mascota {
    private String codigoMascota;
    private String nombre;
    private String especie;
    private int edad;
    private String nombreResponsable;
    private String telefono;

    public Mascota() {
    }

    public Mascota(String codigoMascota, String nombre, String especie, int edad,
                   String nombreResponsable, String telefono) throws DatoInvalidoException {
        setCodigoMascota(codigoMascota);
        setNombre(nombre);
        setEspecie(especie);
        setEdad(edad);
        setNombreResponsable(nombreResponsable);
        setTelefono(telefono);
    }

    public String getCodigoMascota() { return codigoMascota; }

    public void setCodigoMascota(String codigoMascota) throws DatoInvalidoException {
        if (codigoMascota == null || codigoMascota.trim().isEmpty()) {
            throw new DatoInvalidoException("El código de la mascota es obligatorio.");
        }
        this.codigoMascota = codigoMascota.trim();
    }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) throws DatoInvalidoException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre de la mascota no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getEspecie() { return especie; }

    public void setEspecie(String especie) throws DatoInvalidoException {
        if (especie == null || especie.trim().isEmpty()) {
            throw new DatoInvalidoException("La especie es obligatoria.");
        }
        this.especie = especie.trim();
    }

    public int getEdad() { return edad; }

    public void setEdad(int edad) throws DatoInvalidoException {
        if (edad < 0 || edad > 30) {
            throw new DatoInvalidoException("La edad debe estar entre 0 y 50 años.");
        }
        this.edad = edad;
    }

    public String getNombreResponsable() { return nombreResponsable; }

    public void setNombreResponsable(String nombreResponsable) throws DatoInvalidoException {
        if (nombreResponsable == null || nombreResponsable.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del responsable es obligatorio.");
        }
        this.nombreResponsable = nombreResponsable.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) throws DatoInvalidoException {
        if (telefono.trim().length() != 9) {
            throw new DatoInvalidoException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return codigoMascota + " - " + nombre + " (" + especie + ")";
    }
}