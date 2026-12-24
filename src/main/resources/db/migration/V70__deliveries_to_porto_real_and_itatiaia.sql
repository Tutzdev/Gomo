INSERT INTO cities (id, state_id, name) VALUES
    ('2cc770d3-b6fd-4f35-85fe-20651d775029', 'db879b15-eb27-49db-bb00-b724a6032c8e', 'Porto Real'),
    ('de8bb66a-910d-4baa-8c00-be23f0ab6c5f', 'db879b15-eb27-49db-bb00-b724a6032c8e', 'Itatiaia');

-- A loja nasce na coleta, então a entrega aponta para a fonte e a referência dela, e não para o id.
CREATE TABLE store_delivery_areas (
    source_code VARCHAR(80) NOT NULL,
    source_reference VARCHAR(2048) NOT NULL,
    city_id UUID NOT NULL REFERENCES cities(id) ON DELETE RESTRICT,
    delivery_days VARCHAR(160) CHECK (btrim(delivery_days) <> ''),
    verified_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (source_code, source_reference, city_id)
);

INSERT INTO store_delivery_areas (source_code, source_reference, city_id, delivery_days, verified_at) VALUES
    ('estrela_quatis_catalog', 'mercafacil:1', '2cc770d3-b6fd-4f35-85fe-20651d775029',
     'De segunda a sábado; em Bulhões e Parque Mariana, de terça a sexta', '2026-12-24T21:20:00Z'),
    ('atacadao_reviewed_flyers', 'atacadao:store:207', 'de8bb66a-910d-4baa-8c00-be23f0ab6c5f',
     NULL, '2026-12-24T21:20:00Z');

CREATE VIEW store_deliveries AS
SELECT store.id AS store_id, area.city_id, area.delivery_days
FROM store_delivery_areas area
JOIN data_sources source ON source.code = area.source_code
JOIN stores store ON store.source_id = source.id AND store.source_reference = area.source_reference
WHERE store.city_id <> area.city_id;
