begin;

grant delete on public.treinos to authenticated;

drop policy if exists "Excluir os próprios treinos" on public.treinos;
create policy "Excluir os próprios treinos"
on public.treinos for delete to authenticated
using (user_id = (select auth.uid()));

-- A chave estrangeira de treino_exercicios remove os vínculos por ON DELETE CASCADE.
-- Os exercícios do catálogo permanecem disponíveis para outros treinos.

commit;
