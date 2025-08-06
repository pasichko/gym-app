DROP TABLE IF EXISTS trainees CASCADE;
DROP TABLE IF EXISTS trainers CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS training_type CASCADE;
DROP TABLE IF EXISTS trainings CASCADE;
DROP TABLE IF EXISTS trainees_trainers CASCADE;


CREATE TABLE training_type (
                               id BIGSERIAL PRIMARY KEY,
                               name VARCHAR(255) NOT NULL
);

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       first_name VARCHAR(255) NOT NULL,
                       last_name VARCHAR(255) NOT NULL,
                       username VARCHAR(255) NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       is_active BOOLEAN NOT NULL
);

CREATE TABLE trainees (
                          id BIGINT PRIMARY KEY REFERENCES users(id),
                          date_of_birth DATE,
                          address VARCHAR(255)
);

CREATE TABLE trainers (
                          id BIGINT PRIMARY KEY REFERENCES users(id),
                          type_id BIGINT REFERENCES training_type(id)
);



CREATE TABLE trainings (
                           id BIGSERIAL PRIMARY KEY,
                           trainee_id BIGINT REFERENCES trainees(id),
                           trainer_id BIGINT REFERENCES trainers(id),
                           name VARCHAR(255) NOT NULL,
                           type_id BIGINT REFERENCES training_type(id),
                           date DATE NOT NULL,
                           duration INTEGER NOT NULL
);

CREATE TABLE trainees_trainers (
                                   trainee_id BIGINT NOT NULL REFERENCES trainees(id),
                                   trainer_id BIGINT NOT NULL REFERENCES trainers(id),
                                   PRIMARY KEY (trainee_id, trainer_id)
);
