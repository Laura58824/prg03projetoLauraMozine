-- Rodar UMA vez no Supabase (SQL Editor), depois de subir o backend com a versão nova.
--
-- O pedido de adoção feito pela pessoa comum ("Quero adotar") nasce sem responsável:
-- o responsável é quem analisar o pedido. O Hibernate (ddl-auto=update) cria colunas novas,
-- mas não tira o NOT NULL de uma coluna que já existe, por isso esse comando é manual.
ALTER TABLE adocao ALTER COLUMN responsavel_id DROP NOT NULL;
