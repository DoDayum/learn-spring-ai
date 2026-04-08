CREATE TABLE IF NOT EXISTS `agent_message`
(
    `id`              INTEGER PRIMARY KEY AUTOINCREMENT,
    `conversation_id` TEXT,
    `message_type`    TEXT,
    `content`         TEXT,
    `created_time`    INTEGER DEFAULT (strftime('%s', 'now') * 1000)
);

CREATE TABLE IF NOT EXISTS `tool_message_log`
(
    `id`            INTEGER PRIMARY KEY AUTOINCREMENT,
    `method_name`   TEXT,
    `input`         TEXT,
    `output`        TEXT,
    `is_error`      INTEGER NOT NULL DEFAULT 0,
    `error_message` TEXT,
    `use_time`      INTEGER DEFAULT 0,
    `created_time`  INTEGER DEFAULT (strftime('%s', 'now') * 1000)
);
