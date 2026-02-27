-- =====================================================
-- V2__seed_data.sql
-- Seed data for initial platform setup
-- =====================================================
-- Insert default subscription plans
INSERT INTO subscription_plans (
        id,
        name,
        description,
        monthly_price,
        yearly_price,
        max_products,
        max_staff_members,
        max_storage_bytes,
        custom_domain_allowed,
        analytics_enabled,
        priority_support,
        active,
        created_at
    )
VALUES (
        gen_random_uuid(),
        'Free',
        'Get started with the basics',
        0.00,
        0.00,
        10,
        1,
        104857600,
        false,
        false,
        false,
        true,
        NOW()
    ),
    (
        gen_random_uuid(),
        'Starter',
        'Perfect for small businesses',
        29.00,
        290.00,
        100,
        5,
        1073741824,
        false,
        true,
        false,
        true,
        NOW()
    ),
    (
        gen_random_uuid(),
        'Professional',
        'For growing businesses',
        79.00,
        790.00,
        5000,
        15,
        5368709120,
        true,
        true,
        true,
        true,
        NOW()
    ),
    (
        gen_random_uuid(),
        'Enterprise',
        'Unlimited scale',
        299.00,
        2990.00,
        2147483647,
        2147483647,
        53687091200,
        true,
        true,
        true,
        true,
        NOW()
    );
-- Insert platform admin user
-- Password: Admin@123456 (BCrypt with strength 12)
INSERT INTO users (
        id,
        tenant_id,
        full_name,
        email,
        password_hash,
        role,
        active,
        created_at
    )
VALUES (
        gen_random_uuid(),
        NULL,
        'Platform Administrator',
        'admin@platform.com',
        '$2a$12$LQv3c1yqBo9SkvXS7QkQe.6k2HxmFYjGiL3I7JCOXNx.vVR5eG/Gy',
        'PLATFORM_ADMIN',
        true,
        NOW()
    );