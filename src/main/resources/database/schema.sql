CREATE TABLE IF NOT EXISTS details (
    id INT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    length_mm INT,
    diameter_main_mm INT,
    num_journals INT,
    num_cams INT,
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

INSERT INTO details VALUES
    (1, 'Camshaft 1AZ-FE', 'Toyota 1AZ-FE camshaft',
    475, 26, 5, 8, 6, 58, '{"notes": "Typical AZ-series camshaft"}'),

    (2, 'Crankshaft 1AZ-FE', 'Toyota 1AZ-FE crankshaft',
    620, 48, 5, 0, 10, 60, '{"notes": "Forged steel crankshaft for AZ-series engines"}'),

    (3, 'Gear Shaft', 'Simple gear shaft used for transmission mechanisms',
    300, 32, 2, 0, 4, 50, '{"notes": "Basic training part with gear teeth"}');

INSERT INTO equipment VALUES
    (1, 'CNC Lathe', 'Lathe',
    150, 0.25, 2, 15, 0.9, '{"model": "CNC Lathe"}'),

    (2, '5-axis Mill', 'Milling',
    100, 0.1, 1, 12, 0.85, '{"model": "5-axis Mill"}'),

    (3, 'Drill Center', 'Drilling',
    50, 0.05, 0.5, 5, 0.8, '{"model": "Drill Center"}'),

    (4, 'Induction Hardening Unit', 'HeatTreatment',
    NULL, NULL, NULL, 20, 0.95, '{"method": "Induction Hardening"}'),

    (5, 'Grinding Machine', 'Grinding',
    NULL, 0.02, NULL, 10, 0.9, '{"wheel_speed": 35}'),

    (6, 'QC Station', 'QualityControl',
    NULL, NULL, NULL, NULL, 1, '{"method": "Final QC"}');
