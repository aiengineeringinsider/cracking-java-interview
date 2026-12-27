create table seat (
    event     bigint,
    seat      text,
    held_by   bigint,
    held_till timestamptz,
    sold_to   bigint,
    primary key (event, seat)
);
create table ticket (
    code    uuid primary key,
    event   bigint not null,
    seat    text not null,
    used_at timestamptz,
    unique (event, seat),
    foreign key (event, seat) references seat
);
-- main query
select seat from seat where event = 7 and sold_to is null and (held_till is null or held_till < now());
