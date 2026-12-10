CREATE TABLE Users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('admin','officer','citizen','supervisor','worker'),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE Assets (
    asset_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    category ENUM('road','streetlight','bridge','park',
    'drain','pipeline','building'),
    location_lat DECIMAL(10,7),
    location_lng DECIMAL(10,7),
    condition_status ENUM('good','fair','poor','critical'),
    photo_url VARCHAR(255),
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES Users(user_id)
);

CREATE TABLE Reports (
    report_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    asset_id BIGINT NULL,
    description TEXT,
    category VARCHAR(100),
    location_lat DECIMAL(10,7),
    location_lng DECIMAL(10,7),
    photo_url VARCHAR(255),
    status ENUM('reported','under_review','assigned',
    'in_progress','completed','verified'),
    priority ENUM('low','medium','high','critical'),
    reported_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (asset_id) REFERENCES Assets(asset_id),
    FOREIGN KEY (reported_by) REFERENCES Users(user_id)
);

CREATE TABLE Workers (
    worker_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    department VARCHAR(100),
    contact VARCHAR(20),
    availability VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES Users(user_id)
);

CREATE TABLE WorkOrders (
    work_order_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    report_id BIGINT,
    worker_id BIGINT,
    priority ENUM('low','medium','high','critical'),
    due_date DATE,
    assigned_by BIGINT,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (report_id) REFERENCES Reports(report_id),
    FOREIGN KEY (worker_id) REFERENCES Workers(worker_id),
    FOREIGN KEY (assigned_by) REFERENCES Users(user_id)
);

CREATE TABLE StatusHistory (
    history_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    report_id BIGINT,
    status VARCHAR(50),
    updated_by BIGINT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    FOREIGN KEY (report_id) REFERENCES Reports(report_id),
    FOREIGN KEY (updated_by) REFERENCES Users(user_id)
);