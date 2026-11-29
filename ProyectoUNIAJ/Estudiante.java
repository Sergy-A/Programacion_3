import java.util.LinkedList;
import java.util.List;

public class Estudiante extends Persona {

    private int semestre;
    // Matriz estática de 10 semestres (0..9) y hasta 20 materias por semestre (0..19)
    private Double[][] notas;
    // Lista enlazada para historial de materias cursadas / inscritas
    private List<String> historialMaterias;

    public Estudiante(String id, String nombre, String email, int semestre) {
        super(id, nombre, email);
        this.semestre = semestre;
        this.notas = new Double[10][20];
        this.historialMaterias = new LinkedList<>();
    }

    public int getSemestre() {
        return semestre;
    }

    public void setSemestre(int semestre) {
        this.semestre = semestre;
    }

    public Double[][] getNotas() {
        return notas;
    }

    public Double obtenerNota(int semIndex, int matIndex) {
        if (semIndex >= 0 && semIndex < 10 && matIndex >= 0 && matIndex < 20) {
            return notas[semIndex][matIndex];
        }
        return null;
    }

    public void registrarNota(int semIndex, int matIndex, double nota) {
        if (semIndex < 0 || semIndex >= 10 || matIndex < 0 || matIndex >= 20) {
            throw new IndexOutOfBoundsException("Semestre debe estar entre 0-9 y materia entre 0-19.");
        }
        if (nota < 0.0 || nota > 5.0) {
            throw new IllegalArgumentException("La nota debe estar entre 0.0 y 5.0.");
        }
        notas[semIndex][matIndex] = nota;
    }

    public double calcularPromedioSemestre(int semIndex) {
        if (semIndex < 0 || semIndex >= 10) {
            return 0.0;
        }
        double suma = 0.0;
        int contador = 0;
        for (int m = 0; m < 20; m++) {
            if (notas[semIndex][m] != null) {
                suma += notas[semIndex][m];
                contador++;
            }
        }
        return contador == 0 ? 0.0 : suma / contador;
    }

    public double calcularPromedioAcumulado() {
        double suma = 0.0;
        int contador = 0;
        for (int s = 0; s < 10; s++) {
            for (int m = 0; m < 20; m++) {
                if (notas[s][m] != null) {
                    suma += notas[s][m];
                    contador++;
                }
            }
        }
        return contador == 0 ? 0.0 : suma / contador;
    }

    public int contarAprobadas() {
        int aprobadas = 0;
        for (int s = 0; s < 10; s++) {
            for (int m = 0; m < 20; m++) {
                if (notas[s][m] != null && notas[s][m] >= 3.0) {
                    aprobadas++;
                }
            }
        }
        return aprobadas;
    }

    public int contarReprobadas() {
        int reprobadas = 0;
        for (int s = 0; s < 10; s++) {
            for (int m = 0; m < 20; m++) {
                if (notas[s][m] != null && notas[s][m] < 3.0) {
                    reprobadas++;
                }
            }
        }
        return reprobadas;
    }

    public List<String> getHistorialMaterias() {
        return historialMaterias;
    }

    @Override
    public void mostrarInformacion() {
        System.out.println("ID: " + getId());
        System.out.println("Nombre: " + getNombre());
        System.out.println("Email: " + getEmail());
        System.out.println("Semestre: " + getSemestre());
        System.out.printf("Promedio acumulado: %.2f%n", calcularPromedioAcumulado());
    }
}
