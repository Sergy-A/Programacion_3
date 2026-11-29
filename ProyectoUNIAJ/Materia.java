import Proyecto_UNIAJC.Excepciones.ColaDeEsperaVaciaException;
import Proyecto_UNIAJC.Excepciones.CupoLlenoException;
import Proyecto_UNIAJC.Excepciones.PreRequisitoNoAprobadoException;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Materia {

    private String codigo;
    private String nombre;
    private int cuposMaximos;
    private int creditos;
    private int cuposDisponibles;

    private List<String> preRequisitos;
    private List<String> estudiantesInscritos;
    private Queue<String> colaDeEspera;

    public Materia(String codigo, String nombre, int cuposMaximos, int creditos) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.cuposMaximos = cuposMaximos;
        this.cuposDisponibles = cuposMaximos;
        this.creditos = creditos;
        this.preRequisitos = new LinkedList<>();
        this.estudiantesInscritos = new LinkedList<>();
        this.colaDeEspera = new LinkedList<>();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCupoMaximo() {
        return cuposMaximos;
    }

    public int getCuposDisponibles() {
        return cuposDisponibles;
    }

    public int getCreditos() {
        return creditos;
    }

    public List<String> getPrerequisitos() {
        return preRequisitos;
    }

    public Queue<String> getColaDeEspera() {
        return colaDeEspera;
    }

    public List<String> getEstudiantesInscritos() {
        return estudiantesInscritos;
    }

    public void agregarPreRequisito(String codigoMateriaReq) {
        if (!this.preRequisitos.contains(codigoMateriaReq)) {
            this.preRequisitos.add(codigoMateriaReq);
        }
    }

    public void validarPreRequisitos(List<String> historialEstudiante) throws PreRequisitoNoAprobadoException {
        for (String req : preRequisitos) {
            if (!historialEstudiante.contains(req)) {
                throw new PreRequisitoNoAprobadoException(
                    "Falta aprobar el pre-requisito " + req + " para inscribir " + codigo
                );
            }
        }
    }

    // Retorna true si quedó inscrito; si está llena, lanza CupoLlenoException tras encolar
    public boolean inscribirEstudiante(String idEstudiante, List<String> historialEstudiante)
            throws PreRequisitoNoAprobadoException, CupoLlenoException {
        validarPreRequisitos(historialEstudiante);
        if (estudiantesInscritos.contains(idEstudiante) || colaDeEspera.contains(idEstudiante)) {
            return true;
        }
        if (cuposDisponibles > 0) {
            estudiantesInscritos.add(idEstudiante);
            cuposDisponibles--;
            return true;
        } else {
            colaDeEspera.add(idEstudiante);
            throw new CupoLlenoException(
                "Materia llena. Estudiante " + idEstudiante + " agregado a la cola de espera."
            );
        }
    }

    public String cancelarInscripcion(String idEstudiante) throws ColaDeEsperaVaciaException {
        if (!estudiantesInscritos.remove(idEstudiante)) {
            return null;
        }
        cuposDisponibles++;
        if (colaDeEspera.isEmpty()) {
            throw new ColaDeEsperaVaciaException("Cupo liberado, pero la cola de espera está vacía.");
        }
        String siguienteId = colaDeEspera.poll();
        estudiantesInscritos.add(siguienteId);
        cuposDisponibles--;
        return siguienteId;
    }
}
