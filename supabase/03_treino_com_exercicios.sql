begin;

create or replace function public.salvar_treino_com_exercicios(
    p_id uuid,
    p_nome text,
    p_categoria text,
    p_duracao_minutos integer,
    p_exercicios jsonb
)
returns void
language plpgsql
security invoker
set search_path = ''
as $$
begin
    if auth.uid() is null then
        raise exception 'Sessão necessária' using errcode = '42501';
    end if;

    if p_exercicios is null or jsonb_typeof(p_exercicios) <> 'array' then
        raise exception 'Lista de exercícios inválida' using errcode = '22023';
    end if;

    insert into public.treinos (id, user_id, nome, categoria, quantidade_exercicios, duracao_minutos)
    values (p_id, auth.uid(), p_nome, p_categoria, jsonb_array_length(p_exercicios), p_duracao_minutos)
    on conflict (id) do nothing;

    if not found then
        if exists (select 1 from public.treinos where id = p_id and user_id = auth.uid()) then
            return;
        end if;
        raise exception 'Treino indisponível' using errcode = '42501';
    end if;

    insert into public.treino_exercicios (treino_id, exercicio_id, series, repeticoes)
    select p_id, vinculo.exercicio_id, vinculo.series, vinculo.repeticoes
    from jsonb_to_recordset(p_exercicios) as vinculo(exercicio_id uuid, series integer, repeticoes integer);
end;
$$;

revoke execute on function public.salvar_treino_com_exercicios(uuid, text, text, integer, jsonb)
    from public, anon;
grant execute on function public.salvar_treino_com_exercicios(uuid, text, text, integer, jsonb)
    to authenticated;

commit;
