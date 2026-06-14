CREATE TABLE IF NOT EXISTS t_uav (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    uav_code        TEXT    NOT NULL UNIQUE,
    model           TEXT    NOT NULL,
    manufacturer    TEXT,
    max_payload     REAL,
    max_altitude    INTEGER,
    max_flight_time INTEGER,
    max_speed       REAL,
    wingspan        REAL,
    weight          REAL,
    status          INTEGER NOT NULL DEFAULT 1,
    remark          TEXT,
    ai_generated    INTEGER NOT NULL DEFAULT 0,
    created_at      TEXT    NOT NULL DEFAULT (datetime('now','localtime')),
    updated_at      TEXT    NOT NULL DEFAULT (datetime('now','localtime')),
    deleted         INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sys_user (
    user_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    login_name TEXT    NOT NULL UNIQUE,
    user_name  TEXT    NOT NULL,
    password   TEXT    NOT NULL,
    salt       TEXT    NOT NULL,
    status     TEXT    NOT NULL DEFAULT '0',
    remark     TEXT
);

INSERT OR IGNORE INTO t_uav (uav_code, model, manufacturer, max_payload, max_altitude,
                     max_flight_time, max_speed, wingspan, weight, status, remark, ai_generated)
VALUES
  ('UAV-2026-001', 'DJI Mini 3 Pro', 'DJI',   0.5, 4000,  34, 16.0,  25.0,  0.249, 1, '消费级迷你无人机', 0),
  ('UAV-2026-002', 'Matrice 300 RTK', 'DJI',  2.7, 5000,  55, 23.0, 895.0,  6.3,   1, '工业级巡检无人机', 0),
  ('UAV-2026-003', '消费级四旋翼-AI', 'AI生成', 1.2, 2000,  28, 14.5,  35.0,  0.8,   1, '由AI规则引擎自动生成', 1);
