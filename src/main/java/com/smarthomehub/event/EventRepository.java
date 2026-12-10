package com.smarthomehub.event;

import com.smarthomehub.event.model.Event;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class EventRepository {

    private final JdbcClient jdbcClient;

    public EventRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // FIND ALL EVENTS
    public List<Event> findAll() {
        return findAll(null, null);
    }

    // FIND EVENTS WITH FILTERS
    public List<Event> findAll(Long did, String category) {

        String sql = """
                SELECT
                    e.eid,
                    e.did,
                    e.timestamp,
                    e.description,
                    d.devname,
                    d.category
                FROM event e
                JOIN device d ON e.did = d.did
                WHERE (:did IS NULL OR e.did = :did)
                  AND (:category IS NULL OR d.category = :category)
                ORDER BY e.timestamp DESC, e.did, e.eid
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("category", normalize(category))
                .query((rs, rowNum) -> mapEvent(rs))
                .list();
    }

    // FIND EVENTS BY DEVICE
    public List<Event> findByDeviceId(Long did) {
        return findAll(did, null);
    }

    // MAP SQL RESULT TO EVENT MODEL
    private Event mapEvent(ResultSet rs) throws SQLException {

        Event event = new Event();

        event.setEid(rs.getLong("eid"));
        event.setDid(rs.getLong("did"));

        event.setTimestamp(
                rs.getObject("timestamp", LocalDateTime.class)
        );

        event.setDescription(rs.getString("description"));
        event.setDevname(rs.getString("devname"));
        event.setCategory(rs.getString("category"));

        return event;
    }

    // NORMALIZE OPTIONAL FILTERS
    private String normalize(String value) {

        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}