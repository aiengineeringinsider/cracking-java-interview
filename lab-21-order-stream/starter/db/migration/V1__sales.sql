create table processed (event_id uuid primary key);
create table sales (isbn text primary key, sold int not null);
create table order_steps (nr bigserial primary key, order_id text not null, step text not null);
