create table if not exists products (
    id bigserial primary key,
    source_id bigint unique,
    title text not null,
    handle text not null,
    vendor text,
    featured boolean not null default false,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now()
);

create table if not exists product_variants (
    id bigserial primary key,
    product_id bigint not null references products(id) on delete cascade,
    source_id bigint unique,
    title text not null,
    sku text,
    price numeric(12, 2),
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now()
);

create index if not exists idx_product_variants_product on product_variants(product_id);
