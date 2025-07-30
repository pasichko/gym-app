INSERT INTO users (first_name, last_name, username, password, is_active) VALUES
 ('Alice', 'Smith', 'alice.smith', 'pass1', true),
 ('Bob', 'Johnson', 'bob.johnson', 'pass2', true),
 ('Charlie', 'Lee', 'charlie.lee', 'pass3', true),
 ('Diana', 'Miller', 'diana.miller', 'pass4', true),
 ('Ethan', 'Brown', 'ethan.brown', 'pass5', false),
 ('Fiona', 'Davis', 'fiona.davis', 'pass6', true),
 ('George', 'Wilson', 'george.wilson', 'pass7', true),
 ('Hannah', 'Moore', 'hannah.moore', 'pass8', true),
 ('Ian', 'Taylor', 'ian.taylor', 'pass9', true),
 ('Julia', 'Anderson', 'julia.anderson', 'pass10', true);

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
