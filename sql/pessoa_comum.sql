-- O DataSeeder já roda este comando sozinho quando o backend sobe.
-- Se preferir, dá para rodar à mão no Supabase (SQL Editor).
--
-- O pedido de adoção feito pela pessoa comum ("Quero adotar") nasce sem responsável:
-- o responsável é quem analisar o pedido. O Hibernate (ddl-auto=update) cria colunas novas,
-- mas não tira o NOT NULL de uma coluna que já existe, por isso esse comando é manual.
ALTER TABLE adocao ALTER COLUMN responsavel_id DROP NOT NULL;

-- Quando a tabela adocao foi criada, o status PENDENTE ainda não existia no enum.
-- O Hibernate criou uma regra (CHECK) com os status antigos e não atualiza essa regra.
ALTER TABLE adocao DROP CONSTRAINT IF EXISTS adocao_status_check;
