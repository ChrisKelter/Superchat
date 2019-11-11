-- insert users
insert into user (username, password, first_name, last_name, enabled) values ('admin', '$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S', 'Admin', 'Istrator', 1);
insert into user_user_role values ('admin', 'ADMIN');
insert into user_user_role values ('admin', 'CHANNEL_EDITOR');
insert into user_user_role values ('admin', 'USER');
insert into user (username, password, first_name, last_name, enabled) values ('user1', '$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S', 'Max', 'Mustermann', 1);
insert into user_user_role values ('user1', 'CHANNEL_EDITOR');
insert into user_user_role values ('user1', 'USER');
insert into user (username, password, first_name, last_name, enabled) values ('user2', '$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S', 'Susi', 'Kaufgern', 1);
insert into user_user_role values ('user2', 'USER');
