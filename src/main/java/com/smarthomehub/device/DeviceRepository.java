package com.smarthomehub.device;

import com.smarthomehub.device.dto.DeviceForm;
import com.smarthomehub.device.model.Device;
import com.smarthomehub.device.model.SmartCamera;
import com.smarthomehub.device.model.SmartLock;
import com.smarthomehub.device.model.Thermostat;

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
public class DeviceRepository {

    private final JdbcClient jdbcClient;

    public DeviceRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // QUERY DEVICES
    public List<Device> findAll() {
        return findAll(null, null, null);
    }

    public List<Device> findAll(
            String keyword,
            String category,
            String status
    ) {
        String sql = """
                SELECT
                    d.did,
                    d.devname,
                    d.status,
                    d.category,
                    d.hid,
                    h.location AS hub_location
                FROM device d
                JOIN hub h ON d.hid = h.hid
                WHERE (:keyword IS NULL
                       OR d.devname LIKE CONCAT('%', :keyword, '%'))
                  AND (:category IS NULL
                       OR d.category = :category)
                  AND (:status IS NULL
                       OR d.status = :status)
                ORDER BY d.did
                """;

        return jdbcClient.sql(sql)
                .param("keyword", normalize(keyword))
                .param("category", normalize(category))
                .param("status", normalize(status))
                .query((rs, rowNum) -> {
                    Device device = new Device();
                    mapDevice(rs, device);
                    return device;
                })
                .list();
    }

    public Optional<Device> findById(Long did) {
        String sql = """
                SELECT
                    d.did,
                    d.devname,
                    d.status,
                    d.category,
                    d.hid,
                    h.location AS hub_location,
                    c.resolution,
                    c.viewfield,
                    l.locktype,
                    l.batterylevel,
                    t.mintemp,
                    t.maxtemp
                FROM device d
                JOIN hub h ON d.hid = h.hid
                LEFT JOIN s_camera c ON d.did = c.scid
                LEFT JOIN s_lock l ON d.did = l.slid
                LEFT JOIN thermostat t ON d.did = t.thid
                WHERE d.did = :did
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .query((rs, rowNum) -> {

                    Device device;

                    switch (rs.getString("category")) {

                        case "CAMERA" -> {
                            SmartCamera camera = new SmartCamera();

                            camera.setResolution(
                                    rs.getString("resolution")
                            );

                            camera.setViewfield(
                                    rs.getBigDecimal("viewfield")
                            );

                            device = camera;
                        }

                        case "LOCK" -> {
                            SmartLock lock = new SmartLock();

                            lock.setLocktype(
                                    rs.getString("locktype")
                            );

                            lock.setBatterylevel(
                                    rs.getBigDecimal("batterylevel")
                            );

                            device = lock;
                        }

                        case "THERMOSTAT" -> {
                            Thermostat thermostat = new Thermostat();

                            thermostat.setMintemp(
                                    rs.getBigDecimal("mintemp")
                            );

                            thermostat.setMaxtemp(
                                    rs.getBigDecimal("maxtemp")
                            );

                            device = thermostat;
                        }

                        default -> device = new Device();
                    }

                    mapDevice(rs, device);

                    return device;
                })
                .optional();
    }

    // QUERY HUBS
    public List<Map<String, Object>> findAllHubs() {
        String sql = """
                SELECT
                    h.hid,
                    h.location,
                    c.name AS customer_name
                FROM hub h
                JOIN customer c ON h.cid = c.cid
                ORDER BY h.hid
                """;

        return jdbcClient.sql(sql)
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

    // INSERT DEVICES
    public Long insertDevice(DeviceForm form) {
        String sql = """
                INSERT INTO device (
                    devname,
                    status,
                    category,
                    hid
                )
                VALUES (
                    :devname,
                    :status,
                    :category,
                    :hid
                )
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("devname", form.getDevname())
                .param("status", form.getStatus())
                .param("category", form.getCategory())
                .param("hid", form.getHid())
                .update(keyHolder, "did");

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException(
                    "Failed to retrieve generated device ID"
            );
        }

        return key.longValue();
    }

    public int insertSmartCamera(Long did, DeviceForm form) {
        String sql = """
                INSERT INTO s_camera (
                    scid,
                    resolution,
                    viewfield
                )
                VALUES (
                    :did,
                    :resolution,
                    :viewfield
                )
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("resolution", form.getResolution())
                .param("viewfield", form.getViewfield())
                .update();
    }

    public int insertSmartLock(Long did, DeviceForm form) {
        String sql = """
                INSERT INTO s_lock (
                    slid,
                    locktype,
                    batterylevel
                )
                VALUES (
                    :did,
                    :locktype,
                    :batterylevel
                )
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("locktype", form.getLocktype())
                .param("batterylevel", form.getBatterylevel())
                .update();
    }

    public int insertThermostat(Long did, DeviceForm form) {
        String sql = """
                INSERT INTO thermostat (
                    thid,
                    mintemp,
                    maxtemp
                )
                VALUES (
                    :did,
                    :mintemp,
                    :maxtemp
                )
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("mintemp", form.getMintemp())
                .param("maxtemp", form.getMaxtemp())
                .update();
    }

    // UPDATE DEVICES
    public int updateDevice(Long did, DeviceForm form) {
        String sql = """
                UPDATE device
                SET devname = :devname,
                    status = :status,
                    hid = :hid
                WHERE did = :did
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("devname", form.getDevname())
                .param("status", form.getStatus())
                .param("hid", form.getHid())
                .update();
    }

    public int updateSmartCamera(Long did, DeviceForm form) {
        String sql = """
                UPDATE s_camera
                SET resolution = :resolution,
                    viewfield = :viewfield
                WHERE scid = :did
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("resolution", form.getResolution())
                .param("viewfield", form.getViewfield())
                .update();
    }

    public int updateSmartLock(Long did, DeviceForm form) {
        String sql = """
                UPDATE s_lock
                SET locktype = :locktype,
                    batterylevel = :batterylevel
                WHERE slid = :did
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("locktype", form.getLocktype())
                .param("batterylevel", form.getBatterylevel())
                .update();
    }

    public int updateThermostat(Long did, DeviceForm form) {
        String sql = """
                UPDATE thermostat
                SET mintemp = :mintemp,
                    maxtemp = :maxtemp
                WHERE thid = :did
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("mintemp", form.getMintemp())
                .param("maxtemp", form.getMaxtemp())
                .update();
    }

    // DELETE DEVICES
    public int deleteById(Long did) {
        String sql = """
                DELETE FROM device
                WHERE did = :did
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .update();
    }

    // AUTOMATION RELATIONSHIP VALIDATION

    public boolean hasAutomationRulesOutsideHub(Long did, Long hid) {

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM device_trigger t
                    JOIN is_activated_by i ON t.tid = i.tid
                    JOIN rule r ON i.rid = r.rid
                    WHERE t.did = :did
                    AND r.hid <> :hid

                    UNION ALL

                    SELECT 1
                    FROM action a
                    JOIN executes e ON a.aid = e.aid
                    JOIN rule r ON e.rid = r.rid
                    WHERE a.did = :did
                    AND r.hid <> :hid
                )
                """;

        return jdbcClient.sql(sql)
                .param("did", did)
                .param("hid", hid)
                .query(Integer.class)
                .single() > 0;
    }

    private void mapDevice(
            ResultSet rs,
            Device device
    ) throws SQLException {

        device.setDid(rs.getLong("did"));
        device.setDevname(rs.getString("devname"));
        device.setStatus(rs.getString("status"));
        device.setCategory(rs.getString("category"));
        device.setHid(rs.getLong("hid"));
        device.setHubLocation(rs.getString("hub_location"));
    }

    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}