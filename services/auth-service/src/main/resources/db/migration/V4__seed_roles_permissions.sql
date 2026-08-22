INSERT INTO roles (id, code, name, description, created_at, updated_at)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'SUPER_ADMIN', 'Super Admin', 'Toàn quyền trên toàn hệ thống', NOW(), NOW()),
    ('22222222-2222-2222-2222-222222222222', 'ADMIN',       'Administrator', 'Quản trị viên, gần như toàn quyền', NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333333', 'MANAGER',     'Manager', 'Quản lý, chủ yếu xem & duyệt', NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444444', 'USER',        'User', 'Người dùng thông thường', NOW(), NOW())
ON CONFLICT (code) DO NOTHING;


INSERT INTO permissions (id, code, name, description, created_at, updated_at)
VALUES
    -- user management
    ('a1111111-0001-0000-0000-000000000001', 'USER_CREATE', 'Create User', 'Tạo mới người dùng', NOW(), NOW()),
    ('a1111111-0001-0000-0000-000000000002', 'USER_READ',   'View User',   'Xem thông tin người dùng', NOW(), NOW()),
    ('a1111111-0001-0000-0000-000000000003', 'USER_UPDATE', 'Update User', 'Cập nhật người dùng', NOW(), NOW()),
    ('a1111111-0001-0000-0000-000000000004', 'USER_DELETE', 'Delete User', 'Xoá người dùng', NOW(), NOW()),

    -- role management
    ('a1111111-0002-0000-0000-000000000001', 'ROLE_CREATE', 'Create Role', 'Tạo mới vai trò', NOW(), NOW()),
    ('a1111111-0002-0000-0000-000000000002', 'ROLE_READ',   'View Role',   'Xem vai trò', NOW(), NOW()),
    ('a1111111-0002-0000-0000-000000000003', 'ROLE_UPDATE', 'Update Role', 'Cập nhật vai trò', NOW(), NOW()),
    ('a1111111-0002-0000-0000-000000000004', 'ROLE_DELETE', 'Delete Role', 'Xoá vai trò', NOW(), NOW()),
    ('a1111111-0002-0000-0000-000000000005', 'ROLE_ASSIGN', 'Assign Role', 'Gán vai trò cho người dùng', NOW(), NOW()),

    -- permission management
    ('a1111111-0003-0000-0000-000000000001', 'PERMISSION_CREATE', 'Create Permission', 'Tạo mới quyền', NOW(), NOW()),
    ('a1111111-0003-0000-0000-000000000002', 'PERMISSION_READ',   'View Permission',   'Xem quyền', NOW(), NOW()),
    ('a1111111-0003-0000-0000-000000000003', 'PERMISSION_UPDATE', 'Update Permission', 'Cập nhật quyền', NOW(), NOW()),
    ('a1111111-0003-0000-0000-000000000004', 'PERMISSION_DELETE', 'Delete Permission', 'Xoá quyền', NOW(), NOW()),
    ('a1111111-0003-0000-0000-000000000005', 'PERMISSION_ASSIGN', 'Assign Permission', 'Gán quyền cho vai trò', NOW(), NOW())
ON CONFLICT (code) DO NOTHING;



INSERT INTO role_permissions (role_id, permission_id, created_at)
SELECT '11111111-1111-1111-1111-111111111111', p.id, NOW()
FROM permissions p
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id, created_at)
SELECT '22222222-2222-2222-2222-222222222222', p.id, NOW()
FROM permissions p
WHERE p.code NOT IN ('ROLE_DELETE', 'PERMISSION_DELETE')
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id, created_at)
SELECT '33333333-3333-3333-3333-333333333333', p.id, NOW()
FROM permissions p
WHERE p.code IN ('USER_READ', 'USER_UPDATE', 'ROLE_READ', 'PERMISSION_READ')
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO role_permissions (role_id, permission_id, created_at)
SELECT '44444444-4444-4444-4444-444444444444', p.id, NOW()
FROM permissions p
WHERE p.code IN ('USER_READ')
ON CONFLICT (role_id, permission_id) DO NOTHING;
