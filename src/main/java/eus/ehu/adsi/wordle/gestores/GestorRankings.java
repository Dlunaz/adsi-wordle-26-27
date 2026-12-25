package eus.ehu.adsi.wordle.gestores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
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
        StringBuilder sql = new StringBuilder("""
                SELECT u.id, u.nombreusuario, u.rachaMax,
                       COUNT(p.FechaHora) AS jugadas,
                       COALESCE(SUM(p.ganada), 0) AS ganadas,
                       COALESCE(SUM(CASE
                           WHEN p.ganada = 1
                                AND p.resumenIntentos IS NOT NULL
                                AND TRIM(p.resumenIntentos) <> ''
                           THEN LENGTH(TRIM(p.resumenIntentos))
                                - LENGTH(REPLACE(TRIM(p.resumenIntentos), ',', '')) + 1
                           ELSE 0
                       END), 0) AS intentosGanados
                FROM Usuario u
                JOIN Partida p ON p.id = u.id
                WHERE u.activo = 1
                """);
        if (tipoModo != null) {
            sql.append(" AND p.tipo = ?");
        }
        sql.append(" GROUP BY u.id, u.nombreusuario, u.rachaMax");

        List<Map<String, Object>> filas = new ArrayList<>();
        try (Connection con = BaseDatos.conectar();
                PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (tipoModo != null) {
                ps.setString(1, tipoModo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int jugadas = rs.getInt("jugadas");
                    int ganadas = rs.getInt("ganadas");
                    int intentosGanados = rs.getInt("intentosGanados");
                    double porcentaje = jugadas == 0 ? 0.0 : (ganadas * 100.0) / jugadas;
                    Double mediaIntentos = ganadas == 0
                            ? null
                            : Math.round((intentosGanados * 100.0) / ganadas) / 100.0;

                    Map<String, Object> fila = new LinkedHashMap<>();
                    fila.put("idUsuario", rs.getInt("id"));
                    fila.put("nombreUsuario", rs.getString("nombreusuario"));
                    fila.put("porcentajeVictorias", porcentaje);
                    fila.put("rachaMaxima", rs.getInt("rachaMax"));
                    fila.put("mediaIntentos", mediaIntentos);
                    fila.put("victorias", ganadas);
                    fila.put("partidasJugadas", jugadas);
                    filas.add(fila);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo obtener el ranking", e);
        }

        ordenarRanking(filas, orden);
        return filas;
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

        String criterio = orden == null ? "" : orden.toLowerCase(Locale.ROOT);
        if (criterio.contains("racha")) {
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
                SELECT id, nombreusuario, rachaAct, rachaMax
                FROM Usuario
                WHERE id = ? AND activo = 1
                """;
        boolean global = tipoModo == null || tipoModo.isBlank() || "global".equalsIgnoreCase(tipoModo);

        try (Connection con = BaseDatos.conectar();
                PreparedStatement psUsuario = con.prepareStatement(sqlUsuario)) {
            psUsuario.setInt(1, idUsuario);
            String nombreUsuario;
            int rachaActual;
            int rachaMaxima;
            try (ResultSet rs = psUsuario.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                nombreUsuario = rs.getString("nombreusuario");
                rachaActual = rs.getInt("rachaAct");
                rachaMaxima = rs.getInt("rachaMax");
            }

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
                           END), 0) AS intentosGanados
                    FROM Partida p
                    WHERE p.id = ?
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

                    Map<String, Object> datos = new LinkedHashMap<>();
                    datos.put("idUsuario", idUsuario);
                    datos.put("nombreUsuario", nombreUsuario);
                    datos.put("partidasJugadas", jugadas);
                    datos.put("victorias", ganadas);
                    datos.put("porcentajeVictorias", porcentaje);
                    datos.put("rachaActual", rachaActual);
                    datos.put("rachaMaxima", rachaMaxima);
                    datos.put("mediaIntentos", mediaIntentos);
                    return datos;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron obtener las estadísticas detalladas", e);
        }
    }
}
