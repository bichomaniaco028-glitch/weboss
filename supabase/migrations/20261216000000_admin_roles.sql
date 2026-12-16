create table if not exists public.user_roles (
    user_id uuid primary key references auth.users (id) on delete cascade,
    role text not null default 'user' check (role in ('user', 'admin')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

alter table public.user_roles enable row level security;

revoke all on table public.user_roles from public, anon, authenticated;
grant select on table public.user_roles to authenticated;

create policy "Users can read their own role"
    on public.user_roles
    for select
    to authenticated
    using (user_id = (select auth.uid()));

create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select exists (
        select 1
        from public.user_roles
        where user_id = (select auth.uid())
          and role = 'admin'
    );
$$;

revoke all on function public.is_admin() from public, anon;
grant execute on function public.is_admin() to authenticated;

create policy "Admins can read roles"
    on public.user_roles
    for select
    to authenticated
    using ((select public.is_admin()));

create or replace function public.create_default_user_role()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    insert into public.user_roles (user_id, role)
    values (new.id, 'user')
    on conflict (user_id) do nothing;
    return new;
end;
$$;

revoke all on function public.create_default_user_role() from public, anon, authenticated;

drop trigger if exists on_auth_user_created_role on auth.users;
create trigger on_auth_user_created_role
    after insert on auth.users
    for each row execute function public.create_default_user_role();

insert into public.user_roles (user_id, role)
select id, 'user'
from auth.users
on conflict (user_id) do nothing;
