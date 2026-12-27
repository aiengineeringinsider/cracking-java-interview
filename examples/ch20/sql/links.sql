create table link (
    code     text primary key,
    address  text not null check (length(address) <= 2000),
    owner    bigint not null,
    end_date timestamptz,
    blocked  boolean not null default false
);
-- main query
select address from link where code = 'lr7pWzj' and not blocked and (end_date is null or end_date > now());
