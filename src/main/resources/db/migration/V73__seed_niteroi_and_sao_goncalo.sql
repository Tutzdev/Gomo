INSERT INTO cities (id, state_id, name) VALUES
    ('6e1c7b84-03af-4d59-b2c6-95f8ad107e43', 'db879b15-eb27-49db-bb00-b724a6032c8e', 'Niterói'),
    ('d27f4a90-61be-4c38-97d5-1ab3c8e6045f', 'db879b15-eb27-49db-bb00-b724a6032c8e', 'São Gonçalo');

INSERT INTO store_delivery_areas (source_code, source_reference, city_id, delivery_days, verified_at) VALUES
    ('prezunic_online', 'prezunic:store:prezunicb722', 'd27f4a90-61be-4c38-97d5-1ab3c8e6045f',
     NULL, '2027-01-01T04:30:00Z'),
    ('atacadao_reviewed_flyers', 'atacadao:store:681', '6e1c7b84-03af-4d59-b2c6-95f8ad107e43',
     NULL, '2027-01-01T04:30:00Z');
