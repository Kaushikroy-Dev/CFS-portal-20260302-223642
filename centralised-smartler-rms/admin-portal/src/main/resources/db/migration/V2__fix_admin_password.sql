-- Fix admin user password to correct BCrypt hash for 'admin123'
UPDATE users
SET password = '$2a$10$02XiMJpDOpFJix33t87KJea5px/FXx79DvwZ4hCmPjoffqf7bR7Ru'
WHERE email = 'admin@example.com';
