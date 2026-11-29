package Proyecto_UNIAJC;

import java.lang.reflect.InvocationTargetException;
import java.util.Scanner;

public class Menu {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Object sistema = null;

        try {
            sistema = Class.forName("Proyecto_UNIAJC.SistemaUNI")
                    .getDeclaredConstructor()
                    .newInstance();
        } catch (ReflectiveOperationException e) {
            System.out.println("Error al cargar SistemaUNI: " + e.getMessage());
            scanner.close();
            return;
        }

        int opcion = 0;

        do {
            System.out.println("\n=== PLANIFICACIÓN ACADÉMICA SISTEMA UNIVERSITARIO ===");
            System.out.println("=== GESTION DE ESTUDIANTES ===");
            System.out.println("1. Registrar estudiante");
            System.out.println("2. Buscar estudiante por ID");
            System.out.println("3. Listar todos los estudiantes");
            System.out.println("4. Eliminar estudiante");
            System.out.println("=== GESTION DE MATERIAS ===");
            System.out.println("5. Crear materia");
            System.out.println("6. Agregar pre-requisito");
            System.out.println("7. Mostrar pre-requisitos");
            System.out.println("8. Inscribir estudiante");
            System.out.println("9. Cancelar inscripcion");
            System.out.println("10. Mostrar cola de espera");
            System.out.println("=== GESTION DE HORARIOS ===");
            System.out.println("11. Reservar horario en aula");
            System.out.println("12. Liberar horario");
            System.out.println("13. Consultar disponibilidad");
            System.out.println("=== RUTAS ENTRE EDIFICIOS ===");
            System.out.println("14. Agregar conexion entre edificios");
            System.out.println("15. Calcular ruta mas corta (Dijkstra)");
            System.out.println("=== REPORTES ACADEMICOS ===");
            System.out.println("16. Registrar nota");
            System.out.println("17. Ver reporte academico");
            System.out.println("18. Navegador de reportes (atras/adelante)");
            System.out.println("=== SISTEMA DESHACER/REHACER ===");
            System.out.println("19. Deshacer última operacion");
            System.out.println("20. Rehacer ultima operacion");
            System.out.println("=== PROCESAMIENTO POR LOTES ===");
            System.out.println("21. Procesar archivo CSV");
            System.out.println("=== SALIR ===");
            System.out.println("22. Salir");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());

                switch (opcion) {
                    case 1:
                        System.out.println("REGISTRO DE ESTUDIANTE");
                        System.out.print("ID: ");
                        String id = scanner.nextLine();
                        System.out.print("Nombre: ");
                        String nombre = scanner.nextLine();
                        System.out.print("Email: ");
                        String email = scanner.nextLine();
                        System.out.print("Semestre actual: ");
                        int semestre = Integer.parseInt(scanner.nextLine());

                        sistema.getClass()
                                .getMethod("registrarEstudiante", String.class, String.class, String.class, int.class)
                                .invoke(sistema, id, nombre, email, semestre);
                        System.out.println("Estudiante registrado exitosamente.");
                        break;

                    case 2:
                        System.out.println("BUSCAR ESTUDIANTE");
                        System.out.print("ID: ");
                        String idBuscar = scanner.nextLine();
                        Object estudiante = sistema.getClass()
                                .getMethod("buscarEstudiante", String.class)
                                .invoke(sistema, idBuscar);
                        System.out.println("Resultado encontrado:");
                        estudiante.getClass()
                                .getMethod("mostrarInformacion")
                                .invoke(estudiante);
                        break;

                    case 3:
                        sistema.getClass().getMethod("listarEstudiantes").invoke(sistema);
                        break;

                    case 4:
                        System.out.print("ID a eliminar: ");
                        String idEliminar = scanner.nextLine();
                        sistema.getClass().getMethod("eliminarEstudiante", String.class).invoke(sistema, idEliminar);
                        System.out.println("Estudiante eliminado.");
                        break;

                    case 5:
                        System.out.print("Código materia: ");
                        String codMat = scanner.nextLine();
                        System.out.print("Nombre materia: ");
                        String nomMat = scanner.nextLine();
                        System.out.print("Cupos máximos: ");
                        int cupos = Integer.parseInt(scanner.nextLine());
                        System.out.print("Créditos: ");
                        int cred = Integer.parseInt(scanner.nextLine());
                        sistema.getClass()
                                .getMethod("crearMateria", String.class, String.class, int.class, int.class)
                                .invoke(sistema, codMat, nomMat, cupos, cred);
                        System.out.println("Materia creada exitosamente.");
                        break;

                    case 6:
                        System.out.print("Código materia: ");
                        String mCod = scanner.nextLine();
                        System.out.print("Código pre-requisito: ");
                        String reqCod = scanner.nextLine();
                        sistema.getClass()
                                .getMethod("agregarPreRequisito", String.class, String.class)
                                .invoke(sistema, mCod, reqCod);
                        System.out.println("Pre-requisito agregado.");
                        break;

                    case 7:
                        System.out.print("Código materia: ");
                        String mVer = scanner.nextLine();
                        sistema.getClass().getMethod("mostrarPreRequisitos", String.class).invoke(sistema, mVer);
                        break;

                    case 8:
                        System.out.print("Código materia: ");
                        String mIns = scanner.nextLine();
                        System.out.print("ID estudiante: ");
                        String eIns = scanner.nextLine();
                        sistema.getClass()
                                .getMethod("inscribirEstudiante", String.class, String.class)
                                .invoke(sistema, mIns, eIns);
                        break;

                    case 9:
                        System.out.print("Código materia: ");
                        String mCan = scanner.nextLine();
                        System.out.print("ID estudiante: ");
                        String eCan = scanner.nextLine();
                        sistema.getClass()
                                .getMethod("cancelarInscripcion", String.class, String.class)
                                .invoke(sistema, mCan, eCan);
                        break;

                    case 10:
                        System.out.print("Código materia: ");
                        String mCola = scanner.nextLine();
                        sistema.getClass().getMethod("mostrarColaDeEspera", String.class).invoke(sistema, mCola);
                        break;

                    case 11:
                        System.out.println("RESERVAR HORARIO EN AULA");
                        System.out.print("Aula (101, 202, 303): ");
                        String aRes = scanner.nextLine();
                        System.out.print("Día (0=Dom, 1=Lun, 2=Mar, 3=Mié, 4=Jue, 5=Vie, 6=Sáb): ");
                        int dRes = Integer.parseInt(scanner.nextLine());
                        System.out.print("Hora (0-23): ");
                        int hRes = Integer.parseInt(scanner.nextLine());
                        System.out.print("Duración (horas): ");
                        int durRes = Integer.parseInt(scanner.nextLine());
                        sistema.getClass()
                                .getMethod("reservarHorario", String.class, int.class, int.class, int.class)
                                .invoke(sistema, aRes, dRes, hRes, durRes);
                        break;

                    case 12:
                        System.out.print("Aula: ");
                        String aLib = scanner.nextLine();
                        System.out.print("Día (0-6): ");
                        int dLib = Integer.parseInt(scanner.nextLine());
                        System.out.print("Hora (0-23): ");
                        int hLib = Integer.parseInt(scanner.nextLine());
                        System.out.print("Duración (horas): ");
                        int durLib = Integer.parseInt(scanner.nextLine());
                        sistema.getClass()
                                .getMethod("liberarHorario", String.class, int.class, int.class, int.class)
                                .invoke(sistema, aLib, dLib, hLib, durLib);
                        break;

                    case 13:
                        System.out.print("Aula: ");
                        String aCon = scanner.nextLine();
                        System.out.print("Día (0-6): ");
                        int dCon = Integer.parseInt(scanner.nextLine());
                        System.out.print("Hora (0-23): ");
                        int hCon = Integer.parseInt(scanner.nextLine());
                        sistema.getClass()
                                .getMethod("consultarDisponibilidad", String.class, int.class, int.class)
                                .invoke(sistema, aCon, dCon, hCon);
                        break;

                    case 14:
                        System.out.println("Edificios: 0=Ingenieria, 1=Biblioteca, 2=Cafeteria, 3=Rectoria, 4=Laboratorios");
                        System.out.print("Origen (0-4): ");
                        int orig = Integer.parseInt(scanner.nextLine());
                        System.out.print("Destino (0-4): ");
                        int dest = Integer.parseInt(scanner.nextLine());
                        System.out.print("Distancia (metros): ");
                        int dist = Integer.parseInt(scanner.nextLine());
                        sistema.getClass()
                                .getMethod("agregarConexionEdificios", int.class, int.class, int.class)
                                .invoke(sistema, orig, dest, dist);
                        System.out.println("Conexión agregada.");
                        break;

                    case 15:
                        System.out.println("Edificios registrados:");
                        System.out.println("0: Ingenieria\n1: Biblioteca\n2: Cafeteria\n3: Rectoria\n4: Laboratorios");
                        System.out.print("Origen (0-4): ");
                        int oRuta = Integer.parseInt(scanner.nextLine());
                        System.out.print("Destino (0-4): ");
                        int dRuta = Integer.parseInt(scanner.nextLine());
                        sistema.getClass()
                                .getMethod("calcularRutaDijkstra", int.class, int.class)
                                .invoke(sistema, oRuta, dRuta);
                        break;

                    case 16:
                        System.out.print("ID estudiante: ");
                        String idNota = scanner.nextLine();
                        System.out.print("Semestre (0-9): ");
                        int sIdx = Integer.parseInt(scanner.nextLine());
                        System.out.print("Materia (0-19): ");
                        int mIdx = Integer.parseInt(scanner.nextLine());
                        System.out.print("Nota (0.0 - 5.0): ");
                        double nota = Double.parseDouble(scanner.nextLine());
                        sistema.getClass()
                                .getMethod("registrarNota", String.class, int.class, int.class, double.class)
                                .invoke(sistema, idNota, sIdx, mIdx, nota);
                        break;

                    case 17:
                        System.out.print("ID estudiante: ");
                        String idRep = scanner.nextLine();
                        sistema.getClass()
                                .getMethod("verReporteAcademico", String.class)
                                .invoke(sistema, idRep);
                        break;

                    case 18:
                        sistema.getClass().getMethod("navegarReportesAtras").invoke(sistema);
                        break;

                    case 19:
                        sistema.getClass().getMethod("deshacerUltimaOperacion").invoke(sistema);
                        break;

                    case 20:
                        sistema.getClass().getMethod("rehacerUltimaOperacion").invoke(sistema);
                        break;

                    case 21:
                        System.out.print("Ruta del archivo CSV (ej. inscripciones.csv): ");
                        String rutaCsv = scanner.nextLine();
                        sistema.getClass().getMethod("procesarArchivoCSV", String.class).invoke(sistema, rutaCsv);
                        break;

                    case 22:
                        System.out.println("Saliendo del sistema...");
                        break;

                    default:
                        System.out.println("Opción inválida.");
                }

            } catch (InvocationTargetException e) {
                Throwable causa = e.getCause();
                System.out.println("Error: " + causa.getClass().getSimpleName() + " -> " + causa.getMessage());
            } catch (Exception e) {
                System.out.println("Error: " + e.getClass().getSimpleName() + " -> " + e.getMessage());
            }

        } while (opcion != 22);

        scanner.close();
    }
}
