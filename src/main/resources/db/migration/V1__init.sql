CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    patronymic VARCHAR(50),
    role VARCHAR(20) NOT NULL
);

CREATE TABLE study_groups (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(10) UNIQUE NOT NULL,
    teacher_id BIGINT NOT NULL REFERENCES users(id)
);

CREATE TABLE group_students (
    group_id BIGINT NOT NULL REFERENCES study_groups(id),
    student_id BIGINT NOT NULL REFERENCES users(id),
    PRIMARY KEY (group_id, student_id)
);

CREATE TABLE lessons (
    id BIGSERIAL PRIMARY KEY,
    study_group_id BIGINT NOT NULL REFERENCES study_groups(id),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    late_threshold_minutes INT DEFAULT 5
);

CREATE TABLE attendances (
    id BIGSERIAL PRIMARY KEY,
    lesson_id BIGINT NOT NULL REFERENCES lessons(id),
    student_id BIGINT NOT NULL REFERENCES users(id),
    status VARCHAR(20) NOT NULL,
    scan_time TIMESTAMP,
    UNIQUE(lesson_id, student_id)
);