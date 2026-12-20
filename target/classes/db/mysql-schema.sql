CREATE TABLE IF NOT EXISTS communities (
    id BINARY(16) PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    code VARCHAR(80) NOT NULL UNIQUE,
    city VARCHAR(100),
    address VARCHAR(300),
    active BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    id BINARY(16) PRIMARY KEY,
    tenant_id BINARY(16) NOT NULL,
    email VARCHAR(320) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(30),
    villa_id BINARY(16),
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(40) NOT NULL,
    enabled BOOLEAN NOT NULL,
    UNIQUE KEY uk_users_tenant_email (tenant_id, email),
    INDEX idx_users_tenant_phone (tenant_id, phone_number)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BINARY(16) PRIMARY KEY,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    user_id BINARY(16) NOT NULL,
    tenant_id BINARY(16) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    revoked_at TIMESTAMP NULL,
    INDEX idx_refresh_token_hash (token_hash),
    INDEX idx_refresh_tenant (tenant_id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BINARY(16) NOT NULL,
    actor_user_id BINARY(16),
    action VARCHAR(100) NOT NULL,
    resource_type VARCHAR(100) NOT NULL,
    resource_id VARCHAR(100),
    metadata_json VARCHAR(4000),
    created_at TIMESTAMP NOT NULL,
    INDEX idx_audit_tenant_created (tenant_id, created_at)
);

CREATE TABLE IF NOT EXISTS villas (
    id BINARY(16) PRIMARY KEY,
    tenant_id BINARY(16) NOT NULL,
    villa_number VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL,
    UNIQUE KEY uk_villas_tenant_number (tenant_id, villa_number)
);

CREATE TABLE IF NOT EXISTS family_members (
    id BINARY(16) PRIMARY KEY,
    tenant_id BINARY(16) NOT NULL,
    resident_id BINARY(16) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    relationship VARCHAR(50) NOT NULL,
    phone_number VARCHAR(30),
    INDEX idx_family_tenant_resident (tenant_id, resident_id)
);

CREATE TABLE IF NOT EXISTS notices (
    id BINARY(16) PRIMARY KEY,
    tenant_id BINARY(16) NOT NULL,
    title VARCHAR(200) NOT NULL,
    message VARCHAR(4000) NOT NULL,
    category VARCHAR(40) NOT NULL,
    published BOOLEAN NOT NULL,
    created_by BINARY(16) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    INDEX idx_notices_tenant_published (tenant_id, published, created_at)
);

CREATE TABLE IF NOT EXISTS notifications (
    id BINARY(16) PRIMARY KEY,
    tenant_id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    title VARCHAR(200) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL,
    INDEX idx_notifications_user (tenant_id, user_id, created_at)
);

CREATE TABLE IF NOT EXISTS device_tokens (
    token VARCHAR(500) PRIMARY KEY,
    tenant_id BINARY(16) NOT NULL,
    user_id BINARY(16) NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    INDEX idx_device_tokens_user (tenant_id, user_id)
);

CREATE TABLE IF NOT EXISTS payment_transactions (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, user_id BINARY(16) NOT NULL,
 amount DECIMAL(18,2) NOT NULL, idempotency_key VARCHAR(100) NOT NULL, provider_reference VARCHAR(200),
 status VARCHAR(20) NOT NULL, created_at TIMESTAMP NOT NULL, payable_type VARCHAR(30), payable_id BINARY(16),
 receipt_number VARCHAR(80), callback_processed_at TIMESTAMP NULL,
 UNIQUE KEY uk_payment_idempotency (tenant_id,idempotency_key)
);
CREATE TABLE IF NOT EXISTS maintenance_bills (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, villa_id BINARY(16) NOT NULL, resident_id BINARY(16) NOT NULL,
 billing_period VARCHAR(20) NOT NULL, amount DECIMAL(18,2) NOT NULL, water_charge DECIMAL(18,2) NOT NULL,
 electricity_charge DECIMAL(18,2) NOT NULL, penalty DECIMAL(18,2) NOT NULL, due_date DATE NOT NULL, status VARCHAR(20) NOT NULL,
 INDEX idx_bills_resident (tenant_id,resident_id,due_date)
);
CREATE TABLE IF NOT EXISTS visitor_passes (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, resident_id BINARY(16) NOT NULL, visitor_name VARCHAR(150) NOT NULL,
 villa_number VARCHAR(30), apartment_details VARCHAR(200),
 valid_from TIMESTAMP NOT NULL, valid_until TIMESTAMP NOT NULL, qr_token VARCHAR(100) NOT NULL UNIQUE, status VARCHAR(20) NOT NULL,
 created_at TIMESTAMP NOT NULL, approved_at TIMESTAMP NULL, used_at TIMESTAMP NULL, revoked_at TIMESTAMP NULL
);
CREATE TABLE IF NOT EXISTS parcels (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, resident_id BINARY(16) NOT NULL, courier_name VARCHAR(100) NOT NULL,
 tracking_reference VARCHAR(150), status VARCHAR(20) NOT NULL, received_at TIMESTAMP NOT NULL, collected_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS parcel_status_events (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, parcel_id BINARY(16) NOT NULL,
 status VARCHAR(30) NOT NULL, changed_by BINARY(16), changed_at TIMESTAMP NOT NULL,
 INDEX idx_parcel_events (tenant_id,parcel_id,changed_at)
);
CREATE TABLE IF NOT EXISTS complaints (
 id BINARY(16) PRIMARY KEY, ticket_number VARCHAR(40) NOT NULL UNIQUE, tenant_id BINARY(16) NOT NULL, created_by BINARY(16) NOT NULL, assigned_to BINARY(16), category VARCHAR(60) NOT NULL,
 description VARCHAR(4000) NOT NULL, status VARCHAR(20) NOT NULL, sla_due_at TIMESTAMP NOT NULL, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL,
 INDEX idx_complaints_resident (tenant_id,created_by,created_at)
);
CREATE TABLE IF NOT EXISTS complaint_attachments (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, complaint_id BINARY(16) NOT NULL, uploaded_by BINARY(16) NOT NULL,
 file_name VARCHAR(255) NOT NULL, content_type VARCHAR(100) NOT NULL, file_size BIGINT NOT NULL, storage_key VARCHAR(500) NOT NULL, created_at TIMESTAMP NOT NULL,
 INDEX idx_complaint_attachments (tenant_id,complaint_id,created_at)
);
CREATE TABLE IF NOT EXISTS contributions (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, created_by BINARY(16) NOT NULL,
 villa_id BINARY(16), resident_id BINARY(16), title VARCHAR(200) NOT NULL, amount DECIMAL(18,2) NOT NULL,
 due_date DATE, status VARCHAR(20) NOT NULL, created_at TIMESTAMP NOT NULL
);
CREATE TABLE IF NOT EXISTS bulk_purchases (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, created_by BINARY(16) NOT NULL, title VARCHAR(120) NOT NULL,
 category VARCHAR(60) NOT NULL, unit_price DECIMAL(18,3) NOT NULL, market_unit_price DECIMAL(18,3) NOT NULL,
 unit_name VARCHAR(30) NOT NULL, deadline TIMESTAMP NOT NULL, delivery_date TIMESTAMP NULL, vendor_details VARCHAR(1000),
 status VARCHAR(20) NOT NULL, created_at TIMESTAMP NOT NULL, INDEX idx_bulk_tenant (tenant_id,created_at)
);
CREATE TABLE IF NOT EXISTS bulk_purchase_participations (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, purchase_id BINARY(16) NOT NULL, resident_id BINARY(16) NOT NULL,
 quantity DECIMAL(18,3) NOT NULL, amount DECIMAL(18,2) NOT NULL, created_at TIMESTAMP NOT NULL,
 UNIQUE KEY uk_bulk_participant (purchase_id,resident_id), INDEX idx_bulk_participants (tenant_id,purchase_id)
);
CREATE TABLE IF NOT EXISTS community_events (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, created_by BINARY(16) NOT NULL, title VARCHAR(160) NOT NULL,
 description VARCHAR(4000) NOT NULL, starts_at TIMESTAMP NOT NULL, ends_at TIMESTAMP NOT NULL, budget DECIMAL(18,2) NOT NULL,
 status VARCHAR(20) NOT NULL, created_at TIMESTAMP NOT NULL, INDEX idx_events_tenant_start (tenant_id,starts_at)
);
CREATE TABLE IF NOT EXISTS event_contributions (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, event_id BINARY(16) NOT NULL, resident_id BINARY(16) NOT NULL,
 amount DECIMAL(18,2) NOT NULL, created_at TIMESTAMP NOT NULL, INDEX idx_event_contributions (tenant_id,event_id)
);
CREATE TABLE IF NOT EXISTS event_expenses (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, event_id BINARY(16) NOT NULL, description VARCHAR(200) NOT NULL,
 amount DECIMAL(18,2) NOT NULL, recorded_by BINARY(16) NOT NULL, created_at TIMESTAMP NOT NULL, INDEX idx_event_expenses (tenant_id,event_id)
);
CREATE TABLE IF NOT EXISTS event_participations (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, event_id BINARY(16) NOT NULL, resident_id BINARY(16) NOT NULL,
 type VARCHAR(20) NOT NULL, created_at TIMESTAMP NOT NULL, UNIQUE KEY uk_event_participant (event_id,resident_id,type)
);
CREATE TABLE IF NOT EXISTS event_images (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, event_id BINARY(16) NOT NULL, file_name VARCHAR(255) NOT NULL,
 content_type VARCHAR(100) NOT NULL, file_size BIGINT NOT NULL, storage_key VARCHAR(500) NOT NULL, created_at TIMESTAMP NOT NULL,
 INDEX idx_event_images (tenant_id,event_id,created_at)
);
CREATE TABLE IF NOT EXISTS marketplace_listings (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, seller_id BINARY(16) NOT NULL, title VARCHAR(160) NOT NULL,
 description VARCHAR(4000) NOT NULL, category VARCHAR(60) NOT NULL, price DECIMAL(18,2) NOT NULL, status VARCHAR(20) NOT NULL,
 created_at TIMESTAMP NOT NULL, INDEX idx_marketplace_search (tenant_id,status,created_at)
);
CREATE TABLE IF NOT EXISTS vendor_profiles (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, owner_id BINARY(16) NOT NULL, name VARCHAR(160) NOT NULL,
 category VARCHAR(60) NOT NULL, contact VARCHAR(500) NOT NULL, approved BOOLEAN NOT NULL, created_at TIMESTAMP NOT NULL
);
CREATE TABLE IF NOT EXISTS marketplace_wishlist (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, listing_id BINARY(16) NOT NULL, user_id BINARY(16) NOT NULL,
 created_at TIMESTAMP NOT NULL, UNIQUE KEY uk_wishlist (listing_id,user_id)
);
CREATE TABLE IF NOT EXISTS community_polls (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, created_by BINARY(16) NOT NULL, question VARCHAR(200) NOT NULL,
 anonymous_voting BOOLEAN NOT NULL, multiple_choice BOOLEAN NOT NULL, status VARCHAR(20) NOT NULL, closes_at TIMESTAMP NULL,
 created_at TIMESTAMP NOT NULL, INDEX idx_polls_tenant (tenant_id,created_at)
);
CREATE TABLE IF NOT EXISTS poll_options (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, poll_id BINARY(16) NOT NULL, label VARCHAR(200) NOT NULL, display_order INT NOT NULL
);
CREATE TABLE IF NOT EXISTS poll_votes (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, poll_id BINARY(16) NOT NULL, option_id BINARY(16) NOT NULL,
 voter_key VARCHAR(64) NOT NULL, created_at TIMESTAMP NOT NULL, UNIQUE KEY uk_poll_voter_option (poll_id,voter_key,option_id)
);
CREATE TABLE IF NOT EXISTS chat_rooms (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, type VARCHAR(20) NOT NULL, created_by BINARY(16) NOT NULL,
 name VARCHAR(160) NOT NULL, created_at TIMESTAMP NOT NULL, INDEX idx_chat_rooms_tenant (tenant_id)
);
CREATE TABLE IF NOT EXISTS chat_members (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, room_id BINARY(16) NOT NULL, user_id BINARY(16) NOT NULL,
 UNIQUE KEY uk_chat_member (room_id,user_id), INDEX idx_chat_members_user (tenant_id,user_id)
);
CREATE TABLE IF NOT EXISTS chat_messages (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, room_id BINARY(16) NOT NULL, sender_id BINARY(16) NOT NULL,
 content VARCHAR(2000) NOT NULL, created_at TIMESTAMP NOT NULL, INDEX idx_chat_messages_room (tenant_id,room_id,created_at)
);
CREATE TABLE IF NOT EXISTS sos_requests (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, requested_by BINARY(16) NOT NULL,
 message VARCHAR(1000) NOT NULL, created_at TIMESTAMP NOT NULL, INDEX idx_sos_user (tenant_id,requested_by,created_at)
);
CREATE TABLE IF NOT EXISTS service_providers (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, owner_id BINARY(16) NOT NULL, name VARCHAR(160) NOT NULL,
 category VARCHAR(80) NOT NULL, contact VARCHAR(500) NOT NULL, rating DECIMAL(3,2) NOT NULL,
 approved BOOLEAN NOT NULL, created_at TIMESTAMP NOT NULL, INDEX idx_services_search (tenant_id,approved,category,rating)
);
CREATE TABLE IF NOT EXISTS car_pool_rides (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, driver_id BINARY(16) NOT NULL, origin VARCHAR(160) NOT NULL,
 destination VARCHAR(160) NOT NULL, departure_at TIMESTAMP NOT NULL, seat_capacity INT NOT NULL, seats_available INT NOT NULL,
 status VARCHAR(20) NOT NULL, created_at TIMESTAMP NOT NULL, INDEX idx_car_pool_search (tenant_id,status,departure_at)
);
CREATE TABLE IF NOT EXISTS car_pool_passengers (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, ride_id BINARY(16) NOT NULL, passenger_id BINARY(16) NOT NULL,
 joined_at TIMESTAMP NOT NULL, UNIQUE KEY uk_car_pool_passenger (ride_id,passenger_id)
);
CREATE TABLE IF NOT EXISTS reward_catalog (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, name VARCHAR(160) NOT NULL,
 points_cost INT NOT NULL, active BOOLEAN NOT NULL, INDEX idx_reward_catalog_tenant (tenant_id,active)
);
CREATE TABLE IF NOT EXISTS reward_point_ledger (
 id BINARY(16) PRIMARY KEY, tenant_id BINARY(16) NOT NULL, user_id BINARY(16) NOT NULL, type VARCHAR(10) NOT NULL,
 points INT NOT NULL, source_type VARCHAR(60) NOT NULL, source_key VARCHAR(160) NOT NULL,
 idempotency_key VARCHAR(160) NOT NULL, description VARCHAR(200) NOT NULL, created_at TIMESTAMP NOT NULL,
 UNIQUE KEY uk_reward_source (tenant_id,user_id,source_key),
 UNIQUE KEY uk_reward_idempotency (tenant_id,user_id,idempotency_key),
 INDEX idx_reward_ledger_user (tenant_id,user_id,created_at)
);
