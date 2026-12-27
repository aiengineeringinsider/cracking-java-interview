create table account (
    name     text primary key,
    currency char(3) not null,
    cents    bigint not null default 0 check (cents >= 0)
);
create table transfer (
    id       uuid primary key,
    reverses uuid references transfer,
    time     timestamptz not null default now()
);
create table entry (
    transfer uuid references transfer,
    account  text references account,
    cents    bigint not null check (cents <> 0),
    primary key (transfer, account)
);
create index entry_account on entry (account, transfer);
-- main query
select cents from account where name = 'anna';
