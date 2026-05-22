-- V1: Initial schema - tenants, branches, users, roles, permissions, user_roles, role_permissions, login_audits

CREATE TABLE IF NOT EXISTS tenants (
                                       id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(50)  NOT NULL UNIQUE,
    name        VARCHAR(200) NOT NULL,
    domain      VARCHAR(200) UNIQUE,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    max_users   INT          NOT NULL DEFAULT 100,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS branches (
                                        id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code       VARCHAR(50)  NOT NULL,
    name       VARCHAR(200) NOT NULL,
    address    VARCHAR(500),
    city       VARCHAR(100),
    country    VARCHAR(100),
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    tenant_id  UUID         NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (code, tenant_id)
    );

CREATE TABLE IF NOT EXISTS users (
                                     id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username        VARCHAR(100) NOT NULL,
    email           VARCHAR(255) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    first_name      VARCHAR(100),
    last_name       VARCHAR(100),
    phone           VARCHAR(20),
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    email_verified  BOOLEAN      NOT NULL DEFAULT FALSE,
    failed_attempts INT          NOT NULL DEFAULT 0,
    locked_until    TIMESTAMPTZ,
    last_login      TIMESTAMPTZ,
    tenant_id       UUID         NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    branch_id       UUID         REFERENCES branches(id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (email, tenant_id),
    UNIQUE (username, tenant_id)
    );

CREATE TABLE IF NOT EXISTS roles (
                                     id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    system_role BOOLEAN      NOT NULL DEFAULT FALSE,
    tenant_id   UUID         NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (name, tenant_id)
    );

CREATE TABLE IF NOT EXISTS permissions (
                                           id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    resource    VARCHAR(100) NOT NULL,
    action      VARCHAR(50)  NOT NULL,
    description VARCHAR(500),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (resource, action)
    );

CREATE TABLE IF NOT EXISTS user_roles (
                                          id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id     UUID         NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    assigned_by VARCHAR(100),
    assigned_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (user_id, role_id)
    );

CREATE TABLE IF NOT EXISTS role_permissions (
                                                id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_id       UUID         NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID         NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    granted_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (role_id, permission_id)
    );

CREATE TABLE IF NOT EXISTS login_audits (
                                            id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID,
    username       VARCHAR(100) NOT NULL,
    tenant_id      UUID,
    ip_address     VARCHAR(50),
    user_agent     VARCHAR(500),
    action         VARCHAR(50)  NOT NULL,
    success        BOOLEAN      NOT NULL DEFAULT FALSE,
    failure_reason VARCHAR(200),
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
    );

-- Indexes
CREATE INDEX IF NOT EXISTS idx_users_tenant     ON users(tenant_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_user  ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_role  ON user_roles(role_id);
CREATE INDEX IF NOT EXISTS idx_role_perms_role  ON role_permissions(role_id);
CREATE INDEX IF NOT EXISTS idx_audit_user       ON login_audits(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_created    ON login_audits(created_at DESC);
