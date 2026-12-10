package com.smarthomehub.customer;

import com.smarthomehub.customer.dto.CustomerForm;
import com.smarthomehub.customer.dto.HubForm;
import com.smarthomehub.customer.dto.SubscriptionForm;
import com.smarthomehub.customer.model.Customer;
import com.smarthomehub.customer.model.Hub;
import com.smarthomehub.customer.model.Plan;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CustomerRepository {

    private final JdbcClient jdbcClient;

    public CustomerRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // CUSTOMER QUERIES

    public List<Customer> findAllCustomers() {
        return findAllCustomers(null, null);
    }

    public List<Customer> findAllCustomers(String keyword, String status) {
        String sql = """
                SELECT
                    c.cid,
                    c.name,
                    c.address,
                    c.email,
                    COUNT(h.hid) AS hub_count,
                    COALESCE(SUM(p.cost), 0) AS monthly_cost,
                    CASE
                        WHEN COUNT(h.hid) > 0 THEN 'ACTIVE'
                        ELSE 'INACTIVE'
                    END AS status
                FROM customer c
                LEFT JOIN hub h ON c.cid = h.cid
                LEFT JOIN plan p ON h.pid = p.pid
                WHERE (
                    :keyword IS NULL
                    OR c.name LIKE CONCAT('%', :keyword, '%')
                    OR c.email LIKE CONCAT('%', :keyword, '%')
                )
                GROUP BY c.cid, c.name, c.address, c.email
                HAVING (:status IS NULL OR status = :status)
                ORDER BY c.cid
                """;

        return jdbcClient.sql(sql)
                .param("keyword", normalize(keyword))
                .param("status", normalize(status))
                .query((rs, rowNum) -> mapCustomer(rs))
                .list();
    }

    public Optional<Customer> findCustomerById(Long cid) {
        String sql = """
                SELECT
                    c.cid,
                    c.name,
                    c.address,
                    c.email,
                    COUNT(h.hid) AS hub_count,
                    COALESCE(SUM(p.cost), 0) AS monthly_cost,
                    CASE
                        WHEN COUNT(h.hid) > 0 THEN 'ACTIVE'
                        ELSE 'INACTIVE'
                    END AS status
                FROM customer c
                LEFT JOIN hub h ON c.cid = h.cid
                LEFT JOIN plan p ON h.pid = p.pid
                WHERE c.cid = :cid
                GROUP BY c.cid, c.name, c.address, c.email
                """;

        return jdbcClient.sql(sql)
                .param("cid", cid)
                .query((rs, rowNum) -> mapCustomer(rs))
                .optional();
    }

    // CUSTOMER MUTATIONS

    public Long insertCustomer(CustomerForm form) {
        String sql = """
                INSERT INTO customer (name, address, email)
                VALUES (:name, :address, :email)
                """;

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("name", form.getName())
                .param("address", form.getAddress())
                .param("email", form.getEmail())
                .update(keyHolder, "cid");

        return getGeneratedId(keyHolder);
    }

    public int updateCustomer(Long cid, CustomerForm form) {
        String sql = """
                UPDATE customer
                SET name = :name,
                    address = :address,
                    email = :email
                WHERE cid = :cid
                """;

        return jdbcClient.sql(sql)
                .param("name", form.getName())
                .param("address", form.getAddress())
                .param("email", form.getEmail())
                .param("cid", cid)
                .update();
    }

    public int deleteCustomer(Long cid) {
        String sql = """
                DELETE FROM customer
                WHERE cid = :cid
                """;

        return jdbcClient.sql(sql)
                .param("cid", cid)
                .update();
    }

    // HUB QUERIES

    public List<Hub> findAllHubs() {
        return findAllHubs(null, null);
    }

    public List<Hub> findAllHubs(Long cid, Long pid) {
        String sql = """
                SELECT
                    h.hid,
                    h.location,
                    h.date,
                    h.pid,
                    h.cid,
                    c.name AS customer_name,
                    p.pname AS plan_name,
                    p.cost AS plan_cost,
                    (
                        SELECT COUNT(*)
                        FROM device d
                        WHERE d.hid = h.hid
                    ) AS device_count,
                    (
                        SELECT COUNT(*)
                        FROM rule r
                        WHERE r.hid = h.hid
                    ) AS rule_count
                FROM hub h
                JOIN customer c ON h.cid = c.cid
                JOIN plan p ON h.pid = p.pid
                WHERE (:cid IS NULL OR h.cid = :cid)
                  AND (:pid IS NULL OR h.pid = :pid)
                ORDER BY h.hid
                """;

        return jdbcClient.sql(sql)
                .param("cid", cid)
                .param("pid", pid)
                .query((rs, rowNum) -> mapHub(rs))
                .list();
    }

    public List<Hub> findHubsByCustomerId(Long cid) {
        return findAllHubs(cid, null);
    }

    public Optional<Hub> findHubById(Long hid) {
        String sql = """
                SELECT
                    h.hid,
                    h.location,
                    h.date,
                    h.pid,
                    h.cid,
                    c.name AS customer_name,
                    p.pname AS plan_name,
                    p.cost AS plan_cost,
                    (
                        SELECT COUNT(*)
                        FROM device d
                        WHERE d.hid = h.hid
                    ) AS device_count,
                    (
                        SELECT COUNT(*)
                        FROM rule r
                        WHERE r.hid = h.hid
                    ) AS rule_count
                FROM hub h
                JOIN customer c ON h.cid = c.cid
                JOIN plan p ON h.pid = p.pid
                WHERE h.hid = :hid
                """;

        return jdbcClient.sql(sql)
                .param("hid", hid)
                .query((rs, rowNum) -> mapHub(rs))
                .optional();
    }

    // HUB MUTATIONS

    public Long insertHub(HubForm form) {
        String sql = """
                INSERT INTO hub (location, date, pid, cid)
                VALUES (:location, :date, :pid, :cid)
                """;

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("location", form.getLocation())
                .param("date", form.getDate())
                .param("pid", form.getPid())
                .param("cid", form.getCid())
                .update(keyHolder, "hid");

        return getGeneratedId(keyHolder);
    }

    public int updateSubscription(Long hid, SubscriptionForm form) {
        String sql = """
                UPDATE hub
                SET pid = :pid
                WHERE hid = :hid
                """;

        return jdbcClient.sql(sql)
                .param("pid", form.getPid())
                .param("hid", hid)
                .update();
    }

    public int deleteHub(Long hid) {
        String sql = """
                DELETE FROM hub
                WHERE hid = :hid
                """;

        return jdbcClient.sql(sql)
                .param("hid", hid)
                .update();
    }

    // PLAN QUERIES

    public List<Plan> findAllPlans() {
        String sql = """
                SELECT
                    p.pid,
                    p.pname,
                    p.cost,
                    COUNT(h.hid) AS hub_count
                FROM plan p
                LEFT JOIN hub h ON p.pid = h.pid
                GROUP BY p.pid, p.pname, p.cost
                ORDER BY p.cost, p.pid
                """;

        return jdbcClient.sql(sql)
                .query((rs, rowNum) -> mapPlan(rs))
                .list();
    }

    public Optional<Plan> findPlanById(Long pid) {
        String sql = """
                SELECT
                    p.pid,
                    p.pname,
                    p.cost,
                    COUNT(h.hid) AS hub_count
                FROM plan p
                LEFT JOIN hub h ON p.pid = h.pid
                WHERE p.pid = :pid
                GROUP BY p.pid, p.pname, p.cost
                """;

        return jdbcClient.sql(sql)
                .param("pid", pid)
                .query((rs, rowNum) -> mapPlan(rs))
                .optional();
    }

    // VALIDATION QUERIES

    public boolean existsCustomerById(Long cid) {
        String sql = """
                SELECT COUNT(*)
                FROM customer
                WHERE cid = :cid
                """;

        return jdbcClient.sql(sql)
                .param("cid", cid)
                .query(Long.class)
                .single() > 0;
    }

    public boolean existsPlanById(Long pid) {
        String sql = """
                SELECT COUNT(*)
                FROM plan
                WHERE pid = :pid
                """;

        return jdbcClient.sql(sql)
                .param("pid", pid)
                .query(Long.class)
                .single() > 0;
    }

    public boolean existsCustomerByEmail(String email) {
        String sql = """
                SELECT COUNT(*)
                FROM customer
                WHERE email = :email
                """;

        return jdbcClient.sql(sql)
                .param("email", email)
                .query(Long.class)
                .single() > 0;
    }

    public boolean existsCustomerByEmailExcludingId(
            String email, Long cid) {

        String sql = """
                SELECT COUNT(*)
                FROM customer
                WHERE email = :email
                  AND cid <> :cid
                """;

        return jdbcClient.sql(sql)
                .param("email", email)
                .param("cid", cid)
                .query(Long.class)
                .single() > 0;
    }

    // CUSTOMER STATISTICS

    public Map<String, Object> getCustomerStatistics() {
        String sql = """
                SELECT
                    (
                        SELECT COUNT(*)
                        FROM customer
                    ) AS totalCustomers,
                    (
                        SELECT COUNT(DISTINCT cid)
                        FROM hub
                    ) AS activeCustomers,
                    (
                        SELECT COUNT(*)
                        FROM customer c
                        WHERE NOT EXISTS (
                            SELECT 1
                            FROM hub h
                            WHERE h.cid = c.cid
                        )
                    ) AS inactiveCustomers
                """;

        return jdbcClient.sql(sql)
                .query()
                .singleRow();
    }

    // SUBSCRIPTION STATISTICS

    public Map<String, Object> getSubscriptionStatistics() {
        String sql = """
                SELECT
                    (
                        SELECT COUNT(*)
                        FROM hub
                    ) AS totalSubscriptions,
                    (
                        SELECT COUNT(*)
                        FROM plan
                    ) AS totalPlans,
                    (
                        SELECT COUNT(DISTINCT cid)
                        FROM hub
                    ) AS subscribedCustomers,
                    (
                        SELECT COALESCE(SUM(p.cost), 0)
                        FROM hub h
                        JOIN plan p ON h.pid = p.pid
                    ) AS monthlyRevenue
                """;

        return jdbcClient.sql(sql)
                .query()
                .singleRow();
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();

        customer.setCid(rs.getLong("cid"));
        customer.setName(rs.getString("name"));
        customer.setAddress(rs.getString("address"));
        customer.setEmail(rs.getString("email"));
        customer.setStatus(rs.getString("status"));
        customer.setHubCount(rs.getLong("hub_count"));
        customer.setMonthlyCost(rs.getBigDecimal("monthly_cost"));

        return customer;
    }

    private Hub mapHub(ResultSet rs) throws SQLException {
        Hub hub = new Hub();

        hub.setHid(rs.getLong("hid"));
        hub.setLocation(rs.getString("location"));
        hub.setDate(rs.getObject("date", LocalDate.class));
        hub.setPid(rs.getLong("pid"));
        hub.setCid(rs.getLong("cid"));
        hub.setCustomerName(rs.getString("customer_name"));
        hub.setPlanName(rs.getString("plan_name"));
        hub.setPlanCost(rs.getBigDecimal("plan_cost"));
        hub.setDeviceCount(rs.getLong("device_count"));
        hub.setRuleCount(rs.getLong("rule_count"));

        return hub;
    }

    private Plan mapPlan(ResultSet rs) throws SQLException {
        Plan plan = new Plan();

        plan.setPid(rs.getLong("pid"));
        plan.setPname(rs.getString("pname"));
        plan.setCost(rs.getBigDecimal("cost"));
        plan.setHubCount(rs.getLong("hub_count"));

        return plan;
    }

    private Long getGeneratedId(GeneratedKeyHolder keyHolder) {
        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException(
                    "Failed to retrieve generated ID"
            );
        }

        return key.longValue();
    }

    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}