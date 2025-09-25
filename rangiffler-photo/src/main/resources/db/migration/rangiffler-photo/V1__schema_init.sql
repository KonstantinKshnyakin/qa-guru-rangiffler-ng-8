create extension if not exists "uuid-ossp";

create table if not exists "photo"
(
    id                      UUID        default uuid_generate_v4(),
    user_id                 UUID        not null,
    country_code            varchar(2)  not null,
    description             varchar(255),
    photo                   bytea,
    created_date            timestamp   not null default now(),
    primary key (id),
    constraint chk_country_code_two_letters check (country_code ~ '^[a-z]{2}$')
);

create table if not exists "like"
(
    user_id                 UUID        not null,
    photo_id                UUID        not null,
    created_date            timestamp   not null default now(),
    primary key (user_id, photo_id),
    constraint ph_like_photo_id foreign key (photo_id) references "photo" (id)
);

create table if not exists "statistic"
(
    user_id                 UUID        not null,
    country_code            varchar(2)  not null,
    count                   int         not null,
    primary key (user_id, country_code)
);