create table notification (
    id      bigint generated always as identity primary key,
    event   uuid not null,
    person  bigint not null,
    channel text not null check (channel in ('mail', 'push', 'sms')),
    state   text not null default 'waiting',
    too_old timestamptz not null,
    unique (event, person, channel)
);
create table channel_setting (
    person  bigint,
    topic   text,
    channel text,
    allowed boolean not null,
    primary key (person, topic, channel)
);
-- main query
select allowed from channel_setting where person = 7 and topic = 'newsletter' and channel = 'mail';
