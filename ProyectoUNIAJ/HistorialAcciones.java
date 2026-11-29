import Proyecto_UNIAJC.Excepciones.PilaDeshacerVaciaException;
import java.util.Stack;

public class HistorialAcciones {

    public static class Operacion {
        private final String tipo;
        private final String descripcion;
        private final Runnable revertir;
        private final Runnable reaplicar;

        public Operacion(String tipo, String descripcion, Runnable revertir, Runnable reaplicar) {
            this.tipo = tipo;
            this.descripcion = descripcion;
            this.revertir = revertir;
            this.reaplicar = reaplicar;
        }

        public String getTipo() {
            return tipo;
        }

        public String getDescripcion() {
            return descripcion;
        }

        public void deshacerEstado() {
            if (revertir != null) {
                revertir.run();
            }
        }

        public void rehacerEstado() {
            if (reaplicar != null) {
                reaplicar.run();
            }
        }
    }

    private Stack<Operacion> pilaDeshacer = new Stack<>();
    private Stack<Operacion> pilaRehacer = new Stack<>();

    public void registrarOperacion(Operacion operacion) {
        pilaDeshacer.push(operacion);
        pilaRehacer.clear();
    }

    public Operacion deshacer() throws PilaDeshacerVaciaException {
        if (pilaDeshacer.isEmpty()) {
            throw new PilaDeshacerVaciaException("No hay operaciones para deshacer.");
        }
        Operacion op = pilaDeshacer.pop();
        op.deshacerEstado();
        pilaRehacer.push(op);
        return op;
    }

    public Operacion rehacer() throws PilaDeshacerVaciaException {
        if (pilaRehacer.isEmpty()) {
            throw new PilaDeshacerVaciaException("No hay operaciones para rehacer.");
        }
        Operacion op = pilaRehacer.pop();
        op.rehacerEstado();
        pilaDeshacer.push(op);
        return op;
    }
}
