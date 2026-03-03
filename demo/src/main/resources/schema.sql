-- CREATE TABLE IF NOT EXISTS users (
--     id  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
--     name VARCHAR(50) NOT NULL,
--     email VARVAHAR(255) NOT NULL,
--     role VARCHAR(25) NOT NULL,
--     UNIQUE(email)
-- );

create table if not exists users(username varchar_ignorecase(50) not null primary key,password varchar_ignorecase(500) not null,enabled boolean not null);
create table if not exists authorities (username varchar_ignorecase(50) not null,authority varchar_ignorecase(50) not null,constraint fk_authorities_users foreign key(username) references users(username));
create unique index if not exists ix_auth_username on authorities (username,authority);