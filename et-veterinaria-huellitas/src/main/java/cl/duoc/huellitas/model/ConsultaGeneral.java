package cl.duoc.huellitas.model;

public class ConsultaGeneral extends AtencionVeterinaria {
    private String motivoConsulta;
    private int duracionMinutos;

    public ConsultaGeneral(String codigoAtencion, String fechaHora, String profesional,
                           String estado, Mascota mascota, String motivoConsulta, int duracionMinutos)
            throws DatoInvalidoException {
        super(codigoAtencion, fechaHora, profesional, estado, mascota);
        setMotivoConsulta(motivoConsulta);
        setDuracionMinutos(duracionMinutos);
    }

    // Constructor 2 (Sobrecarga): sin estado, llama al Constructor 1 con "AGENDADA"
    public ConsultaGeneral(String codigoAtencion, String fechaHora, String profesional,
                           Mascota mascota, String motivoConsulta, int duracionMinutos)
            throws DatoInvalidoException {
        this(codigoAtencion, fechaHora, profesional, "AGENDADA", mascota, motivoConsulta, duracionMinutos);
    }

    @Override
    public double calcularCosto() {
        return 15000 + (duracionMinutos * 300);
    }

    @Override
    public String getTipoAtencion() {
        return "CONSULTA";
    }

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public void setMotivoConsulta(String motivoConsulta) throws DatoInvalidoException {
        if (motivoConsulta == null || motivoConsulta.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar el motivo de la consulta.");
        }
        this.motivoConsulta = motivoConsulta.trim();
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) throws DatoInvalidoException {
        if (duracionMinutos <= 0 || duracionMinutos > 120) {
            throw new DatoInvalidoException("La duración debe estar entre 1 y 240 minutos.");
        }
        this.duracionMinutos = duracionMinutos;
    }
}