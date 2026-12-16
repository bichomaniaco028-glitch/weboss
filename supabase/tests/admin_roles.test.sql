begin;

select plan(6);

insert into auth.users (id, aud, role, email)
values
    ('00000000-0000-0000-0000-000000000001', 'authenticated', 'authenticated', 'user@example.test'),
    ('00000000-0000-0000-0000-000000000002', 'authenticated', 'authenticated', 'admin@example.test');

select is(
    (select role from public.user_roles where user_id = '00000000-0000-0000-0000-000000000001'),
    'user',
    'new accounts receive the user role'
);

update public.user_roles
set role = 'admin'
where user_id = '00000000-0000-0000-0000-000000000002';

set local role authenticated;
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-000000000001', true);

select is(
    (select count(*)::integer from public.user_roles),
    1,
    'regular users can only read their own role'
);
select is(public.is_admin(), false, 'regular users are not administrators');
select throws_ok(
    $$update public.user_roles set role = 'admin' where user_id = '00000000-0000-0000-0000-000000000001'$$,
    '42501',
    null,
    'regular users cannot promote themselves'
);

reset role;
set local role authenticated;
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-000000000002', true);

select is(
    (select count(*)::integer from public.user_roles),
    2,
    'administrators can read role assignments'
);
select is(public.is_admin(), true, 'the server-side role check recognizes administrators');

select * from finish();
rollback;
