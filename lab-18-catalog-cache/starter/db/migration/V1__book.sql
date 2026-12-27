create table book (
    isbn  text primary key,
    title text   not null,
    cents bigint not null
);

insert into book
select 'book-' || n, 'Book number ' || n, 500 + n from generate_series(1, 5000) n;
