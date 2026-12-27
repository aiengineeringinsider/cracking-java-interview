create table author (
    id   bigint generated always as identity primary key,
    name text   not null
);

create table book (
    id        bigint generated always as identity primary key,
    isbn      text   not null unique,
    title     text   not null,
    cents     bigint not null check (cents > 0),
    stock     int    not null check (stock >= 0),
    author_id bigint not null references author
);
create index book_author on book (author_id);      -- PostgreSQL does not make this index itself

create table customer (
    name  text   primary key,
    cents bigint not null check (cents >= 0)       -- The credit of the customer
);

create table purchase (
    id       bigint generated always as identity primary key,
    isbn     text   not null references book (isbn),
    customer text   not null references customer,
    quantity int    not null check (quantity > 0)
);
