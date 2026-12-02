import java.io.Serializable;
import java.util.Random;

public abstract class Soldado implements Serializable {
    private String nombre;
    private int nivelAtaque;
    private int nivelDefensa;
    private int nivelVida;
    private int vidaActual;
    private int velocidad;
    private String actitud;
    private boolean vive;
    private boolean protegido;
    private int numeroCreacion;
    private static int totalCreados = 0;
    private static final Random random = new Random();

    public Soldado() {
        this("Soldado" + (totalCreados + 1), aleatorio(1, 5), aleatorio(1, 5), aleatorio(1, 5));
    }

    public Soldado(String nombre, int nivelVida) {
        this(nombre, aleatorio(1, 5), aleatorio(1, 5), nivelVida);
    }

    public Soldado(String nombre, int nivelAtaque, int nivelDefensa, int nivelVida) {
        this.nombre = nombre;
        this.nivelAtaque = nivelAtaque;
        this.nivelDefensa = nivelDefensa;
        this.nivelVida = nivelVida;
        this.vidaActual = nivelVida;
        this.velocidad = 0;
        this.actitud = "defensiva";
        this.vive = true;
        this.protegido = false;
        totalCreados++;
        this.numeroCreacion = totalCreados;
    }

    public static int aleatorio(int minimo, int maximo) {
        return random.nextInt(maximo - minimo + 1) + minimo;
    }

    public void atacar() {
        if (vive) {
            actitud = "ofensiva";
            avanzar();
        }
    }

    public void defender() {
        if (vive) {
            velocidad = 0;
            actitud = "defensiva";
            protegido = true;
        }
    }

    public void avanzar() {
        if (vive) velocidad++;
    }

    public void retroceder() {
        if (vive) {
            if (velocidad > 0) {
                velocidad = 0;
                actitud = "defensiva";
            } else {
                velocidad--;
            }
        }
    }

    public void serAtacado(int dano) {
        if (vive && dano > 0) {
            if (protegido) {
                dano = Math.max(1, dano - 2);
                protegido = false;
            }
            vidaActual -= dano;
            if (vidaActual <= 0) {
                morir();
            }
        }
    }

    public void huir() {
        if (vive) {
            velocidad += 2;
            actitud = "fuga";
        }
    }

    public void morir() {
        vidaActual = 0;
        vive = false;
    }

    public void aumentarVida(int cantidad) {
        if (cantidad > 0 && vive) {
            nivelVida += cantidad;
            vidaActual += cantidad;
        }
    }

    public void aumentarVidaActual(int cantidad) {
        if (cantidad > 0 && vive) {
            vidaActual += cantidad;
        }
    }

    public void aumentarNivelDefensa(int cantidad) {
        if (cantidad > 0 && vive) nivelDefensa += cantidad;
    }

    public abstract void accionEspecial();

    public String getSigla() {
        return "S";
    }

    public String getNombre() { return nombre; }
    public int getNivelAtaque() { return nivelAtaque; }
    public int getNivelDefensa() { return nivelDefensa; }
    public int getNivelVida() { return nivelVida; }
    public int getVidaActual() { return vidaActual; }
    public int getVelocidad() { return velocidad; }
    public String getActitud() { return actitud; }
    public boolean getVive() { return vive; }
    public boolean getProtegido() { return protegido; }
    public int getNumeroCreacion() { return numeroCreacion; }

    public void setProtegido(boolean protegido) {
        this.protegido = protegido;
    }

    public void setVidaActual(int vida) {
        vidaActual = Math.max(0, vida);
        if (vidaActual == 0) {
            morir();
        } else {
            vive = true;
        }
    }

    public static int getTotalCreados() {
        return totalCreados;
    }

    @Override
    public String toString() {
        return "N.º creacion: " + numeroCreacion
                + ", Nombre: " + nombre
                + ", Ataque: " + nivelAtaque
                + ", Defensa: " + nivelDefensa
                + ", Nivel de vida: " + nivelVida
                + ", Vida actual: " + vidaActual
                + ", Velocidad: " + velocidad
                + ", Actitud: " + actitud
                + ", Vive: " + vive;
    }
}
