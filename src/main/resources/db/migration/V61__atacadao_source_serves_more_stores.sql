-- O mesmo catálogo online do Atacadão passa a atender mais de uma loja, e o produto é compartilhado entre elas.
-- "Retirada na unidade São Geraldo" não vale para quem compara preços em Resende.
UPDATE data_sources
SET name = 'E-commerce público Atacadão'
WHERE code = 'atacadao_online';

UPDATE products
SET description = NULL
WHERE description = 'Preço do canal online; retirada na unidade São Geraldo.';
