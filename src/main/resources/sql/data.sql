INSERT INTO users (first_name, last_name, username, password, is_active) VALUES
('Alice', 'Smith', 'Alice.Smith', '$2a$12$4.BIG0aEwSwYyyQ6gd249ObOaVKBY9/eRtntjzGqTxIeBWLhDnI8G', true),
('Bob', 'Johnson', 'Bob.Johnson', '$2a$12$wVz13vAcmnCX.G1a2GG7uem8hgZmrXpVBE4OMu9ObI3JdqIl.q6Cu', true),
('Charlie', 'Lee', 'Charlie.Lee', '$2a$12$UUPdrjxG0i7DAK9hyW8vdeKBEypW92R4VrE5Bkpbrh3oiBLeFdCxu', true),
('Diana', 'Miller', 'Diana.Miller', '$2a$12$4eI4k9ITwPQ1Ap.QSouTieGm/yokYMnVwHhSDJJRxZlLK0pU1mLta', true),
('Ethan', 'Brown', 'Ethan.Brown', '$2a$12$/O.L9eQ8owQCOJaU5XnMXes4Ll9/Uv.7YYE4RH3A1PS1LP8JRZ4si', false),
('Fiona', 'Davis', 'Fiona.Davis', '$2a$12$K6ofLCIR8v2TbbrEGQKo.OWzCoR5.3lIRP7bc7PCpBgYys/45cfDu', true),
('George', 'Wilson', 'George.Wilson', '$2a$12$1NtDasz8bYweKfHOF2TtFOiO8UG/V.0t82qpWi2mAR3KuK805hbQm', true),
('Hannah', 'Moore', 'Hannah.Moore', '$2a$12$D8tAy23gzrryI.yQSUX5be.febaCpX35ZvpwpaVqLSHzD.UJ3AQ2e', true),
('Ian', 'Taylor', 'Ian.Taylor', '$2a$12$bZ70i.USEl5yYyUcBbKTrOYgSuZUppe5FOXibRPsXG6N36Hg55vvS', true),
('Julia', 'Anderson', 'Julia.Anderson', '$2a$12$BSzpyhOvfAcGjNq7SDk0BuGHKEv2ni84dAgMObGTneLLW32xtexUm', true);


INSERT INTO training_type (name) VALUES
                     ('YOGA'),
                     ('STRENGTH'),
                     ('CARDIO'),
                     ('CROSSFIT'),
                     ('STRETCHING');

INSERT INTO trainees (id, date_of_birth, address) VALUES
      (1, '1995-04-23', '123 Maple Street'),
      (4, '1990-07-12', '456 Oak Avenue'),
      (5, '1988-11-30', '789 Pine Road'),
      (8, '2001-01-15', '321 Birch Blvd'),
      (10, '1997-09-20', '654 Cedar Lane');


INSERT INTO trainers (id, type_id) VALUES
                       (2, 1),
                       (3, 2),
                       (6, 3),
                       (7, 4),
                       (9, 5);


INSERT INTO trainees_trainers (trainee_id, trainer_id) VALUES
                   (1, 2),
                   (1, 3),
                   (4, 6),
                   (5, 7),
                   (8, 9),
                   (10, 2),
                   (10, 7);


INSERT INTO trainings (trainee_id, trainer_id, name, type_id, date, duration) VALUES
  ( 1, 2, 'Morning Yoga Basics', 1, '2025-07-01', 60),
  ( 1, 3, 'Evening Strength Training', 2, '2025-07-02', 90),
  ( 4, 6, 'Cardio Blast', 3, '2025-07-03', 45),
  ( 5, 7, 'Pilates Intermediate', 4, '2025-07-04', 50),
  ( 8, 9, 'CrossFit Challenge', 5, '2025-07-05', 75),
  ( 10, 2, 'Yoga Advanced', 1, '2025-07-06', 60),
  ( 10, 7, 'Pilates Basics', 4, '2025-07-07', 50);
