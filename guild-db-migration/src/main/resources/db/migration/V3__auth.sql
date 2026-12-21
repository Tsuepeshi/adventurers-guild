CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('WORKER', 'ADVENTURER')),
    hero_id BIGINT UNIQUE REFERENCES heroes(id) ON DELETE SET NULL
);

CREATE INDEX idx_users_login ON users (login);

INSERT INTO users (login, password_hash, role, hero_id) VALUES
    ('worker',
     'pbkdf2$120000$z/ZohrwJs7kgDJ+kfbYWsw==$GM+M4o7upAXvLXmY8+Z/SmSGQNm1TrdXHQRR7JpOpfE=',
     'WORKER',
     NULL),
    ('adventurer',
     'pbkdf2$120000$w6w8maq1K/D97Jf1iRLqZw==$gwRUOs2i98y8FGjSbFWb7wZY5V3HkzS0sevHefo89qE=',
     'ADVENTURER',
     (SELECT id FROM heroes ORDER BY id LIMIT 1))
ON CONFLICT (login) DO NOTHING;
