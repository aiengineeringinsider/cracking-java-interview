create table conversation (
    id      bigint primary key,
    last_nr bigint not null default 0
);
create table member (
    conversation bigint references conversation,
    person       bigint,
    read_until   bigint not null default 0,
    primary key (conversation, person)
);
create table message (
    conversation bigint,
    nr           bigint,
    sender       bigint not null,
    sender_id    uuid not null,
    text         text not null,
    primary key (conversation, nr),
    unique (conversation, sender, sender_id)
);
-- main query
select nr, sender, text from message where conversation = 7 and nr > 41 order by nr limit 100;
