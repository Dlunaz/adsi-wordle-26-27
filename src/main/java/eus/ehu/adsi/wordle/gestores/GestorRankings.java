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
        String sql = """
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
                GROUP BY u.id, u.nombreusuario, u.rachaMax
                """;

        List<Map<String, Object>> filas = new ArrayList<>();
        try (Connection con = BaseDatos.conectar();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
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
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo obtener el ranking global", e);
        }

        Comparator<Map<String, Object>> porPorcentaje = (a, b) -> Double.compare(
                ((Number) b.get("porcentajeVictorias")).doubleValue(),
                ((Number) a.get("porcentajeVictorias")).doubleValue());
        Comparator<Map<String, Object>> porRacha = (a, b) -> Integer.compare(
                ((Number) b.get("rachaMaxima")).intValue(),
                ((Number) a.get("rachaMaxima")).intValue());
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
        } else {
            filas.sort(porPorcentaje.thenComparing(porRacha).thenComparing(porNombre));
        }

        return filas;
    }

    public Object obtenerRankingPorModo(String tipoModo, String orden) {
        return null;
    }

    public Object obtenerEstadisticasDetalladas(int idUsuario, String tipoModo) {
        return null;
    }
}
