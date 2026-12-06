-- Entrar com o Google: o "sub" do Google identifica a conta (o e-mail pode mudar lá) e a foto vem a cada login.
-- Contas criadas pelo Google não têm senha própria até a pessoa criar uma em "Esqueci minha senha".
ALTER TABLE app_users ADD COLUMN google_subject VARCHAR(255);
ALTER TABLE app_users ADD COLUMN picture_url VARCHAR(2048);
ALTER TABLE app_users ADD COLUMN has_password BOOLEAN NOT NULL DEFAULT TRUE;

CREATE UNIQUE INDEX uq_app_users_google_subject ON app_users(google_subject) WHERE google_subject IS NOT NULL;
