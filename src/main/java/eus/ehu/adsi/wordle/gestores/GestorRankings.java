package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import eus.ehu.adsi.wordle.sqlite.BaseDatos;

public class GestorRankings {

    public GestorRankings() {
    }

    public Object obtenerRankingGlobal(String orden) {
        return consultarRanking(null, orden);
    }

    public Object obtenerRankingPorModo(String tipoModo, String orden) {
        return consultarRanking(tipoModo, orden);
    }

    private List<Map<String, Object>> consultarRanking(String tipoModo, String orden) {
        // Solo cuentan las partidas terminadas; las que siguen en curso (ganada IS NULL) no entran.
        StringBuilder sql = new StringBuilder("""
                SELECT u.id, u.nombreusuario,
                       COUNT(p.FechaHora) AS jugadas,
                       COALESCE(SUM(p.ganada), 0) AS ganadas,
                       COALESCE(SUM(CASE
                           WHEN p.ganada = 1
                                AND p.resumenIntentos IS NOT NULL
                                AND TRIM(p.resumenIntentos) <> ''
                           THEN LENGTH(TRIM(p.resumenIntentos))
                                - LENGTH(REPLACE(TRIM(p.resumenIntentos), ',', '')) + 1
                           ELSE 0
                       END), 0) AS intentosGanados,
                       COALESCE(SUM(CASE
                           WHEN p.ganada = 1
                                AND p.resumenIntentos IS NOT NULL
                                AND TRIM(p.resumenIntentos) <> ''
                                AND (LENGTH(TRIM(p.resumenIntentos))
                                     - LENGTH(REPLACE(TRIM(p.resumenIntentos), ',', '')) + 1) = 1
                           THEN 1
                           ELSE 0
                       END), 0) AS aciertosPrimera,
                       AVG(CASE
                           WHEN p.ganada = 1 AND p.tiempoEmpleado IS NOT NULL
                           THEN p.tiempoEmpleado
                       END) AS tiempoMedio,
                       MIN(CASE
                           WHEN p.ganada = 1 AND p.tiempoEmpleado IS NOT NULL
                           THEN p.tiempoEmpleado
                       END) AS mejorTiempo,
                       COALESCE(MAX(CASE
                           WHEN p.tipo = 'Infinito' THEN p.rachaFinal
                       END), 0) AS mejorRacha,
                       COALESCE(SUM(CASE
                           WHEN p.tipo = 'Infinito' THEN p.rachaFinal
                           ELSE 0
                       END), 0) AS palabrasAcertadas,
                       AVG(CASE
                           WHEN p.tipo = 'Infinito' THEN p.promedioIntentos
                       END) AS mediaInfinito
                FROM Usuario u
                JOIN Partida p ON p.id = u.id
                WHERE u.activo = 1
                  AND p.ganada IS NOT NULL
                """);
        if (tipoModo != null) {
            sql.append(" AND p.tipo = ?");
        }
        sql.append(" GROUP BY u.id, u.nombreusuario");

        List<Map<String, Object>> filas = new ArrayList<>();
        try (Connection con = BaseDatos.conectar()) {
            Map<Integer, int[]> rachas = calcularRachas(con, null, tipoModo);
            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                if (tipoModo != null) {
                    ps.setString(1, tipoModo);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int idUsuario = rs.getInt("id");
                        int jugadas = rs.getInt("jugadas");
                        int ganadas = rs.getInt("ganadas");
                        int intentosGanados = rs.getInt("intentosGanados");
                        double porcentaje = jugadas == 0 ? 0.0 : (ganadas * 100.0) / jugadas;
                        Double mediaIntentos = ganadas == 0
                                ? null
                                : Math.round((intentosGanados * 100.0) / ganadas) / 100.0;
                        if ("Infinito".equalsIgnoreCase(tipoModo)) {
                            Object mediaInfinito = rs.getObject("mediaInfinito");
                            mediaIntentos = mediaInfinito == null
                                    ? null
                                    : Math.round(((Number) mediaInfinito).doubleValue() * 100.0) / 100.0;
                        }
                        int rachaMaxima = rachas.getOrDefault(idUsuario, new int[] { 0, 0 })[1];
                        Object tiempoMedio = rs.getObject("tiempoMedio");
                        Object mejorTiempo = rs.getObject("mejorTiempo");

                        Map<String, Object> fila = new LinkedHashMap<>();
                        fila.put("idUsuario", idUsuario);
                        fila.put("nombreUsuario", rs.getString("nombreusuario"));
                        fila.put("porcentajeVictorias", porcentaje);
                        fila.put("rachaMaxima", rachaMaxima);
                        fila.put("mediaIntentos", mediaIntentos);
                        fila.put("victorias", ganadas);
                        fila.put("partidasJugadas", jugadas);
                        fila.put("aciertosPrimera", rs.getInt("aciertosPrimera"));
                        fila.put("tiempoMedio", tiempoMedio == null
                                ? null
                                : ((Number) tiempoMedio).doubleValue());
                        fila.put("mejorTiempo", mejorTiempo == null
                                ? null
                                : ((Number) mejorTiempo).intValue());
                        fila.put("mejorRacha", rs.getInt("mejorRacha"));
                        fila.put("palabrasAcertadas", rs.getInt("palabrasAcertadas"));
                        filas.add(fila);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo obtener el ranking", e);
        }

        ordenarRanking(filas, orden);
        return filas;
    }

    // Calcula la racha actual y máxima de cada usuario a partir del historial de partidas.
    // Si tipoModo es null se tienen en cuenta todos los modos; si no, solo ese modo.
    // El array devuelto es {rachaActual, rachaMaxima}.
    private Map<Integer, int[]> calcularRachas(Connection con, Integer idUsuario, String tipoModo)
            throws SQLException {
        // Las partidas en curso no cuentan ni cortan la racha.
        StringBuilder sql = new StringBuilder("""
                SELECT p.id, p.ganada
                FROM Partida p
                JOIN Usuario u ON u.id = p.id AND u.activo = 1
                WHERE p.ganada IS NOT NULL
                """);
        if (idUsuario != null) {
            sql.append(" AND p.id = ?");
        }
        if (tipoModo != null) {
            sql.append(" AND p.tipo = ?");
        }
        sql.append(" ORDER BY p.id, p.FechaHora, p.idPartida, p.tipo, p.texto");

        Map<Integer, Integer> actuales = new HashMap<>();
        Map<Integer, Integer> maximas = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int indice = 1;
            if (idUsuario != null) {
                ps.setInt(indice++, idUsuario);
            }
            if (tipoModo != null) {
                ps.setString(indice, tipoModo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    int actual = actuales.getOrDefault(id, 0);
                    if (rs.getInt("ganada") == 1) {
                        actual++;
                        actuales.put(id, actual);
                        maximas.merge(id, actual, Math::max);
                    } else {
                        actuales.put(id, 0);
                        maximas.putIfAbsent(id, 0);
                    }
                }
            }
        }

        Map<Integer, int[]> resultado = new HashMap<>();
        for (int id : maximas.keySet()) {
            resultado.put(id, new int[] { actuales.getOrDefault(id, 0), maximas.get(id) });
        }
        return resultado;
    }

    private void ordenarRanking(List<Map<String, Object>> filas, String orden) {
        Comparator<Map<String, Object>> porPorcentaje = (a, b) -> Double.compare(
                ((Number) b.get("porcentajeVictorias")).doubleValue(),
                ((Number) a.get("porcentajeVictorias")).doubleValue());
        Comparator<Map<String, Object>> porRacha = (a, b) -> Integer.compare(
                ((Number) b.get("rachaMaxima")).intValue(),
                ((Number) a.get("rachaMaxima")).intValue());
        Comparator<Map<String, Object>> porVictorias = (a, b) -> Integer.compare(
                ((Number) b.get("victorias")).intValue(),
                ((Number) a.get("victorias")).intValue());
        Comparator<Map<String, Object>> porNombre = Comparator.comparing(
                f -> f.get("nombreUsuario").toString(), String.CASE_INSENSITIVE_ORDER);
        Comparator<Map<String, Object>> porMejorRacha = (a, b) -> Integer.compare(
                ((Number) b.get("mejorRacha")).intValue(),
                ((Number) a.get("mejorRacha")).intValue());
        Comparator<Map<String, Object>> porPalabras = (a, b) -> Integer.compare(
                ((Number) b.get("palabrasAcertadas")).intValue(),
                ((Number) a.get("palabrasAcertadas")).intValue());
        Comparator<Map<String, Object>> porPartidas = (a, b) -> Integer.compare(
                ((Number) b.get("partidasJugadas")).intValue(),
                ((Number) a.get("partidasJugadas")).intValue());
        Comparator<Map<String, Object>> porAciertos = (a, b) -> Integer.compare(
                ((Number) b.get("aciertosPrimera")).intValue(),
                ((Number) a.get("aciertosPrimera")).intValue());
        Comparator<Map<String, Object>> porTiempoMedio = Comparator.comparing(
                f -> (Double) f.get("tiempoMedio"),
                Comparator.nullsLast(Comparator.naturalOrder()));
        Comparator<Map<String, Object>> porMejorTiempo = Comparator.comparing(
                f -> (Integer) f.get("mejorTiempo"),
                Comparator.nullsLast(Comparator.naturalOrder()));

        // TODO: revisar el contrato de "orden": ahora se pasa el texto visible del desplegable y se
        // interpreta por subcadenas; el documento propone claves cerradas y lista blanca para ORDER BY.
        String criterio = orden == null ? "" : orden.toLowerCase(Locale.ROOT);
        if (criterio.contains("mejor racha")) {
            filas.sort(porMejorRacha.thenComparing(porPorcentaje).thenComparing(porNombre));
        } else if (criterio.contains("palabra")) {
            filas.sort(porPalabras.thenComparing(porPorcentaje).thenComparing(porNombre));
        } else if (criterio.contains("mejor tiempo")) {
            filas.sort(porMejorTiempo.thenComparing(porPorcentaje).thenComparing(porNombre));
        } else if (criterio.contains("tiempo")) {
            filas.sort(porTiempoMedio.thenComparing(porPorcentaje).thenComparing(porNombre));
        } else if (criterio.contains("acierto")) {
            filas.sort(porAciertos.thenComparing(porPorcentaje).thenComparing(porNombre));
        } else if (criterio.contains("partida")) {
            filas.sort(porPartidas.thenComparing(porPorcentaje).thenComparing(porNombre));
        } else if (criterio.contains("racha")) {
            filas.sort(porRacha.thenComparing(porPorcentaje).thenComparing(porNombre));
        } else if (criterio.contains("media") || criterio.contains("intento")) {
            Comparator<Map<String, Object>> porMedia = Comparator.comparing(
                    f -> (Double) f.get("mediaIntentos"),
                    Comparator.nullsLast(Comparator.naturalOrder()));
            filas.sort(porMedia.thenComparing(porPorcentaje).thenComparing(porNombre));
        } else if (criterio.contains("total")) {
            filas.sort(porVictorias.thenComparing(porPorcentaje).thenComparing(porRacha)
                    .thenComparing(porNombre));
        } else {
            filas.sort(porPorcentaje.thenComparing(porRacha).thenComparing(porNombre));
        }
    }

    public Object obtenerEstadisticasDetalladas(int idUsuario, String tipoModo) {
        String sqlUsuario = """
                SELECT id, nombreusuario
                FROM Usuario
                WHERE id = ? AND activo = 1
                """;
        boolean global = tipoModo == null || tipoModo.isBlank() || "global".equalsIgnoreCase(tipoModo);

        try (Connection con = BaseDatos.conectar();
                PreparedStatement psUsuario = con.prepareStatement(sqlUsuario)) {
            psUsuario.setInt(1, idUsuario);
            String nombreUsuario;
            try (ResultSet rs = psUsuario.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                nombreUsuario = rs.getString("nombreusuario");
            }

            Map<Integer, int[]> rachas = calcularRachas(con, idUsuario, global ? null : tipoModo);
            int[] rachasUsuario = rachas.getOrDefault(idUsuario, new int[] { 0, 0 });
            int rachaActual = rachasUsuario[0];
            int rachaMaxima = rachasUsuario[1];

            // Solo cuentan las partidas terminadas; las que siguen en curso (ganada IS NULL) no entran.
            StringBuilder sqlPartidas = new StringBuilder("""
                    SELECT COUNT(*) AS jugadas,
                           COALESCE(SUM(p.ganada), 0) AS ganadas,
                           COALESCE(SUM(CASE
                               WHEN p.ganada = 1
                                    AND p.resumenIntentos IS NOT NULL
                                    AND TRIM(p.resumenIntentos) <> ''
                               THEN LENGTH(TRIM(p.resumenIntentos))
                                    - LENGTH(REPLACE(TRIM(p.resumenIntentos), ',', '')) + 1
                               ELSE 0
                           END), 0) AS intentosGanados,
                           COALESCE(SUM(CASE
                               WHEN p.ganada = 1
                                    AND p.resumenIntentos IS NOT NULL
                                    AND TRIM(p.resumenIntentos) <> ''
                                    AND (LENGTH(TRIM(p.resumenIntentos))
                                         - LENGTH(REPLACE(TRIM(p.resumenIntentos), ',', '')) + 1) = 1
                               THEN 1
                               ELSE 0
                           END), 0) AS aciertosPrimera,
                           AVG(CASE
                               WHEN p.ganada = 1 AND p.tiempoEmpleado IS NOT NULL
                               THEN p.tiempoEmpleado
                           END) AS tiempoMedio,
                           MIN(CASE
                               WHEN p.ganada = 1 AND p.tiempoEmpleado IS NOT NULL
                               THEN p.tiempoEmpleado
                           END) AS mejorTiempo,
                           COALESCE(MAX(CASE
                               WHEN p.tipo = 'Infinito' THEN p.rachaFinal
                           END), 0) AS mejorRacha,
                           COALESCE(SUM(CASE
                               WHEN p.tipo = 'Infinito' THEN p.rachaFinal
                               ELSE 0
                           END), 0) AS palabrasAcertadas,
                           AVG(CASE
                               WHEN p.tipo = 'Infinito' THEN p.promedioIntentos
                           END) AS mediaInfinito
                    FROM Partida p
                    WHERE p.id = ?
                      AND p.ganada IS NOT NULL
                    """);
            if (!global) {
                sqlPartidas.append(" AND p.tipo = ?");
            }

            try (PreparedStatement psPartidas = con.prepareStatement(sqlPartidas.toString())) {
                psPartidas.setInt(1, idUsuario);
                if (!global) {
                    psPartidas.setString(2, tipoModo);
                }
                try (ResultSet rs = psPartidas.executeQuery()) {
                    int jugadas = rs.getInt("jugadas");
                    int ganadas = rs.getInt("ganadas");
                    int intentosGanados = rs.getInt("intentosGanados");
                    double porcentaje = jugadas == 0 ? 0.0 : (ganadas * 100.0) / jugadas;
                    Double mediaIntentos = ganadas == 0
                            ? null
                            : Math.round((intentosGanados * 100.0) / ganadas) / 100.0;
                    if (!global && "Infinito".equalsIgnoreCase(tipoModo)) {
                        Object mediaInfinito = rs.getObject("mediaInfinito");
                        mediaIntentos = mediaInfinito == null
                                ? null
                                : Math.round(((Number) mediaInfinito).doubleValue() * 100.0) / 100.0;
                    }
                    Object tiempoMedio = rs.getObject("tiempoMedio");
                    Object mejorTiempo = rs.getObject("mejorTiempo");

                    Map<String, Object> datos = new LinkedHashMap<>();
                    datos.put("idUsuario", idUsuario);
                    datos.put("nombreUsuario", nombreUsuario);
                    datos.put("partidasJugadas", jugadas);
                    datos.put("victorias", ganadas);
                    datos.put("porcentajeVictorias", porcentaje);
                    datos.put("rachaActual", rachaActual);
                    datos.put("rachaMaxima", rachaMaxima);
                    datos.put("mediaIntentos", mediaIntentos);
                    datos.put("aciertosPrimera", rs.getInt("aciertosPrimera"));
                    datos.put("tiempoMedio", tiempoMedio == null
                            ? null
                            : ((Number) tiempoMedio).doubleValue());
                    datos.put("mejorTiempo", mejorTiempo == null
                            ? null
                            : ((Number) mejorTiempo).intValue());
                    datos.put("mejorRacha", rs.getInt("mejorRacha"));
                    datos.put("palabrasAcertadas", rs.getInt("palabrasAcertadas"));
                    return datos;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron obtener las estadísticas detalladas", e);
        }
    }
}
