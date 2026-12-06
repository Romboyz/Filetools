package com.filetools.infra.persistence;

import com.filetools.domain.model.EntreeHistorique;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * Conversion entre EntreeHistorique et ligne SQL (technique).
 * Stocke la date au format ISO (yyyy-MM-dd).
 */
final class HistoryMapper {

    private static final SimpleDateFormat ISO_DAY = new SimpleDateFormat("yyyy-MM-dd");

    private HistoryMapper() {
    }

    static EntreeHistorique toDomain(ResultSet rs) throws SQLException {
        EntreeHistorique e = new EntreeHistorique();
        e.setId(rs.getLong("id"));
        String dateStr = rs.getString("date");
        try {
            e.setDate(dateStr == null ? null : ISO_DAY.parse(dateStr));
        } catch (ParseException ex) {
            throw new SQLException("Date invalide en base : " + dateStr, ex);
        }
        e.setHeure(rs.getString("heure"));
        e.setTypeOperation(rs.getString("type_operation"));
        e.setStatut(rs.getString("statut"));
        e.setDetails(rs.getString("details"));
        return e;
    }

    static String formatDate(java.util.Date date) {
        return date == null ? null : ISO_DAY.format(date);
    }
}
