CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

-- Seed Demo Athlete account (credentials: demo@pulseforge.dev / demo123)
INSERT INTO users (id, name, email, password_hash, created_at) VALUES (
    '00000000-0000-0000-0000-000000000001',
    'Claudio · Demo Athlete',
    'demo@pulseforge.dev',
    '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    CURRENT_TIMESTAMP
);

ALTER TABLE workouts
    ADD COLUMN user_id UUID DEFAULT '00000000-0000-0000-0000-000000000001' NOT NULL;

ALTER TABLE workouts
    ADD CONSTRAINT fk_workouts_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE;

CREATE INDEX idx_workouts_user_id ON workouts (user_id);

ALTER TABLE workout_sessions
    ADD COLUMN user_id UUID DEFAULT '00000000-0000-0000-0000-000000000001' NOT NULL;

ALTER TABLE workout_sessions
    ADD CONSTRAINT fk_workout_sessions_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE;

CREATE INDEX idx_workout_sessions_user_id ON workout_sessions (user_id);
