create table follow (
    reader bigint,
    author bigint,
    primary key (reader, author)
);
create index follow_author on follow (author, reader);
create table post (
    id     bigint primary key,
    author bigint not null,
    text   text not null
);
create index post_author on post (author, id desc);
-- main query
select id from post where author = 7 and id < 1000 order by id desc limit 20;
