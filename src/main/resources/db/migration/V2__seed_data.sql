-- Default thresholds per equipment type
-- values loosely based on typical oilfield operating ranges
INSERT INTO threshold_config (equipment_type, max_temperature, max_pressure, max_flow_rate)
VALUES
    ('PUMP',     120.0,  80.0, 45.0),
    ('PIPELINE', 100.0,  70.0, 60.0),
    ('TANK',      90.0,  50.0, 35.0);

-- Sample equipment for local dev / demo
INSERT INTO equipment (name, type, location, status)
VALUES
    ('Centrifugal Pump CP-04',  'PUMP',     'Well Pad 3 – North',        'ACTIVE'),
    ('Transfer Line TL-17',     'PIPELINE', 'Well Pad 3 – East header',  'ACTIVE'),
    ('Crude Storage T-09',      'TANK',     'Tank Farm B',               'ACTIVE'),
    ('Injection Pump IP-11',    'PUMP',     'Well Pad 7 – South',        'ACTIVE'),
    ('Export Line EL-02',       'PIPELINE', 'Metering station 2',        'ACTIVE');
