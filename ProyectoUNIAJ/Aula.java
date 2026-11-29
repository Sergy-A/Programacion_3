import Proyecto_UNIAJC.Excepciones.HorarioConflictivoException;

public class Aula implements Comparable<Aula> {

    private String codigo;
    private String nombre;
    private int capacidad;
    // Matriz [7][24]: 0=Domingo..6=Sábado, horas 24. true = ocupado, false = libre
    private boolean[][] matrizHorarios;

    public Aula(String codigo, String nombre, int capacidad) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.matrizHorarios = new boolean[7][24];
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public boolean[][] getMatrizHorarios() {
        return matrizHorarios;
    }

    @Override
    public int compareTo(Aula otraAula) {
        return this.codigo.compareTo(otraAula.codigo);
    }

    public boolean consultarDisponibilidad(int dia, int hora) {
        if (dia < 0 || dia >= 7 || hora < 0 || hora >= 24) {
            return false;
        }
        return !matrizHorarios[dia][hora];
    }

    public void reservar(int dia, int hora, int duracion) throws HorarioConflictivoException {
        if (dia < 0 || dia >= 7 || hora < 0 || duracion <= 0) {
            throw new HorarioConflictivoException("Día (0-6), hora (0-23) o duración inválidos.");
        }
        int[] horasObjetivo = obtenerRangoHoras(hora, duracion);
        for (int horaActual : horasObjetivo) {
            if (horaActual >= 24 || matrizHorarios[dia][horaActual]) {
                throw new HorarioConflictivoException(
                    "El horario en el día " + dia + " a las " + horaActual + ":00 ya está ocupado o fuera de rango."
                );
            }
        }
        for (int horaActual : horasObjetivo) {
            matrizHorarios[dia][horaActual] = true;
        }
    }

    public void liberar(int dia, int hora, int duracion) {
        if (dia < 0 || dia >= 7 || hora < 0 || duracion <= 0) {
            return;
        }
        int[] horasObjetivo = obtenerRangoHoras(hora, duracion);
        for (int horaActual : horasObjetivo) {
            if (horaActual < 24) {
                matrizHorarios[dia][horaActual] = false;
            }
        }
    }

    private int[] obtenerRangoHoras(int horaInicio, int duracion) {
        int tamano = Math.max(0, duracion);
        int[] rango = new int[tamano];
        for (int i = 0; i < tamano; i++) {
            rango[i] = horaInicio + i;
        }
        return rango;
    }
}
