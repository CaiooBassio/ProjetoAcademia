begin;

-- Se a tabela de treinos já foi criada, preserve suas colunas e registros.
create table if not exists public.treinos (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid()
        references auth.users(id) on delete cascade,
    nome text not null check (btrim(nome) <> ''),
    categoria text not null,
    quantidade_exercicios integer not null default 0 check (quantidade_exercicios >= 0),
    duracao_minutos integer not null check (duracao_minutos > 0),
    criado_em timestamptz not null default now()
);

alter table public.treinos enable row level security;
grant select, insert, update on public.treinos to authenticated;

drop policy if exists "Consultar os próprios treinos" on public.treinos;
create policy "Consultar os próprios treinos"
on public.treinos for select to authenticated
using (user_id = (select auth.uid()));

drop policy if exists "Cadastrar os próprios treinos" on public.treinos;
create policy "Cadastrar os próprios treinos"
on public.treinos for insert to authenticated
with check (user_id = (select auth.uid()));

drop policy if exists "Editar os próprios treinos" on public.treinos;
create policy "Editar os próprios treinos"
on public.treinos for update to authenticated
using (user_id = (select auth.uid()))
with check (user_id = (select auth.uid()));

create table public.exercicios (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid()
        references auth.users(id) on delete cascade,
    nome text not null check (btrim(nome) <> '')
);

create unique index exercicios_nome_unico_por_usuario
on public.exercicios (user_id, lower(btrim(nome)));

create table public.treino_exercicios (
    treino_id uuid not null references public.treinos(id) on delete cascade,
    exercicio_id uuid not null references public.exercicios(id),
    series integer check (series > 0),
    repeticoes integer check (repeticoes > 0),
    primary key (treino_id, exercicio_id)
);

create index treino_exercicios_exercicio_idx
on public.treino_exercicios (exercicio_id);

create table public.academias (
    id uuid primary key default gen_random_uuid(),
    nome text not null check (btrim(nome) <> ''),
    descricao text,
    endereco text,
    horarios text,
    contato text
);

alter table public.exercicios enable row level security;
alter table public.treino_exercicios enable row level security;
alter table public.academias enable row level security;

grant select, insert, update on public.exercicios to authenticated;
grant select on public.academias to authenticated;
grant select, insert, update, delete on public.treino_exercicios to authenticated;

create policy "Consultar os próprios exercícios"
on public.exercicios for select to authenticated
using (user_id = (select auth.uid()));

create policy "Cadastrar os próprios exercícios"
on public.exercicios for insert to authenticated
with check (user_id = (select auth.uid()));

create policy "Editar os próprios exercícios"
on public.exercicios for update to authenticated
using (user_id = (select auth.uid()))
with check (user_id = (select auth.uid()));

create policy "Consultar academias"
on public.academias for select to authenticated
using (true);

create policy "Gerenciar exercícios dos próprios treinos"
on public.treino_exercicios for all to authenticated
using (
    exists (
        select 1
        from public.treinos
        where treinos.id = treino_exercicios.treino_id
          and treinos.user_id = (select auth.uid())
    )
    and exists (
        select 1
        from public.exercicios
        where exercicios.id = treino_exercicios.exercicio_id
          and exercicios.user_id = (select auth.uid())
    )
);

commit;
