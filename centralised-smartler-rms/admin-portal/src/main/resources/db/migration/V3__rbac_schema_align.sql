-- Add description and internal to roles
ALTER TABLE roles
    ADD COLUMN description VARCHAR(100) NULL AFTER name,
    ADD COLUMN internal BIT(1) DEFAULT b'0' AFTER description;

-- Add description and internal to permissions
ALTER TABLE permissions
    ADD COLUMN description VARCHAR(100) NULL AFTER name,
    ADD COLUMN internal BIT(1) DEFAULT b'0' AFTER description;

-- user_roles: add surrogate id as PK, keep unique (user_id, role_id)
ALTER TABLE user_roles
    ADD COLUMN id BIGINT NOT NULL AUTO_INCREMENT FIRST,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (id),
    ADD UNIQUE KEY uk_user_role (user_id, role_id);

-- role_permissions: add surrogate id as PK, keep unique (role_id, permission_id)
ALTER TABLE role_permissions
    ADD COLUMN id BIGINT NOT NULL AUTO_INCREMENT FIRST,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (id),
    ADD UNIQUE KEY uk_role_permission (role_id, permission_id);
