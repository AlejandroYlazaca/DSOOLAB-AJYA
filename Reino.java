import java.io.Serializable;
import java.util.ArrayList;

public class Reino implements Serializable {
    private String nombre;
    private ArrayList<Ejercito> ejercitos;

    public Reino(String nombre, int cantidadEjercitos, boolean conEspeciales) {
        this.nombre = nombre;
        this.ejercitos = new ArrayList<>();
        generarEjercitos(cantidadEjercitos, conEspeciales);
    }

    public void generarEjercitos(int cantidad, boolean conEspeciales) {
        if (ejercitos.isEmpty()) {
            for (int i = 1; i <= cantidad; i++) {
                Ejercito ejercito = new Ejercito(getCodigo() + i, this);
                ejercito.generarSoldados(conEspeciales);
                ejercitos.add(ejercito);
            }
        }
    }

    public void agregarEjercito(Ejercito ejercito) {
        if (ejercito != null) {
            ejercitos.add(ejercito);
        }
    }

    public void eliminarEjercito(Ejercito ejercito) {
        ejercitos.remove(ejercito);
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigo() {
        if (nombre.length() >= 2) {
            return nombre.substring(0, 2).toUpperCase();
        }
        return nombre.toUpperCase();
    }

    public ArrayList<Ejercito> getEjercitos() {
        return ejercitos;
    }

    public void mostrarEjercitos() {
        System.out.println("Reino: " + nombre);
        for (int i = 0; i < ejercitos.size(); i++) {
            System.out.println((i + 1) + ". " + ejercitos.get(i));
        }
    }

    @Override
    public String toString() {
        return "Reino: " + nombre;
    }
}
