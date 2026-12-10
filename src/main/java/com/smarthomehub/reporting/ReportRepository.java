package com.smarthomehub.reporting;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ReportRepository {

    private final JdbcClient jdbcClient;

    public ReportRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // EVENTS PER DEVICE CATEGORY PER MONTH

    public List<Map<String, Object>> getMonthlyEventsByCategory() {

        String sql = """
                SELECT
                    DATE_FORMAT(e.timestamp, '%Y-%m') AS month,
                    d.category,
                    COUNT(*) AS event_count
                FROM event e
                JOIN device d ON e.did = d.did
                GROUP BY
                    DATE_FORMAT(e.timestamp, '%Y-%m'),
                    d.category
                ORDER BY month, d.category
                """;

        return jdbcClient.sql(sql)
                .query()
                .listOfRows();
    }

    // AVERAGE NUMBER OF READINGS PER DEVICE

    public Map<String, Object> getAverageReadingsPerDevice() {

        String sql = """
                SELECT
                    COUNT(*) AS total_devices,
                    COALESCE(SUM(reading_count), 0) AS total_readings,
                    COALESCE(ROUND(AVG(reading_count), 2), 0)
                        AS average_readings
                FROM (
                    SELECT
                        d.did,
                        COUNT(r.readid) AS reading_count
                    FROM device d
                    LEFT JOIN reading r ON d.did = r.did
                    GROUP BY d.did
                ) AS device_readings
                """;

        return jdbcClient.sql(sql)
                .query()
                .singleRow();
    }

    // TOP 10 DEVICES BY NUMBER OF EVENTS

    public List<Map<String, Object>> getTopDevicesByEvents() {

        String sql = """
                SELECT
                    d.did,
                    d.devname,
                    d.category,
                    COUNT(e.eid) AS event_count
                FROM device d
                LEFT JOIN event e ON d.did = e.did
                GROUP BY
                    d.did,
                    d.devname,
                    d.category
                ORDER BY event_count DESC, d.did
                LIMIT 10
                """;

        return jdbcClient.sql(sql)
                .query()
                .listOfRows();
    }

    // CUSTOMERS WITH HIGHEST MONTHLY COST

    public List<Map<String, Object>> getCustomersByMonthlyCost() {

        String sql = """
                SELECT
                    c.cid,
                    c.name,
                    COUNT(h.hid) AS hub_count,
                    COALESCE(SUM(p.cost), 0) AS monthly_cost
                FROM customer c
                LEFT JOIN hub h ON c.cid = h.cid
                LEFT JOIN plan p ON h.pid = p.pid
                GROUP BY c.cid, c.name
                ORDER BY monthly_cost DESC, c.cid
                """;

        return jdbcClient.sql(sql)
                .query()
                .listOfRows();
    }

    // NUMBER OF RULES PER CUSTOMER

    public List<Map<String, Object>> getRulesPerCustomer() {

        String sql = """
                SELECT
                    c.cid,
                    c.name,
                    COUNT(r.rid) AS rule_count
                FROM customer c
                LEFT JOIN hub h ON c.cid = h.cid
                LEFT JOIN rule r ON h.hid = r.hid
                GROUP BY c.cid, c.name
                ORDER BY rule_count DESC, c.cid
                """;

        return jdbcClient.sql(sql)
                .query()
                .listOfRows();
    }
}