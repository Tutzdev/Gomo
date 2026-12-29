-- A página que espera o Pix pergunta por este checkout; sem isto, quem já é Premium e renova nunca veria a confirmação.
ALTER TABLE billing_checkouts ADD COLUMN paid_at TIMESTAMPTZ;
