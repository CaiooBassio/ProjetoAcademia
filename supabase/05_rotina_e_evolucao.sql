begin;

create table if not exists public.rotina_treinos (
    treino_id uuid not null references public.treinos(id) on delete cascade,
    dia_da_semana integer not null check (dia_da_semana between 1 and 7),
    primary key (treino_id, dia_da_semana)
);

create table if not exists public.treinos_realizados (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    treino_id uuid references public.treinos(id) on delete set null,
    nome_treino text not null,
    dia date not null,
    concluido_em timestamptz not null default now(),
    unique (treino_id, dia)
);

create index if not exists treinos_realizados_usuario_dia_idx
    on public.treinos_realizados (user_id, dia);

alter table public.rotina_treinos enable row level security;
alter table public.treinos_realizados enable row level security;

grant select, insert, delete on public.rotina_treinos to authenticated;
grant select, insert on public.treinos_realizados to authenticated;

drop policy if exists "Consultar a própria rotina" on public.rotina_treinos;
create policy "Consultar a própria rotina"
on public.rotina_treinos for select to authenticated
using (exists (select 1 from public.treinos t
    where t.id = treino_id and t.user_id = (select auth.uid())));

drop policy if exists "Cadastrar dias da própria rotina" on public.rotina_treinos;
create policy "Cadastrar dias da própria rotina"
on public.rotina_treinos for insert to authenticated
with check (exists (select 1 from public.treinos t
    where t.id = treino_id and t.user_id = (select auth.uid())));

drop policy if exists "Remover dias da própria rotina" on public.rotina_treinos;
create policy "Remover dias da própria rotina"
on public.rotina_treinos for delete to authenticated
using (exists (select 1 from public.treinos t
    where t.id = treino_id and t.user_id = (select auth.uid())));

drop policy if exists "Consultar as próprias conclusões" on public.treinos_realizados;
create policy "Consultar as próprias conclusões"
on public.treinos_realizados for select to authenticated
using (user_id = (select auth.uid()));

drop policy if exists "Registrar as próprias conclusões" on public.treinos_realizados;
create policy "Registrar as próprias conclusões"
on public.treinos_realizados for insert to authenticated
with check (user_id = (select auth.uid()) and exists (
    select 1 from public.treinos t
    where t.id = treino_id and t.user_id = (select auth.uid()) and t.nome = nome_treino
));

create or replace function public.salvar_dias_do_treino(p_treino_id uuid, p_dias integer[])
returns void
language plpgsql
security invoker
set search_path = ''
as $$
begin
    perform 1 from public.treinos
    where id = p_treino_id and user_id = auth.uid()
    for update;
    if not found then
        raise exception 'Treino indisponível' using errcode = '42501';
    end if;

    delete from public.rotina_treinos where treino_id = p_treino_id;
    insert into public.rotina_treinos (treino_id, dia_da_semana)
    select p_treino_id, dia from (select distinct unnest(p_dias) as dia) dias;
end;
$$;

create or replace function public.concluir_treino(p_treino_id uuid, p_dia date)
returns void
language plpgsql
security invoker
set search_path = ''
as $$
declare
    v_nome text;
begin
    select nome into v_nome from public.treinos
    where id = p_treino_id and user_id = auth.uid()
    for key share;
    if not found then
        raise exception 'Treino indisponível' using errcode = '42501';
    end if;

    insert into public.treinos_realizados (user_id, treino_id, nome_treino, dia)
    values (auth.uid(), p_treino_id, v_nome, p_dia)
    on conflict (treino_id, dia) do nothing;
end;
$$;

revoke execute on function public.salvar_dias_do_treino(uuid, integer[]) from public, anon;
grant execute on function public.salvar_dias_do_treino(uuid, integer[]) to authenticated;
revoke execute on function public.concluir_treino(uuid, date) from public, anon;
grant execute on function public.concluir_treino(uuid, date) to authenticated;

commit;
