CREATE TABLE users(
    id bigint primary key auto_increment,
    name varchar(100) not null,
    email varchar(100) unique  not null,
    type varchar(20) not null
);