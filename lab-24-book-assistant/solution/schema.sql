create table if not exists orders (
    number   text primary key,
    customer text not null,
    book     text not null,
    status   text not null
);
create table if not exists token_use (
    customer text,
    day      date,
    tokens   bigint not null,
    primary key (customer, day)
);
insert into orders values
    ('1001', 'anna', 'Effective Java', 'NEW'),
    ('1002', 'anna', 'Java Concurrency in Practice', 'SHIPPED'),
    ('2001', 'ben',  'Refactoring', 'NEW')
on conflict do nothing;
