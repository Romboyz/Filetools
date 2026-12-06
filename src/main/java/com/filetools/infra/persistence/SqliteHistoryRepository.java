package com.filetools.infra.persistence;

import com.filetools.domain.model.EntreeHistorique;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteHistoryRepository implements HistoryRepository {

    private final DatabaseManager db;

    public SqliteHistoryRepository(DatabaseManager db) {
        this.db = db;
    }

    @Override
    public long save(EntreeHistorique entree) {
        String sql = "INSERT INTO history(date, heure, type_operation, statut, details) VALUES (?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, HistoryMapper.formatDate(entree.getDate()));
            ps.setString(2, entree.getHeure());
            ps.setString(3, entree.getTypeOperation());
            ps.setString(4, entree.getStatut());
            ps.setString(5, entree.getDetails());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    entree.setId(id);
                    return id;
                }
            }
            return -1;
        } catch (SQLException e) {
            throw new RuntimeException("Échec de l'insertion dans l'historique", e);
        }
    }

    @Override
    public Optional<EntreeHistorique> findById(long id) {
        String sql = "SELECT * FROM history WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(HistoryMapper.toDomain(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Échec de la lecture de l'historique", e);
        }
    }

    @Override
    public List<EntreeHistorique> findLatest(int limite) {
        String sql = "SELECT * FROM history ORDER BY id DESC LIMIT ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                List<EntreeHistorique> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(HistoryMapper.toDomain(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Échec de la lecture de l'historique", e);
        }
    }

    @Override
    public List<EntreeHistorique> search(String typeOperation, String statut) {
        StringBuilder sql = new StringBuilder("SELECT * FROM history WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (typeOperation != null && !typeOperation.isBlank()) {
            sql.append(" AND type_operation = ?");
            params.add(typeOperation);
        }
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND statut = ?");
            params.add(statut);
        }
        sql.append(" ORDER BY id DESC");
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<EntreeHistorique> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(HistoryMapper.toDomain(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Échec de la recherche dans l'historique", e);
        }
    }

    @Override
    public boolean deleteById(long id) {
        String sql = "DELETE FROM history WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Échec de la suppression", e);
        }
    }

    @Override
    public int deleteAll() {
        String sql = "DELETE FROM history";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Échec de l'effacement de l'historique", e);
        }
    }
}
