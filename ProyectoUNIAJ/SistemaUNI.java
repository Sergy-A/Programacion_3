import Proyecto_UNIAJC.Excepciones.*;
import Proyecto_UNIAJC.HistorialAcciones.Operacion;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class SistemaUNI {

    public static class Facultad {
        private final String codigo;
        private final String nombre;

        public Facultad(String codigo, String nombre) {
            this.codigo = codigo;
            this.nombre = nombre;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getNombre() {
            return nombre;
        }

        @Override
        public String toString() {
            return codigo + " - " + nombre;
        }
    }

    private static class SolicitudBatch {
        final String idEstudiante;
        final String codigoMateria;

        SolicitudBatch(String idEstudiante, String codigoMateria) {
            this.idEstudiante = idEstudiante;
            this.codigoMateria = codigoMateria;
        }
    }

    private HashMap<String, Estudiante> estudianteMap;
    private TreeMap<String, Aula> aulaMap;
    private HashMap<String, Materia> materiaMap;
    private Facultad[] facultades; // Arreglo estático de tamaño fijo 5
    private HistorialAcciones historialAcciones;
    private Stack<String> pilaReportesVistos;

    private int[][] matrizAdyacencia;
    private List<String> nombreEdificios;

    public SistemaUNI() {
        estudianteMap = new HashMap<>();
        aulaMap = new TreeMap<>();
        materiaMap = new HashMap<>();
        facultades = new Facultad[5];
        historialAcciones = new HistorialAcciones();
        pilaReportesVistos = new Stack<>();
        nombreEdificios = new ArrayList<>();

        inicializarFacultadesPredeterminadas();
        inicializarEdificiosPredeterminados();
        inicializarAulasPredeterminadas();
    }

    private void inicializarFacultadesPredeterminadas() {
        facultades[0] = new Facultad("FING", "Ingeniería");
        facultades[1] = new Facultad("FCSE", "Ciencias Sociales y Empresariales");
        facultades[2] = new Facultad("FEDU", "Educación");
        facultades[3] = new Facultad("FSAL", "Salud");
        facultades[4] = new Facultad("FART", "Artes y Diseño");
    }

    private void inicializarEdificiosPredeterminados() {
        nombreEdificios.add("Ingenieria");   // 0
        nombreEdificios.add("Biblioteca");   // 1
        nombreEdificios.add("Cafeteria");    // 2
        nombreEdificios.add("Rectoria");     // 3
        nombreEdificios.add("Laboratorios"); // 4

        int a = 5;
        matrizAdyacencia = new int[a][a];
        for (int i = 0; i < a; i++) {
            Arrays.fill(matrizAdyacencia[i], 9999);
            matrizAdyacencia[i][i] = 0;
        }

        agregarConexionEdificios(0, 2, 150); // Ingenieria <-> Cafeteria (150m)
        agregarConexionEdificios(2, 3, 180); // Cafeteria <-> Rectoria (180m)
        agregarConexionEdificios(0, 1, 100); // Ingenieria <-> Biblioteca (100m)
        agregarConexionEdificios(1, 4, 200); // Biblioteca <-> Laboratorios (200m)
        agregarConexionEdificios(3, 4, 90);  // Rectoria <-> Laboratorios (90m)
    }

    private void inicializarAulasPredeterminadas() {
        aulaMap.put("101", new Aula("101", "Aula 101", 30));
        aulaMap.put("202", new Aula("202", "Aula 202", 45));
        aulaMap.put("303", new Aula("303", "Laboratorio 303", 25));
    }

    // --- GESTIÓN DE ESTUDIANTES ---
    public void registrarEstudiante(String id, String nombre, String email, int semestre) {
        Estudiante est = new Estudiante(id, nombre, email, semestre);
        estudianteMap.put(id, est);
        historialAcciones.registrarOperacion(new Operacion(
            "REGISTRAR_ESTUDIANTE",
            "Registro estudiante " + id,
            () -> estudianteMap.remove(id),
            () -> estudianteMap.put(id, est)
        ));
    }

    public Estudiante buscarEstudiante(String id) throws EstudianteNoEncontradoException {
        Estudiante est = estudianteMap.get(id);
        if (est == null) {
            throw new EstudianteNoEncontradoException("No existe estudiante con ID: " + id);
        }
        return est;
    }

    public void listarEstudiantes() {
        if (estudianteMap.isEmpty()) {
            System.out.println("No hay estudiantes registrados.");
            return;
        }
        for (Estudiante est : estudianteMap.values()) {
            System.out.println("------------------------------");
            est.mostrarInformacion();
        }
    }

    public void eliminarEstudiante(String id) throws EstudianteNoEncontradoException {
        Estudiante eliminado = estudianteMap.remove(id);
        if (eliminado == null) {
            throw new EstudianteNoEncontradoException("No existe estudiante con ID: " + id);
        }
        historialAcciones.registrarOperacion(new Operacion(
            "ELIMINAR_ESTUDIANTE",
            "Baja definitiva estudiante " + id,
            () -> estudianteMap.put(id, eliminado),
            () -> estudianteMap.remove(id)
        ));
    }

    // --- GESTIÓN DE MATERIAS ---
    public void crearMateria(String codigo, String nombre, int cuposMaximos, int creditos) {
        Materia mat = new Materia(codigo, nombre, cuposMaximos, creditos);
        materiaMap.put(codigo, mat);
    }

    public void agregarPreRequisito(String codigoMateria, String codigoReq) {
        Materia mat = materiaMap.get(codigoMateria);
        if (mat == null) {
            throw new NoSuchElementException("No existe la materia: " + codigoMateria);
        }
        mat.agregarPreRequisito(codigoReq);
    }

    public void mostrarPreRequisitos(String codigoMateria) {
        Materia mat = materiaMap.get(codigoMateria);
        if (mat == null) {
            throw new NoSuchElementException("No existe la materia: " + codigoMateria);
        }
        System.out.println("Pre-requisitos de " + mat.getCodigo() + " (" + mat.getNombre() + "): " + mat.getPrerequisitos());
    }

    public void inscribirEstudiante(String codigoMateria, String idEstudiante)
            throws EstudianteNoEncontradoException, PreRequisitoNoAprobadoException, CupoLlenoException {
        Estudiante est = buscarEstudiante(idEstudiante);
        Materia mat = materiaMap.get(codigoMateria);
        if (mat == null) {
            throw new NoSuchElementException("No existe la materia: " + codigoMateria);
        }
        mat.inscribirEstudiante(idEstudiante, est.getHistorialMaterias());
        est.getHistorialMaterias().add(codigoMateria);
        System.out.println("Inscripción exitosa de " + idEstudiante + " en " + codigoMateria);

        historialAcciones.registrarOperacion(new Operacion(
            "INSCRIBIR",
            "Inscribir " + idEstudiante + " en " + codigoMateria,
            () -> {
                mat.getEstudiantesInscritos().remove(idEstudiante);
                est.getHistorialMaterias().remove(codigoMateria);
            },
            () -> {
                if (!mat.getEstudiantesInscritos().contains(idEstudiante)) {
                    mat.getEstudiantesInscritos().add(idEstudiante);
                }
                if (!est.getHistorialMaterias().contains(codigoMateria)) {
                    est.getHistorialMaterias().add(codigoMateria);
                }
            }
        ));
    }

    public void cancelarInscripcion(String codigoMateria, String idEstudiante) throws ColaDeEsperaVaciaException {
        Materia mat = materiaMap.get(codigoMateria);
        if (mat == null) {
            throw new NoSuchElementException("No existe la materia: " + codigoMateria);
        }
        List<String> inscritosAntes = new LinkedList<>(mat.getEstudiantesInscritos());
        Queue<String> colaAntes = new LinkedList<>(mat.getColaDeEspera());
        String asignado = mat.cancelarInscripcion(idEstudiante);
        System.out.println("Cancelación exitosa. Cupo liberado.");
        if (asignado != null) {
            System.out.println("Asignando cupo a " + asignado + " (primer estudiante en cola).");
        }
        historialAcciones.registrarOperacion(new Operacion(
            "CANCELAR_INSCRIPCION",
            "Cancelar inscripción de " + idEstudiante + " en " + codigoMateria,
            () -> {
                mat.getEstudiantesInscritos().clear();
                mat.getEstudiantesInscritos().addAll(inscritosAntes);
                mat.getColaDeEspera().clear();
                mat.getColaDeEspera().addAll(colaAntes);
            },
            () -> {
                try {
                    mat.cancelarInscripcion(idEstudiante);
                } catch (ColaDeEsperaVaciaException ignored) {
                }
            }
        ));
    }

    public void mostrarColaDeEspera(String codigoMateria) throws ColaDeEsperaVaciaException {
        Materia mat = materiaMap.get(codigoMateria);
        if (mat == null) {
            throw new NoSuchElementException("No existe la materia: " + codigoMateria);
        }
        if (mat.getColaDeEspera().isEmpty()) {
            throw new ColaDeEsperaVaciaException("La cola de espera de " + codigoMateria + " está vacía.");
        }
        int pos = 1;
        for (String id : mat.getColaDeEspera()) {
            System.out.println("Posición " + (pos++) + ": " + id);
        }
    }

    // --- GESTIÓN DE HORARIOS ---
    public void reservarHorario(String codigoAula, int dia, int hora, int duracion) throws HorarioConflictivoException {
        Aula aula = aulaMap.get(codigoAula);
        if (aula == null) {
            throw new NoSuchElementException("No existe el aula " + codigoAula + ". Aulas: " + aulaMap.keySet());
        }
        aula.reservar(dia, hora, duracion);
        System.out.println("Reserva exitosa en aula " + codigoAula + " (día " + dia + ", hora " + hora + ", duración " + duracion + "h).");

        historialAcciones.registrarOperacion(new Operacion(
            "RESERVAR_HORARIO",
            "Reservar aula " + codigoAula + " día " + dia + " hora " + hora,
            () -> aula.liberar(dia, hora, duracion),
            () -> {
                try {
                    aula.reservar(dia, hora, duracion);
                } catch (HorarioConflictivoException ignored) {
                }
            }
        ));
    }

    public void liberarHorario(String codigoAula, int dia, int hora, int duracion) {
        Aula aula = aulaMap.get(codigoAula);
        if (aula == null) {
            throw new NoSuchElementException("No existe el aula " + codigoAula);
        }
        aula.liberar(dia, hora, duracion);
        System.out.println("Horario liberado en aula " + codigoAula);
        historialAcciones.registrarOperacion(new Operacion(
            "LIBERAR_HORARIO",
            "Liberar aula " + codigoAula + " día " + dia + " hora " + hora,
            () -> {
                try {
                    aula.reservar(dia, hora, duracion);
                } catch (HorarioConflictivoException ignored) {
                }
            },
            () -> aula.liberar(dia, hora, duracion)
        ));
    }

    public void consultarDisponibilidad(String codigoAula, int dia, int hora) {
        Aula aula = aulaMap.get(codigoAula);
        if (aula == null) {
            throw new NoSuchElementException("No existe el aula " + codigoAula);
        }
        boolean libre = aula.consultarDisponibilidad(dia, hora);
        System.out.println("Aula " + codigoAula + " | Día " + dia + " | Hora " + hora + ":00 -> " + (libre ? "LIBRE" : "OCUPADO"));
    }

    // --- RUTAS ENTRE EDIFICIOS (DIJKSTRA) ---
    public void agregarConexionEdificios(int origen, int destino, int distancia) {
        if (origen < 0 || origen >= nombreEdificios.size() || destino < 0 || destino >= nombreEdificios.size()) {
            throw new IndexOutOfBoundsException("Índice de edificio fuera de rango (0-" + (nombreEdificios.size() - 1) + ").");
        }
        matrizAdyacencia[origen][destino] = distancia;
        matrizAdyacencia[destino][origen] = distancia;
    }

    public void calcularRutaDijkstra(int origen, int destino) {
        int n = nombreEdificios.size();
        if (origen < 0 || origen >= n || destino < 0 || destino >= n) {
            throw new IndexOutOfBoundsException("Índice de edificio fuera de rango (0-" + (n - 1) + ").");
        }
        int[] distancias = new int[n];
        boolean[] visitados = new boolean[n];
        int[] padres = new int[n];
        int[] indicesNodos = crearRangoIndices(n);

        Arrays.fill(distancias, 9999);
        Arrays.fill(padres, -1);
        distancias[origen] = 0;

        for (int paso = 0; paso < n - 1; paso++) {
            int u = minDistance(distancias, visitados, n);
            if (u == -1) {
                break;
            }
            visitados[u] = true;

            for (int v : indicesNodos) {
                if (!visitados[v] && matrizAdyacencia[u][v] != 9999 &&
                    distancias[u] + matrizAdyacencia[u][v] < distancias[v]) {
                    distancias[v] = distancias[u] + matrizAdyacencia[u][v];
                    padres[v] = u;
                }
            }
        }

        mostrarResultadoDijkstra(destino, distancias, padres);
    }

    private int minDistance(int[] distancias, boolean[] visitados, int n) {
        int min = 9999;
        int minIndex = -1;
        for (int v : crearRangoIndices(n)) {
            if (!visitados[v] && distancias[v] <= min) {
                min = distancias[v];
                minIndex = v;
            }
        }
        return minIndex;
    }

    private void mostrarResultadoDijkstra(int destino, int[] distancias, int[] padres) {
        System.out.println("Ruta mas corta:");
        List<Integer> camino = new ArrayList<>();
        int actual = destino;
        while (actual != -1) {
            camino.add(0, actual);
            actual = padres[actual];
        }

        StringBuilder sb = new StringBuilder();
        int posicion = 0;
        for (int idEdificioActual : camino) {
            sb.append(nombreEdificios.get(idEdificioActual));
            if (posicion < camino.size() - 1) {
                int idEdificioSiguiente = camino.get(posicion + 1);
                int d = matrizAdyacencia[idEdificioActual][idEdificioSiguiente];
                sb.append(" -> (").append(d).append("m) -> ");
            }
            posicion++;
        }

        System.out.println(sb.toString());
        System.out.println("Distancia TOTAL: " + distancias[destino] + " metros");
    }

    private int[] crearRangoIndices(int limite) {
        int[] indices = new int[Math.max(0, limite)];
        for (int i = 0; i < indices.length; i++) {
            indices[i] = i;
        }
        return indices;
    }

    // --- REPORTES ACADÉMICOS Y NAVEGACIÓN CON PILA ---
    public void registrarNota(String idEstudiante, int semIndex, int matIndex, double nota) throws EstudianteNoEncontradoException {
        Estudiante est = buscarEstudiante(idEstudiante);
        Double notaAnterior = est.obtenerNota(semIndex, matIndex);
        est.registrarNota(semIndex, matIndex, nota);
        System.out.println("Nota registrada correctamente.");

        historialAcciones.registrarOperacion(new Operacion(
            "REGISTRAR_NOTA",
            "Nota " + nota + " en semestre " + semIndex + " materia " + matIndex,
            () -> est.getNotas()[semIndex][matIndex] = notaAnterior,
            () -> est.getNotas()[semIndex][matIndex] = nota
        ));
    }

    public void verReporteAcademico(String idEstudiante) throws EstudianteNoEncontradoException {
        Estudiante est = buscarEstudiante(idEstudiante);
        StringBuilder reporte = new StringBuilder();
        reporte.append("=== REPORTE ACADEMICO ===\n");
        reporte.append("Estudiante: ").append(est.getNombre()).append(" (ID: ").append(est.getId()).append(")\n");

        Double[][] notas = est.getNotas();
        for (int s = 0; s < 10; s++) {
            boolean tieneNotas = false;
            StringBuilder bloqueSem = new StringBuilder("Semestre " + (s + 1) + ":\n");
            for (int m = 0; m < 20; m++) {
                if (notas[s][m] != null) {
                    tieneNotas = true;
                    bloqueSem.append("  Materia ").append(m + 1).append(": ").append(notas[s][m]).append("\n");
                }
            }
            if (tieneNotas) {
                bloqueSem.append(String.format("  Promedio: %.2f%n", est.calcularPromedioSemestre(s)));
                reporte.append(bloqueSem);
            }
        }

        reporte.append("=== RESUMEN ===\n");
        reporte.append(String.format("Promedio acumulado: %.2f%n", est.calcularPromedioAcumulado()));
        reporte.append("Materias aprobadas: ").append(est.contarAprobadas()).append("\n");
        reporte.append("Materias reprobadas: ").append(est.contarReprobadas()).append("\n");

        String textoReporte = reporte.toString();
        System.out.print(textoReporte);
        pilaReportesVistos.push(textoReporte);
    }

    public void navegarReportesAtras() throws PilaDeshacerVaciaException {
        if (pilaReportesVistos.isEmpty()) {
            throw new PilaDeshacerVaciaException("No hay reportes anteriores en la pila de navegación.");
        }
        String ultimo = pilaReportesVistos.pop();
        System.out.println("--- Reporte anterior recuperado de la pila ---");
        System.out.print(ultimo);
    }

    // --- DESHACER / REHACER ---
    public void deshacerUltimaOperacion() throws PilaDeshacerVaciaException {
        Operacion op = historialAcciones.deshacer();
        System.out.println("Operación deshecha: " + op.getDescripcion());
    }

    public void rehacerUltimaOperacion() throws PilaDeshacerVaciaException {
        Operacion op = historialAcciones.rehacer();
        System.out.println("Operación rehecha: " + op.getDescripcion());
    }

    // --- PROCESAMIENTO POR LOTES (BATCH CON COLA DESDE CSV) ---
    public void procesarArchivoCSV(String rutaArchivo) throws ArchivoInvalidoException {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty() || !rutaArchivo.toLowerCase().endsWith(".csv")) {
            throw new ArchivoInvalidoException("El archivo debe existir y tener extensión .csv");
        }

        Queue<SolicitudBatch> colaBatch = new LinkedList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.equalsIgnoreCase("idEstudiante,codigoMateria")) {
                    continue;
                }
                String[] partes = linea.split(",");
                if (partes.length < 2) {
                    throw new ArchivoInvalidoException("Línea CSV inválida: " + linea);
                }
                colaBatch.add(new SolicitudBatch(partes[0].trim(), partes[1].trim()));
            }
        } catch (IOException e) {
            throw new ArchivoInvalidoException("No se pudo leer el archivo CSV: " + e.getMessage());
        }

        int total = colaBatch.size();
        int exitosas = 0;
        int fallidas = 0;
        int idx = 1;

        System.out.println("=== PROCESAMIENTO MASIVO (BATCH) ===");
        System.out.println("Archivo: " + rutaArchivo);
        System.out.println("Se encolaron " + total + " solicitudes.");
        System.out.println("Procesando cola...");

        while (!colaBatch.isEmpty()) {
            SolicitudBatch sol = colaBatch.poll();
            try {
                inscribirEstudiante(sol.codigoMateria, sol.idEstudiante);
                System.out.println("[" + idx + "/" + total + "] " + sol.idEstudiante + " -> " + sol.codigoMateria + " : Exitosa");
                exitosas++;
            } catch (Exception ex) {
                System.out.println("[" + idx + "/" + total + "] " + sol.idEstudiante + " -> " + sol.codigoMateria + " : Fallida (" + ex.getMessage() + ")");
                fallidas++;
            }
            idx++;
        }

        System.out.println("=== RESUMEN ===");
        System.out.println("Exitosas: " + exitosas);
        System.out.println("Fallidas: " + fallidas);
    }
}
