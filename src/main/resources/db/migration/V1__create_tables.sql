-- 1. CUSTOMER
CREATE TABLE customer (
    cid INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 2. PLAN
CREATE TABLE plan (
    pid INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    pname VARCHAR(100) NOT NULL UNIQUE,
    cost DECIMAL(10,2) NOT NULL CHECK (cost >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 3. HUB
CREATE TABLE hub (
    hid INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    location VARCHAR(255) NOT NULL,
    date DATE NOT NULL,
    pid INT UNSIGNED NOT NULL,
    cid INT UNSIGNED NOT NULL,

    CONSTRAINT fk_hub_plan
        FOREIGN KEY (pid) REFERENCES plan(pid)
        ON DELETE RESTRICT,

    CONSTRAINT fk_hub_customer
        FOREIGN KEY (cid) REFERENCES customer(cid)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 4. DEVICE
CREATE TABLE device (
    did INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    status VARCHAR(20) NOT NULL DEFAULT 'OFFLINE'
        CHECK (status IN ('ONLINE', 'OFFLINE')),
    category VARCHAR(50) NOT NULL,
    devname VARCHAR(100) NOT NULL,
    hid INT UNSIGNED NOT NULL,

    CONSTRAINT fk_device_hub
        FOREIGN KEY (hid) REFERENCES hub(hid)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 5. READING
CREATE TABLE reading (
    readid INT UNSIGNED NOT NULL,
    did INT UNSIGNED NOT NULL,
    readstatus VARCHAR(30) NOT NULL,
    value DECIMAL(12,4) NOT NULL,

    PRIMARY KEY (readid, did),

    CONSTRAINT fk_reading_device
        FOREIGN KEY (did) REFERENCES device(did)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 6. EVENT
CREATE TABLE event (
    eid INT UNSIGNED NOT NULL,
    did INT UNSIGNED NOT NULL,
    timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(500) NOT NULL,

    PRIMARY KEY (eid, did),

    CONSTRAINT fk_event_device
        FOREIGN KEY (did) REFERENCES device(did)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 7. SMART CAMERA
CREATE TABLE s_camera (
    scid INT UNSIGNED PRIMARY KEY,
    resolution VARCHAR(30) NOT NULL,
    viewfield DECIMAL(5,2) NOT NULL
        CHECK (viewfield > 0 AND viewfield <= 360),

    CONSTRAINT fk_s_camera_device
        FOREIGN KEY (scid) REFERENCES device(did)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 8. SMART LOCK
CREATE TABLE s_lock (
    slid INT UNSIGNED PRIMARY KEY,
    locktype VARCHAR(50) NOT NULL,
    batterylevel DECIMAL(5,2) NOT NULL
        CHECK (batterylevel BETWEEN 0 AND 100),

    CONSTRAINT fk_s_lock_device
        FOREIGN KEY (slid) REFERENCES device(did)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 9. THERMOSTAT
CREATE TABLE thermostat (
    thid INT UNSIGNED PRIMARY KEY,
    mintemp DECIMAL(6,2) NOT NULL,
    maxtemp DECIMAL(6,2) NOT NULL,

    CONSTRAINT chk_thermostat_temperature
        CHECK (mintemp <= maxtemp),

    CONSTRAINT fk_thermostat_device
        FOREIGN KEY (thid) REFERENCES device(did)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 10. RULE
CREATE TABLE rule (
    rid INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    rname VARCHAR(100) NOT NULL,
    hid INT UNSIGNED NOT NULL,

    CONSTRAINT fk_rule_hub
        FOREIGN KEY (hid) REFERENCES hub(hid)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 11. ACTION
CREATE TABLE action (
    aid INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    actiontype VARCHAR(100) NOT NULL,
    did INT UNSIGNED NOT NULL,

    CONSTRAINT fk_action_device
        FOREIGN KEY (did) REFERENCES device(did)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 12. TRIGGER
CREATE TABLE device_trigger (
    tid INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    trigger_condition VARCHAR(255) NOT NULL,
    did INT UNSIGNED NOT NULL,

    CONSTRAINT fk_trigger_device
        FOREIGN KEY (did) REFERENCES device(did)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 13. EXECUTES
CREATE TABLE executes (
    aid INT UNSIGNED NOT NULL,
    rid INT UNSIGNED NOT NULL,

    PRIMARY KEY (aid, rid),

    CONSTRAINT fk_executes_action
        FOREIGN KEY (aid) REFERENCES action(aid)
        ON DELETE CASCADE,

    CONSTRAINT fk_executes_rule
        FOREIGN KEY (rid) REFERENCES rule(rid)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 14. IS_ACTIVATED_BY
CREATE TABLE is_activated_by (
    tid INT UNSIGNED NOT NULL,
    rid INT UNSIGNED NOT NULL,

    PRIMARY KEY (tid, rid),

    CONSTRAINT fk_activated_by_trigger
        FOREIGN KEY (tid) REFERENCES device_trigger(tid)
        ON DELETE CASCADE,

    CONSTRAINT fk_activated_by_rule
        FOREIGN KEY (rid) REFERENCES rule(rid)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;