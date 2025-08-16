public class Libro {
    private String titulo;
    private String autor; // nombre del autor
    private String idioma; // ISO 2 letras sugerido
    private int anio; // 0 si desconocido

    public Libro() {}

    public Libro(String titulo, String autor, String idioma, int anio) {
        this.titulo = titulo;
        this.autor = autor;
        this.idioma = idioma;
        this.anio = anio;
    }

    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getIdioma() { return idioma; }
    public int getAnio() { return anio; }

    @Override
    public String toString() {
        String a = anio == 0 ? "s/f" : String.valueOf(anio);
        return "\"" + titulo + "\" - " + autor + " [" + idioma + "] (" + a + ")";
    }
}