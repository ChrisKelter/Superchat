-- test departments
insert into department (id, name) values (-1, 'accounting');
insert into department (id, name) values (-2, 'purchasing');
insert into department (id, name) values (-3, 'administrative accounting');

-- Random Testusers generated on https://www.generatedata.com/
insert into user (username,enabled,first_name,last_name,password) values ('BasilPotter','true','Basil','Potter','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('AprilCross','true','April','Cross','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('KeelieTorres','true','Keelie','Torres','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('AlmaRodgers','true','Alma','Rodgers','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('GarethFrost','true','Gareth','Frost','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('ChelseaRose','true','Chelsea','Rose','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('LevPena','true','Lev','Pena','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('RaymondEspinoza','true','Raymond','Espinoza','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('MollieCaldwell','true','Mollie','Caldwell','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('NathanMccoy','true','Nathan','Mccoy','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S');
Insert into user_user_role select username, 'CHANNEL_EDITOR' from user;

insert into user (username,enabled,first_name,last_name,password) values ('MageeJuarez','true','Magee','Juarez','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('BritanneyMorrison','true','Britanney','Morrison','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('HamiltonOchoa','true','Hamilton','Ochoa','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('JamalFletcher','true','Jamal','Fletcher','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('KennethMueller','true','Kenneth','Mueller','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('DesireeStone','true','Desiree','Stone','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('OscarJohnston','true','Oscar','Johnston','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('DoraRuiz','true','Dora','Ruiz','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('AkeemMelton','true','Akeem','Melton','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('DorisRusso','true','Doris','Russo','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S');
insert into user (username,enabled,first_name,last_name,password) values ('CadmanHammond','true','Cadman','Hammond','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('DevinCarroll','true','Devin','Carroll','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('CallumFarrell','true','Callum','Farrell','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('AlexandraMccarty','true','Alexandra','Mccarty','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('JarrodVelazquez','true','Jarrod','Velazquez','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('CarissaMarquez','true','Carissa','Marquez','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('RhondaWhitfield','true','Rhonda','Whitfield','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('BrettHoover','true','Brett','Hoover','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('TigerMontoya','true','Tiger','Montoya','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('ColtonTanner','true','Colton','Tanner','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S');
insert into user (username,enabled,first_name,last_name,password) values ('HiramIrwin','true','Hiram','Irwin','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('KieranCarrillo','true','Kieran','Carrillo','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('MalcolmClements','true','Malcolm','Clements','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('MadesonWarren','true','Madeson','Warren','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('NeveCantrell','true','Neve','Cantrell','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('UrsaMartinez','true','Ursa','Martinez','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('BriannaBurks','true','Brianna','Burks','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('JinGiles','true','Jin','Giles','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('ColinMerritt','true','Colin','Merritt','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S'),('FritzTyson','true','Fritz','Tyson','$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S');
insert into user_user_role select username, 'USER' from user;

-- insert users
insert into user (username, password, first_name, last_name, enabled, email, email_property, department_id, office, phone, update_date, create_date) values ('admin', '$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S', 'Admin', 'Istrator', 1, 'admin@kelter.at', 'WEEKLY', -1, '3N04', '+33 44 55 655', now(), now());
insert into user_user_role values ('admin', 'ADMIN');
insert into user_user_role values ('admin', 'CHANNEL_EDITOR');
insert into user_user_role values ('admin', 'USER');
insert into user (username, password, first_name, last_name, enabled, email, email_property, department_id, office, phone, update_date, create_date) values ('user1', '$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S', 'Max', 'Mustermann', 1, 'user1@kelter.at', 'DAILY', -2, '3M04', '+33 44 55 656', now(), now());
insert into user_user_role values ('user1', 'CHANNEL_EDITOR');
insert into user_user_role values ('user1', 'USER');
insert into user (username, password, first_name, last_name, enabled, email, email_property, department_id, office, phone, update_date, create_date) values ('user2', '$2a$10$UAX93rcb0ux.UfkSUL8wOOKqIxzzV/oWRriGUT/tiwMjyFnRB4y3S', 'Susi', 'Kaufgern', 1, 'user2@kelter.at', 'NEVER', -3, '3S04', '+33 44 55 657', now(), now());
insert into user_user_role values ('user2', 'USER');

-- insert disabled user for tests
insert into user (username, password, enabled) VALUES ('disabled_user', 'passwd', false)

-- insert all users to auth_user table
insert into auth_user select username from user

-- insert test data for password rest and refresh_token
insert into password_reset (user_username, token, expire_date) VALUES ('admin', 'testToken', '2022-12-30T00:38:54.840')
insert into refresh_token (token, user_username, expire_date) VALUES ('testRefreshToken', 'user2', '2022-12-30T00:38:54.840')
insert into refresh_token (token, user_username, expire_date) VALUES ('testRefreshTokenExpired', 'user1', '2012-12-30T00:38:54.840')

-- insert test logs
insert into log (id, event, create_date, log_message, username) values (-1, 'LOGIN', '2020-01-01 00:00:10', 'logged in', 'admin');
insert into log (id, event, create_date, log_message, username) values (-2, 'LOGIN', '2020-01-01 00:00:20', 'logged in', 'user1');
insert into log (id, event, create_date, log_message, username) values (-3, 'LOGIN', '2020-01-01 00:00:30', 'logged in', 'user2');

-- test tags
insert into tag (id, name, is_alias, alias_of) values (-1, '#test', false, 0)
insert into tag (id, name, is_alias, alias_of) values (-2, '#purchasing', false, 0)
insert into tag (id, name, is_alias, alias_of) values (-3, '#test1', true, -1)
insert into tag (id, name, is_alias, alias_of) values (-4, '#test2', true, -1)
insert into tag (id, name, is_alias, alias_of) values (-5, '#test3', true, -1)
insert into tag (id, name, is_alias, alias_of) values (-6, '#test4', true, -1)

-- systemSettings
insert into system_settings(id, max_upload_size) values (1, 100000);

insert into system_settings_supported_file_types(system_settings_id, supported_file_types) values (1, '.png');
insert into system_settings_supported_file_types(system_settings_id, supported_file_types) values (1, '.pdf');
insert into system_settings_supported_file_types(system_settings_id, supported_file_types) values (1, '.jpg');

insert into system_settings_chosen_file_types(system_settings_id, chosen_file_types) values (1, '.png');
insert into system_settings_chosen_file_types(system_settings_id, chosen_file_types) values (1, '.pdf');
insert into system_settings_chosen_file_types(system_settings_id, chosen_file_types) values (1, '.jpg');





