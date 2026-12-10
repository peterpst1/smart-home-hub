package com.smarthomehub.dashboard;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class DashboardRepository {

    private final JdbcClient jdbcClient;

    public DashboardRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Map<String, Object> getStatistics() {

        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM customer) AS customers,
                    (SELECT COUNT(*) FROM hub) AS hubs,
                    (SELECT COUNT(*) FROM device) AS devices,
                    (SELECT COUNT(*) FROM rule) AS rules,
                    (SELECT COUNT(*) FROM reading) AS readings,
                    (SELECT COUNT(*) FROM event) AS events,
                    (SELECT COUNT(*) FROM device
                        WHERE status = 'ONLINE') AS onlineDevices,
                    (SELECT COUNT(*) FROM device
                        WHERE status = 'OFFLINE') AS offlineDevices
                """;

        return jdbcClient.sql(sql)
                .query()
                .singleRow();
    }

    public List<Map<String, Object>> getDeviceCategories() {

        String sql = """
                SELECT
                    category,
                    COUNT(*) AS total
                FROM device
                GROUP BY category
                ORDER BY category
                """;

        return jdbcClient.sql(sql)
                .query()
                .listOfRows();
    }

    public List<Map<String, Object>> getRecentEvents() {

        String sql = """
                SELECT
                    e.eid,
                    d.devname,
                    d.category,
                    e.description,
                    DATE_FORMAT(
                        e.timestamp,
                        '%Y-%m-%d %H:%i:%s'
                    ) AS event_time
                FROM event e
                JOIN device d ON e.did = d.did
                ORDER BY e.timestamp DESC, e.did, e.eid
                LIMIT 10
                """;

        return jdbcClient.sql(sql)
                .query()
                .listOfRows();
    }
}