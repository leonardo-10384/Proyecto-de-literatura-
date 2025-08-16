public class Autor {
    private String nombre;
    private int nacimiento; // 0 si desconocido
    private int muerte;     // 0 si sigue vivo/desconocido

    public Autor() {}

    public Autor(String nombre, int nacimiento, int muerte) {
        this.nombre = nombre;
        this.nacimiento = nacimiento;
        this.muerte = muerte;
    }

    public String getNombre() { return nombre; }
    public int getNacimiento() { return nacimiento; }
    public int getMuerte() { return muerte; }

    @Override
    public String toString() {
        String vida = (nacimiento == 0 ? "?" : String.valueOf(nacimiento)) + " - " + (muerte == 0 ? "..." : String.valueOf(muerte));
        return nombre + " (" + vida + ")";
    }
}