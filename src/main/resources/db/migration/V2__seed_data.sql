-- V2: Seed default tenant, permissions, roles, and admin user

INSERT INTO tenants (id, code, name, domain, active, max_users)
VALUES ('00000000-0000-0000-0000-000000000001','DEFAULT','Default Tenant','localhost',TRUE,1000)
    ON CONFLICT (code) DO NOTHING;

INSERT INTO permissions (resource, action, description) VALUES
                                                            ('users','read','View users'),('users','write','Create/update users'),
                                                            ('users','delete','Delete users'),('users','manage-roles','Assign roles'),
                                                            ('roles','read','View roles'),('roles','write','Create/update roles'),
                                                            ('roles','delete','Delete roles'),('roles','manage-permissions','Assign permissions'),
                                                            ('permissions','read','View permissions'),
                                                            ('tenants','read','View tenants'),('tenants','write','Create/update tenants'),
                                                            ('audit','read','View audit logs')
    ON CONFLICT (resource, action) DO NOTHING;

INSERT INTO roles (id, name, description, system_role, tenant_id) VALUES
                                                                      ('00000000-0000-0000-0000-000000000010','SUPER_ADMIN','Full platform access',TRUE,'00000000-0000-0000-0000-000000000001'),
                                                                      ('00000000-0000-0000-0000-000000000011','ADMIN','Tenant administrator',TRUE,'00000000-0000-0000-0000-000000000001'),
                                                                      ('00000000-0000-0000-0000-000000000012','USER','Standard user',TRUE,'00000000-0000-0000-0000-000000000001')
    ON CONFLICT (name, tenant_id) DO NOTHING;

-- All permissions -> SUPER_ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT '00000000-0000-0000-0000-000000000010', id FROM permissions
    ON CONFLICT DO NOTHING;

-- Subset -> ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT '00000000-0000-0000-0000-000000000011', id FROM permissions
WHERE (resource, action) IN (('users','read'),('users','write'),('users','delete'),
                             ('users','manage-roles'),('roles','read'),('roles','write'),('permissions','read'),('audit','read'))
    ON CONFLICT DO NOTHING;

-- Default admin user (password: Admin@1234)
INSERT INTO users (id, username, email, password_hash, first_name, last_name, active, email_verified, tenant_id)
VALUES ('00000000-0000-0000-0000-000000000100','admin','admin@lims.local',
        '$2a$12$oEJ3fgCkzMRQNkByJgbG8.5Z3Gv0s.6W3fv7F8mHgR.bBvCBUK/dK',
        'System','Admin',TRUE,TRUE,'00000000-0000-0000-0000-000000000001')
    ON CONFLICT (username, tenant_id) DO NOTHING;

INSERT INTO user_roles (user_id, role_id, assigned_by) VALUES
                                                           ('00000000-0000-0000-0000-000000000100','00000000-0000-0000-0000-000000000010','system'),
                                                           ('00000000-0000-0000-0000-000000000100','00000000-0000-0000-0000-000000000011','system')
    ON CONFLICT DO NOTHING;
