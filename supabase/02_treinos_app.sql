begin;

-- Compatibilidade com as duas versões da tabela que foram propostas para o app.
alter table public.treinos
    add column if not exists quantidade_exercicios integer not null default 0
        check (quantidade_exercicios >= 0),
    add column if not exists duracao_minutos integer check (duracao_minutos > 0);

do $$
begin
    if exists (
        select 1
        from information_schema.columns
        where table_schema = 'public' and table_name = 'treinos' and column_name = 'duracao'
    ) then
        execute $sql$
            update public.treinos
            set duracao_minutos = substring(trim(duracao) from '^[0-9]{1,9}')::integer
            where duracao_minutos is null
              and trim(duracao) ~* '^[1-9][0-9]{0,8}([[:space:]]*(min|minutos?))?$'
        $sql$;

        -- Preserve o texto antigo e permita novos registros com duração em minutos.
        execute 'alter table public.treinos alter column duracao drop not null';
    end if;
end;
$$;

commit;
