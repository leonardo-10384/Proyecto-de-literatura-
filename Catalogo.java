import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class Catalogo {
    private final String rutaJson;
    private final Map<String, Autor> autores = new LinkedHashMap<>();
    private final List<Libro> libros = new ArrayList<>();

    public Catalogo(String rutaJson) {
        this.rutaJson = rutaJson;
    }

    // ======= Operaciones de UI =======
    public void buscarLibroPorTitulo(String query) {
        String q = query.toLowerCase();
        List<Libro> res = libros.stream()
                .filter(l -> l.getTitulo().toLowerCase().contains(q))
                .collect(Collectors.toList());
        if (res.isEmpty()) {
            System.out.println("No se encontraron libros con \"" + query + "\".");
        } else {
            res.forEach(l -> System.out.println(" - " + l));
        }
    }

    public void listarLibros() {
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
            return;
        }
        int i = 1;
        for (Libro l : libros) {
            System.out.println((i++) + ") " + l);
        }
    }

    public void listarAutores() {
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
            return;
        }
        int i = 1;
        for (Autor a : autores.values()) {
            System.out.println((i++) + ") " + a);
        }
    }

    public void listarAutoresVivosEn(int anio) {
        List<Autor> vivos = autores.values().stream()
                .filter(a -> (a.getNacimiento() == 0 || a.getNacimiento() <= anio) &&
                             (a.getMuerte() == 0 || a.getMuerte() >= anio))
                .collect(Collectors.toList());
        if (vivos.isEmpty()) {
            System.out.println("No se encontraron autores vivos en " + anio + ".");
        } else {
            vivos.forEach(a -> System.out.println(" - " + a));
        }
    }

    public void listarLibrosPorIdioma(String idioma) {
        List<Libro> res = libros.stream()
                .filter(l -> l.getIdioma() != null && l.getIdioma().equalsIgnoreCase(idioma))
                .collect(Collectors.toList());
        if (res.isEmpty()) {
            System.out.println("No hay libros en idioma \"" + idioma + "\".");
        } else {
            res.forEach(l -> System.out.println(" - " + l));
        }
    }

    // ======= Persistencia JSON mínima (sin librerías externas) =======
    public void cargar() {
        Path p = Paths.get(rutaJson);
        if (!Files.exists(p)) {
            // crea datos de ejemplo
            Autor a1 = new Autor("Gabriel García Márquez", 1927, 2014);
            Autor a2 = new Autor("Julio Verne", 1828, 1905);
            Autor a3 = new Autor("Isabel Allende", 1942, 0);
            autores.put(a1.getNombre(), a1);
            autores.put(a2.getNombre(), a2);
            autores.put(a3.getNombre(), a3);

            libros.add(new Libro("Cien años de soledad", a1.getNombre(), "es", 1967));
            libros.add(new Libro("El amor en los tiempos del cólera", a1.getNombre(), "es", 1985));
            libros.add(new Libro("La ciudad de las bestias", a3.getNombre(), "es", 2002));
            libros.add(new Libro("Viaje al centro de la Tierra", a2.getNombre(), "fr", 1864));
            guardar();
            return;
        }
        try {
            String json = Files.readString(p, StandardCharsets.UTF_8).trim();
            parsearJson(json);
        } catch (Exception e) {
            System.out.println("Error leyendo JSON. Se iniciará un catálogo vacío.");
            e.printStackTrace();
        }
    }

    public void guardar() {
        try {
            String json = aJson();
            Path p = Paths.get(rutaJson);
            Files.createDirectories(p.getParent());
            Files.writeString(p, json, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception e) {
            System.out.println("Error guardando JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // JSON MUY SIMPLE para este dominio (no usar en producción)
    private String aJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        // autores
        sb.append("  \"autores\": [\n");
        int i = 0;
        for (Autor a : autores.values()) {
            if (i++ > 0) sb.append(",\n");
            sb.append("    {");
            sb.append("\"nombre\":\"").append(escape(a.getNombre())).append("\",");
            sb.append("\"nacimiento\":").append(a.getNacimiento()).append(",");
            sb.append("\"muerte\":").append(a.getMuerte());
            sb.append("}");
        }
        sb.append("\n  ],\n");

        // libros
        sb.append("  \"libros\": [\n");
        i = 0;
        for (Libro l : libros) {
            if (i++ > 0) sb.append(",\n");
            sb.append("    {");
            sb.append("\"titulo\":\"").append(escape(l.getTitulo())).append("\",");
            sb.append("\"autor\":\"").append(escape(l.getAutor())).append("\",");
            sb.append("\"idioma\":\"").append(escape(l.getIdioma())).append("\",");
            sb.append("\"anio\":").append(l.getAnio());
            sb.append("}");
        }
        sb.append("\n  ]\n");
        sb.append("}\n");
        return sb.toString();
    }

    private void parsearJson(String json) {
        autores.clear();
        libros.clear();
        // parsing súper básico para el formato anterior
        // extrae bloques de autores
        int idxAutores = json.indexOf("\"autores\"");
        int idxLibros = json.indexOf("\"libros\"");
        if (idxAutores >= 0) {
            int start = json.indexOf('[', idxAutores);
            int end = json.indexOf(']', start);
            if (start > 0 && end > start) {
                String arr = json.substring(start + 1, end).trim();
                if (!arr.isEmpty()) {
                    String[] objs = splitObjects(arr);
                    for (String o : objs) {
                        String nombre = extractString(o, "nombre");
                        int nac = extractInt(o, "nacimiento");
                        int muer = extractInt(o, "muerte");
                        if (nombre != null) {
                            autores.put(nombre, new Autor(nombre, nac, muer));
                        }
                    }
                }
            }
        }
        if (idxLibros >= 0) {
            int start = json.indexOf('[', idxLibros);
            int end = json.indexOf(']', start);
            if (start > 0 && end > start) {
                String arr = json.substring(start + 1, end).trim();
                if (!arr.isEmpty()) {
                    String[] objs = splitObjects(arr);
                    for (String o : objs) {
                        String titulo = extractString(o, "titulo");
                        String autor = extractString(o, "autor");
                        String idioma = extractString(o, "idioma");
                        int anio = extractInt(o, "anio");
                        if (titulo != null && autor != null) {
                            libros.add(new Libro(titulo, autor, idioma == null ? "" : idioma, anio));
                        }
                    }
                }
            }
        }
    }

    private static String[] splitObjects(String arr) {
        // divide por objetos { ... } respetando anidación
        List<String> list = new ArrayList<>();
        int level = 0;
        int start = -1;
        for (int i = 0; i < arr.length(); i++) {
            char c = arr.charAt(i);
            if (c == '{') {
                if (level == 0) start = i;
                level++;
            } else if (c == '}') {
                level--;
                if (level == 0 && start >= 0) {
                    list.add(arr.substring(start, i + 1).trim());
                    start = -1;
                }
            }
        }
        return list.toArray(new String[0]);
    }

    private static String extractString(String obj, String key) {
        String pattern = "\"" + key + "\":\"";
        int i = obj.indexOf(pattern);
        if (i < 0) return null;
        int start = i + pattern.length();
        int end = obj.indexOf('"', start);
        if (end < 0) return null;
        return unescape(obj.substring(start, end));
    }

    private static int extractInt(String obj, String key) {
        String pattern = "\"" + key + "\":";
        int i = obj.indexOf(pattern);
        if (i < 0) return 0;
        int start = i + pattern.length();
        int j = start;
        while (j < obj.length() && "-0123456789".indexOf(obj.charAt(j)) >= 0) j++;
        try { return Integer.parseInt(obj.substring(start, j)); } catch (Exception e) { return 0; }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescape(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}