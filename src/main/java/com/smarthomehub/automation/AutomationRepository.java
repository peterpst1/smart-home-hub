package com.smarthomehub.automation;

import com.smarthomehub.automation.dto.RuleForm;
import com.smarthomehub.automation.dto.TriggerForm;
import com.smarthomehub.automation.dto.ActionForm;

import com.smarthomehub.automation.model.Rule;
import com.smarthomehub.automation.model.Trigger;
import com.smarthomehub.automation.model.Action;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class AutomationRepository {

    private final JdbcClient jdbcClient;

    public AutomationRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // RULE QUERIES

    public List<Rule> findAllRules() {
        return findAllRules(null, null);
    }

    public List<Rule> findAllRules(String keyword, Long cid) {

        String sql = """
                SELECT
                    r.rid,
                    r.rname,
                    r.hid,
                    h.location AS hub_location,
                    c.cid,
                    c.name AS customer_name,
                    (
                        SELECT COUNT(*)
                        FROM is_activated_by i
                        WHERE i.rid = r.rid
                    ) AS trigger_count,
                    (
                        SELECT COUNT(*)
                        FROM executes e
                        WHERE e.rid = r.rid
                    ) AS action_count
                FROM rule r
                JOIN hub h ON r.hid = h.hid
                JOIN customer c ON h.cid = c.cid
                WHERE (
                    :keyword IS NULL
                    OR r.rname LIKE CONCAT('%', :keyword, '%')
                )
                AND (:cid IS NULL OR c.cid = :cid)
                ORDER BY r.rid
                """;

        return jdbcClient.sql(sql)
                .param("keyword", normalize(keyword))
                .param("cid", cid)
                .query((rs, rowNum) -> mapRule(rs))
                .list();
    }

    public Optional<Rule> findRuleById(Long rid) {

        String sql = """
                SELECT
                    r.rid,
                    r.rname,
                    r.hid,
                    h.location AS hub_location,
                    c.cid,
                    c.name AS customer_name,
                    (
                        SELECT COUNT(*)
                        FROM is_activated_by i
                        WHERE i.rid = r.rid
                    ) AS trigger_count,
                    (
                        SELECT COUNT(*)
                        FROM executes e
                        WHERE e.rid = r.rid
                    ) AS action_count
                FROM rule r
                JOIN hub h ON r.hid = h.hid
                JOIN customer c ON h.cid = c.cid
                WHERE r.rid = :rid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .query((rs, rowNum) -> mapRule(rs))
                .optional();
    }

    // RULE WRITE OPERATIONS

    public Long insertRule(RuleForm form) {

        String sql = """
                INSERT INTO rule (rname, hid)
                VALUES (:rname, :hid)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("rname", form.getRname())
                .param("hid", form.getHid())
                .update(keyHolder, "rid");

        return getGeneratedId(keyHolder);
    }

    public int updateRule(Long rid, RuleForm form) {

        String sql = """
                UPDATE rule
                SET rname = :rname
                WHERE rid = :rid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .param("rname", form.getRname())
                .update();
    }

    public int deleteRule(Long rid) {

        String sql = """
                DELETE FROM rule
                WHERE rid = :rid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .update();
    }

    // TRIGGER QUERIES

    public List<Trigger> findTriggersByRuleId(Long rid) {

        String sql = """
                SELECT
                    t.tid,
                    t.trigger_condition,
                    t.did,
                    d.devname,
                    d.category,
                    d.hid,
                    (
                        SELECT COUNT(*)
                        FROM is_activated_by i
                        WHERE i.tid = t.tid
                    ) AS rule_count
                FROM device_trigger t
                JOIN device d ON t.did = d.did
                JOIN is_activated_by i ON t.tid = i.tid
                WHERE i.rid = :rid
                ORDER BY t.tid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .query((rs, rowNum) -> mapTrigger(rs))
                .list();
    }

    public List<Trigger> findAvailableTriggers(
            Long rid,
            Long hid
    ) {

        String sql = """
                SELECT
                    t.tid,
                    t.trigger_condition,
                    t.did,
                    d.devname,
                    d.category,
                    d.hid,
                    (
                        SELECT COUNT(*)
                        FROM is_activated_by i
                        WHERE i.tid = t.tid
                    ) AS rule_count
                FROM device_trigger t
                JOIN device d ON t.did = d.did
                WHERE d.hid = :hid
                  AND NOT EXISTS (
                      SELECT 1
                      FROM is_activated_by i
                      WHERE i.tid = t.tid
                        AND i.rid = :rid
                  )
                ORDER BY t.tid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .param("hid", hid)
                .query((rs, rowNum) -> mapTrigger(rs))
                .list();
    }

    public Optional<Trigger> findTriggerById(Long tid) {

        String sql = """
                SELECT
                    t.tid,
                    t.trigger_condition,
                    t.did,
                    d.devname,
                    d.category,
                    d.hid,
                    (
                        SELECT COUNT(*)
                        FROM is_activated_by i
                        WHERE i.tid = t.tid
                    ) AS rule_count
                FROM device_trigger t
                JOIN device d ON t.did = d.did
                WHERE t.tid = :tid
                """;

        return jdbcClient.sql(sql)
                .param("tid", tid)
                .query((rs, rowNum) -> mapTrigger(rs))
                .optional();
    }

    // TRIGGER WRITE OPERATIONS

    public Long insertTrigger(TriggerForm form) {

        String sql = """
                INSERT INTO device_trigger (
                    trigger_condition,
                    did
                )
                VALUES (:condition, :did)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("condition", form.getTriggerCondition())
                .param("did", form.getDid())
                .update(keyHolder, "tid");

        return getGeneratedId(keyHolder);
    }

    public int updateTrigger(Long tid, TriggerForm form) {

        String sql = """
                UPDATE device_trigger
                SET
                    trigger_condition = :condition,
                    did = :did
                WHERE tid = :tid
                """;

        return jdbcClient.sql(sql)
                .param("tid", tid)
                .param("condition", form.getTriggerCondition())
                .param("did", form.getDid())
                .update();
    }

    public int deleteTrigger(Long tid) {

        String sql = """
                DELETE FROM device_trigger
                WHERE tid = :tid
                """;

        return jdbcClient.sql(sql)
                .param("tid", tid)
                .update();
    }

    // RULE-TRIGGER RELATIONSHIPS

    public int associateTrigger(Long rid, Long tid) {

        String sql = """
                INSERT INTO is_activated_by (tid, rid)
                VALUES (:tid, :rid)
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .param("tid", tid)
                .update();
    }

    public int disassociateTrigger(Long rid, Long tid) {

        String sql = """
                DELETE FROM is_activated_by
                WHERE rid = :rid
                  AND tid = :tid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .param("tid", tid)
                .update();
    }

    public boolean existsTriggerAssociation(
            Long rid,
            Long tid
    ) {

        String sql = """
                SELECT COUNT(*)
                FROM is_activated_by
                WHERE rid = :rid
                  AND tid = :tid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .param("tid", tid)
                .query(Long.class)
                .single() > 0;
    }

    public boolean hasTriggerRulesOutsideHub(
            Long tid,
            Long hid
    ) {

        String sql = """
                SELECT COUNT(*)
                FROM is_activated_by i
                JOIN rule r ON i.rid = r.rid
                WHERE i.tid = :tid
                  AND r.hid <> :hid
                """;

        return jdbcClient.sql(sql)
                .param("tid", tid)
                .param("hid", hid)
                .query(Long.class)
                .single() > 0;
    }

    // ACTION QUERIES

    public List<Action> findActionsByRuleId(Long rid) {

        String sql = """
                SELECT
                    a.aid,
                    a.actiontype,
                    a.did,
                    d.devname,
                    d.category,
                    d.hid,
                    (
                        SELECT COUNT(*)
                        FROM executes e
                        WHERE e.aid = a.aid
                    ) AS rule_count
                FROM action a
                JOIN device d ON a.did = d.did
                JOIN executes e ON a.aid = e.aid
                WHERE e.rid = :rid
                ORDER BY a.aid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .query((rs, rowNum) -> mapAction(rs))
                .list();
    }

    public List<Action> findAvailableActions(
            Long rid,
            Long hid
    ) {

        String sql = """
                SELECT
                    a.aid,
                    a.actiontype,
                    a.did,
                    d.devname,
                    d.category,
                    d.hid,
                    (
                        SELECT COUNT(*)
                        FROM executes e
                        WHERE e.aid = a.aid
                    ) AS rule_count
                FROM action a
                JOIN device d ON a.did = d.did
                WHERE d.hid = :hid
                  AND NOT EXISTS (
                      SELECT 1
                      FROM executes e
                      WHERE e.aid = a.aid
                        AND e.rid = :rid
                  )
                ORDER BY a.aid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .param("hid", hid)
                .query((rs, rowNum) -> mapAction(rs))
                .list();
    }

    public Optional<Action> findActionById(Long aid) {

        String sql = """
                SELECT
                    a.aid,
                    a.actiontype,
                    a.did,
                    d.devname,
                    d.category,
                    d.hid,
                    (
                        SELECT COUNT(*)
                        FROM executes e
                        WHERE e.aid = a.aid
                    ) AS rule_count
                FROM action a
                JOIN device d ON a.did = d.did
                WHERE a.aid = :aid
                """;

        return jdbcClient.sql(sql)
                .param("aid", aid)
                .query((rs, rowNum) -> mapAction(rs))
                .optional();
    }

    // ACTION WRITE OPERATIONS

    public Long insertAction(ActionForm form) {

        String sql = """
                INSERT INTO action (actiontype, did)
                VALUES (:actiontype, :did)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("actiontype", form.getActiontype())
                .param("did", form.getDid())
                .update(keyHolder, "aid");

        return getGeneratedId(keyHolder);
    }

    public int updateAction(Long aid, ActionForm form) {

        String sql = """
                UPDATE action
                SET
                    actiontype = :actiontype,
                    did = :did
                WHERE aid = :aid
                """;

        return jdbcClient.sql(sql)
                .param("aid", aid)
                .param("actiontype", form.getActiontype())
                .param("did", form.getDid())
                .update();
    }

    public int deleteAction(Long aid) {

        String sql = """
                DELETE FROM action
                WHERE aid = :aid
                """;

        return jdbcClient.sql(sql)
                .param("aid", aid)
                .update();
    }

    // RULE-ACTION RELATIONSHIPS

    public int associateAction(Long rid, Long aid) {

        String sql = """
                INSERT INTO executes (aid, rid)
                VALUES (:aid, :rid)
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .param("aid", aid)
                .update();
    }

    public int disassociateAction(Long rid, Long aid) {

        String sql = """
                DELETE FROM executes
                WHERE rid = :rid
                  AND aid = :aid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .param("aid", aid)
                .update();
    }

    public boolean existsActionAssociation(
            Long rid,
            Long aid
    ) {

        String sql = """
                SELECT COUNT(*)
                FROM executes
                WHERE rid = :rid
                  AND aid = :aid
                """;

        return jdbcClient.sql(sql)
                .param("rid", rid)
                .param("aid", aid)
                .query(Long.class)
                .single() > 0;
    }

    public boolean hasActionRulesOutsideHub(
            Long aid,
            Long hid
    ) {

        String sql = """
                SELECT COUNT(*)
                FROM executes e
                JOIN rule r ON e.rid = r.rid
                WHERE e.aid = :aid
                  AND r.hid <> :hid
                """;

        return jdbcClient.sql(sql)
                .param("aid", aid)
                .param("hid", hid)
                .query(Long.class)
                .single() > 0;
    }

    // SUPPORTING QUERIES

    public List<Map<String, Object>> findAllCustomers() {

        String sql = """
                SELECT cid, name
                FROM customer
                ORDER BY name, cid
                """;

        return jdbcClient.sql(sql)
                .query()
                .listOfRows();
    }

    public List<Map<String, Object>> findAllHubs() {

        String sql = """
                SELECT
                    h.hid,
                    h.location,
                    c.cid,
                    c.name AS customer_name
                FROM hub h
                JOIN customer c ON h.cid = c.cid
                ORDER BY h.hid
                """;

        return jdbcClient.sql(sql)
                .query()
                .listOfRows();
    }

    public List<Map<String, Object>> findDevicesByHubId(
            Long hid
    ) {

        String sql = """
                SELECT
                    did,
                    devname,
                    category,
                    status
                FROM device
                WHERE hid = :hid
                ORDER BY did
                """;

        return jdbcClient.sql(sql)
                .param("hid", hid)
                .query()
                .listOfRows();
    }

    public boolean existsHubById(Long hid) {

        String sql = """
                SELECT COUNT(*)
                FROM hub
                WHERE hid = :hid
                """;

        return jdbcClient.sql(sql)
                .param("hid", hid)
                .query(Long.class)
                .single() > 0;
    }

    public boolean existsDeviceInHub(Long did, Long hid) {

        String sql = """
                SELECT COUNT(*)
                FROM device
                WHERE did = :did
                  AND hid = :hid
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("hid", hid)
                .query(Long.class)
                .single() > 0;
    }

    // STATISTICS

    public Map<String, Object> getStatistics() {

        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM rule)
                        AS totalRules,
                    (SELECT COUNT(*) FROM device_trigger)
                        AS totalTriggers,
                    (SELECT COUNT(*) FROM action)
                        AS totalActions
                """;

        return jdbcClient.sql(sql)
                .query()
                .singleRow();
    }

    // MODEL MAPPING

    private Rule mapRule(ResultSet rs) throws SQLException {

        Rule rule = new Rule();

        rule.setRid(rs.getLong("rid"));
        rule.setRname(rs.getString("rname"));
        rule.setHid(rs.getLong("hid"));

        rule.setHubLocation(rs.getString("hub_location"));
        rule.setCid(rs.getLong("cid"));
        rule.setCustomerName(rs.getString("customer_name"));

        rule.setTriggerCount(rs.getLong("trigger_count"));
        rule.setActionCount(rs.getLong("action_count"));

        return rule;
    }

    private Trigger mapTrigger(ResultSet rs)
            throws SQLException {

        Trigger trigger = new Trigger();

        trigger.setTid(rs.getLong("tid"));
        trigger.setTriggerCondition(
                rs.getString("trigger_condition")
        );
        trigger.setDid(rs.getLong("did"));

        trigger.setDevname(rs.getString("devname"));
        trigger.setCategory(rs.getString("category"));
        trigger.setHid(rs.getLong("hid"));

        trigger.setRuleCount(rs.getLong("rule_count"));

        return trigger;
    }

    private Action mapAction(ResultSet rs)
            throws SQLException {

        Action action = new Action();

        action.setAid(rs.getLong("aid"));
        action.setActiontype(rs.getString("actiontype"));
        action.setDid(rs.getLong("did"));

        action.setDevname(rs.getString("devname"));
        action.setCategory(rs.getString("category"));
        action.setHid(rs.getLong("hid"));

        action.setRuleCount(rs.getLong("rule_count"));

        return action;
    }

    // UTILITY METHODS

    private Long getGeneratedId(KeyHolder keyHolder) {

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