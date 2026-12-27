create table job (
    id           bigint generated always as identity primary key,
    kind         text not null,
    data         jsonb not null default '{}',
    run_at       timestamptz not null,
    state        text not null default 'waiting',
    ticket       int not null default 0,
    tries        int not null default 0,
    leased_until timestamptz
);
create index job_next on job (run_at) where state = 'waiting';
-- main query
select id from job where state = 'waiting' and run_at <= now() order by run_at limit 20;
