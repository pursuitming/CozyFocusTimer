-- 栖 · 专注小窝 数据库初始化脚本
-- CREATE DATABASE IF NOT EXISTS cozy_focus DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE cozy_focus;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    nickname    VARCHAR(50),
    avatar      VARCHAR(255),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户设置表
CREATE TABLE IF NOT EXISTS user_settings (
    user_id       BIGINT PRIMARY KEY,
    theme         VARCHAR(10)  DEFAULT 'dark',
    scene         VARCHAR(20)  DEFAULT 'rain',
    focus_dur     INT          DEFAULT 25,
    short_dur     INT          DEFAULT 5,
    long_dur      INT          DEFAULT 15,
    goal          INT          DEFAULT 4,
    chime         VARCHAR(20)  DEFAULT 'chime',
    auto_start    BOOLEAN      DEFAULT FALSE,
    settings_json TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 专注记录表
CREATE TABLE IF NOT EXISTS focus_records (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT   NOT NULL,
    started_at  DATETIME NOT NULL,
    ended_at    DATETIME NOT NULL,
    duration    INT      NOT NULL COMMENT '秒',
    mode        VARCHAR(10) NOT NULL COMMENT 'focus/short/long',
    task_id     BIGINT,
    tag         VARCHAR(20),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, started_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 任务表
CREATE TABLE IF NOT EXISTS tasks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    text        VARCHAR(200) NOT NULL,
    done        BOOLEAN      DEFAULT FALSE,
    tag         VARCHAR(20),
    priority    INT          DEFAULT 0 COMMENT '0低/1中/2高',
    remind_time TIME,
    sort_order  INT          DEFAULT 0,
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_done (user_id, done),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 成就表
CREATE TABLE IF NOT EXISTS achievements (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT      NOT NULL,
    ach_key     VARCHAR(50) NOT NULL,
    unlocked_at DATETIME    DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_ach (user_id, ach_key),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 日记表
CREATE TABLE IF NOT EXISTS journal_entries (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT  NOT NULL,
    content     TEXT    NOT NULL,
    tag         VARCHAR(20),
    sessions    INT     DEFAULT 0,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, created_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
