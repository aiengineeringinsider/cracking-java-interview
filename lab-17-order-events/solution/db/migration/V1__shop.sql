create table orders (
    id   uuid primary key,
    isbn text not null
);

-- Events that the broker does not have yet
create table outbox (
    id   bigint generated always as identity primary key,
    type text not null,
    body text not null
);

-- Events that the sales counter knows already
create table processed (
    event uuid primary key
);

create table sales (
    isbn   text primary key,
    copies int  not null
);
