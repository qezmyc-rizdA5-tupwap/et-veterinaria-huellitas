package cl.duoc.huellitas.model;

public abstract class AtencionVeterinaria {
    protected String codigoAtencion;
    protected String fechaHora;
    protected String profesional;
    protected String estado;
    protected Mascota mascota;

    public AtencionVeterinaria(String codigoAtencion, String fechaHora,
                               String profesional, String estado, Mascota mascota) throws DatoInvalidoException {
        setCodigoAtencion(codigoAtencion);
        setFechaHora(fechaHora);
        setProfesional(profesional);
        setEstado(estado);
        setMascota(mascota);
    }

    public abstract double calcularCosto();
    public abstract String getTipoAtencion();

    public String getCodigoAtencion() {
        return codigoAtencion;
    }

    public void setCodigoAtencion(String codigoAtencion) throws DatoInvalidoException {
        if (codigoAtencion == null || codigoAtencion.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar el código de atención.");
        }
        this.codigoAtencion = codigoAtencion.trim();
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) throws DatoInvalidoException {
        if (fechaHora == null || fechaHora.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar la fecha y hora.");
        }
        this.fechaHora = fechaHora.trim();
    }

    public String getProfesional() {
        return profesional;
    }

    public void setProfesional(String profesional) throws DatoInvalidoException {
        if (profesional == null || profesional.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar el nombre del veterinario.");
        }
        this.profesional = profesional.trim();
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws DatoInvalidoException {
        if (estado == null || estado.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe seleccionar un estado.");
        }
        this.estado = estado.trim();
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) throws DatoInvalidoException {
        if (mascota == null) {
            throw new DatoInvalidoException("Debe seleccionar una mascota.");
        }
        this.mascota = mascota;
    }
}