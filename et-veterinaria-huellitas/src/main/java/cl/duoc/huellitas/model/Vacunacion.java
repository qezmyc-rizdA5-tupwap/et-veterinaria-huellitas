
package cl.duoc.huellitas.model;

public class Vacunacion extends AtencionVeterinaria {
    private String nombreVacuna;
    private double dosisMl;

    public Vacunacion(String codigoAtencion, String fechaHora, String profesional,
                      String estado, Mascota mascota, String nombreVacuna, double dosisMl)
            throws DatoInvalidoException {
        super(codigoAtencion, fechaHora, profesional, estado, mascota);
        setNombreVacuna(nombreVacuna);
        setDosisMl(dosisMl);
    }

    @Override
    public double calcularCosto() {
        return 10000 + (dosisMl * 4500);
    }

    @Override
    public String getTipoAtencion() {
        return "VACUNACION";
    }

    public String getNombreVacuna() {
        return nombreVacuna;
    }

    public void setNombreVacuna(String nombreVacuna) throws DatoInvalidoException {
        if (nombreVacuna == null || nombreVacuna.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar el nombre de la vacuna.");
        }
        this.nombreVacuna = nombreVacuna.trim();
    }

    public double getDosisMl() {
        return dosisMl;
    }

    public void setDosisMl(double dosisMl) throws DatoInvalidoException {
        if (dosisMl < 0.1 || dosisMl > 5.0) {
            throw new DatoInvalidoException(
                    "La dosis debe estar entre 0.1 y 5.0 ml."
            );
        }
        this.dosisMl = dosisMl;
    }
}