-- The plans behind the text about the filter in Chapter 24.
--   docker run -d --name pgx -e POSTGRES_PASSWORD=x pgvector/pgvector:pg18
--   docker exec -i pgx psql -U postgres -a < model-runs/filter-plans.sql
create extension vector;
create table vector_store(id bigint primary key, metadata json, embedding vector(16));
create function v(a float) returns vector immutable as $$
  select ('[' || cos(a) || ',' || sin(a) || repeat(',0', 14) || ']')::vector $$ language sql;
insert into vector_store select i, '{"audience":"staff"}', v(random() * 0.4) from generate_series(1, 60000) i;
insert into vector_store select 100000 + i, '{"audience":"customer"}', v(0.5 + i * 0.0001)
  from generate_series(1, 1000) i;
create index everybody on vector_store using hnsw (embedding vector_cosine_ops);
analyze vector_store;
select extversion from pg_extension where extname = 'vector';
create view search as select id from vector_store
  where metadata::jsonb @@ '$.audience == "customer"'::jsonpath order by embedding <=> v(0) limit 3;

-- 1. The index for all texts
explain (analyze, buffers off, timing off) select * from search;
-- 2. No index, so each row is compared
set enable_indexscan = off;
explain (analyze, buffers off, timing off) select * from search;
reset enable_indexscan;
-- 3. An index only for customers
create index for_customers on vector_store using hnsw (embedding vector_cosine_ops)
  where metadata::jsonb @@ '$.audience == "customer"'::jsonpath;
explain (analyze, buffers off, timing off) select * from search;
