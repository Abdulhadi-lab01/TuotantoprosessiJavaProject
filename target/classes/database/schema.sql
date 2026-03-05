CREATE TABLE IF NOT EXISTS details (
    id INT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    length_mm INT,
    diameter_main_mm INT,
    num_journals INT,
    diff_coef DOUBLE,
    num_holes INT,
    hardness_hrc INT,
    extra JSON
    );

CREATE TABLE IF NOT EXISTS equipment (
    id INT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    cutting_speed DOUBLE,
    feed DOUBLE,
    depth_of_cut DOUBLE,
    power_of_cut DOUBLE,
    efficiency DOUBLE,
    extra JSON
    );

CREATE TABLE IF NOT EXISTS statistics (
    id SERIAL PRIMARY KEY,
    date TIMESTAMP NOT NULL DEFAULT NOW(),
    parts_count INT NOT NULL,
    scrap_count INT NOT NULL,
    avg_total_time DOUBLE PRECISION,
    efficiency DOUBLE PRECISION,
    equipment_stats JSON NOT NULL
);