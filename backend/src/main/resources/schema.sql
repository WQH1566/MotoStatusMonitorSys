CREATE TABLE IF NOT EXISTS `vehicle` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `vin` VARCHAR(50) NOT NULL UNIQUE,
    `plate_number` VARCHAR(20),
    `model` VARCHAR(100),
    `brand` VARCHAR(100),
    `owner_name` VARCHAR(100),
    `owner_phone` VARCHAR(20),
    `status` VARCHAR(20) DEFAULT 'ACTIVE',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `vehicle_data` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `vehicle_id` BIGINT NOT NULL,
    `speed` DECIMAL(8,2),
    `rpm` INT,
    `battery_level` DECIMAL(5,2),
    `water_temperature` DECIMAL(5,2),
    `fuel_level` DECIMAL(5,2),
    `latitude` DECIMAL(10,6),
    `longitude` DECIMAL(10,6),
    `timestamp` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`vehicle_id`) REFERENCES `vehicle`(`id`) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS `fault_code` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `vehicle_id` BIGINT NOT NULL,
    `code` VARCHAR(50) NOT NULL,
    `description` VARCHAR(255),
    `level` VARCHAR(20) DEFAULT 'WARNING',
    `status` VARCHAR(20) DEFAULT 'ACTIVE',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `resolved_at` TIMESTAMP NULL,
    FOREIGN KEY (`vehicle_id`) REFERENCES `vehicle`(`id`) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS `alarm` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `vehicle_id` BIGINT NOT NULL,
    `type` VARCHAR(50) NOT NULL,
    `message` VARCHAR(255),
    `level` VARCHAR(20) DEFAULT 'WARNING',
    `status` VARCHAR(20) DEFAULT 'ACTIVE',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `resolved_at` TIMESTAMP NULL,
    FOREIGN KEY (`vehicle_id`) REFERENCES `vehicle`(`id`) ON DELETE CASCADE
);

INSERT INTO `vehicle` (`vin`, `plate_number`, `model`, `brand`, `owner_name`, `owner_phone`) VALUES
('VIN001', '京A12345', 'CB650R', 'Honda', '张三', '13800138001'),
('VIN002', '京B67890', 'YZF-R3', 'Yamaha', '李四', '13800138002'),
('VIN003', '京C11111', 'ZX-6R', 'Kawasaki', '王五', '13800138003');
