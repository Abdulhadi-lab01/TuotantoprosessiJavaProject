INSERT INTO details VALUES
                        (1, 'Camshaft 1AZ-FE', 'Toyota 1AZ-FE camshaft',
                         475, 26, 5, 1.8, 6, 58, '{"notes": "Typical AZ-series camshaft"}'),

                        (2, 'Crankshaft 1AZ-FE', 'Toyota 1AZ-FE crankshaft',
                         620, 48, 5, 2.5, 10, 60, '{"notes": "Forged steel crankshaft for AZ-series engines"}'),

                        (3, 'Gear Shaft', 'Simple gear shaft used for transmission mechanisms',
                         300, 32, 2, 1.6, 4, 50, '{"notes": "Basic training part with gear teeth"}');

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
