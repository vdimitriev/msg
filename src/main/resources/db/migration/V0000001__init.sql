create table if not exists users
(
    id                              bigserial    not null primary key,
    email                           varchar(255) not null unique,
    name                            varchar(255) not null,
    google_id                       varchar(255) not null unique,
    created_at                      timestamp    not null default current_timestamp
);

create table if not exists posts
(
    id                              bigserial    not null primary key,
    title                           varchar(255) not null,
    content                         text         not null,
    author_id                       bigint       not null,
    author_name                     varchar(255) not null,
    created_at                      timestamp    not null default current_timestamp,
    updated_at                      timestamp    not null default current_timestamp,
    constraint fk_posts_author foreign key (author_id) references users(id)
);

create index idx_posts_author_id on posts(author_id);
create index idx_posts_created_at on posts(created_at);

