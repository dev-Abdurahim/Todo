create table if not exists users(
    id serial primary key,
    username varchar(50) unique not null,
    password varchar(100) not null,
    role varchar(20) not null
);
create table if not exists todos(
    id serial primary key,
    title varchar(50) not null,
    description text,
    image_path varchar(255),
    user_id integer not null,
    completed boolean not null default false,
    foreign key (user_id) references users(id) on delete cascade
);

INSERT INTO users (username, password, role) VALUES ('admin', '$2a$10$...hash...', 'ROLE_ADMIN');
INSERT INTO users (username, password, role) VALUES ('user1', '$2a$10$...hash...', 'ROLE_USER');

INSERT INTO todos (title, description, image_path, user_id, completed)
VALUES ('Birinchi TODO', 'Tavsif', NULL, 1, FALSE);  -- user_id=1 (admin), bajarilmagan
INSERT INTO todos (title, description, image_path, user_id, completed)
VALUES ('Ikkinchi TODO', 'Boshqa tavsif', 'uploads/test.jpg', 2, TRUE);  -- user_id=2 (user1), bajarilgan