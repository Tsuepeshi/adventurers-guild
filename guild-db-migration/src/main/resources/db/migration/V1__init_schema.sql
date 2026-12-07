CREATE TABLE guilds (
    id BIGSERIAL PRIMARY KEY,
    city VARCHAR(100) NOT NULL,
    reputation INT NOT NULL DEFAULT 0
);

CREATE TABLE skills (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL
);

CREATE TABLE heroes (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    hero_class VARCHAR(30) NOT NULL CHECK (hero_class IN ('WARRIOR', 'MAGE', 'ROGUE', 'CLERIC')),
    level INT NOT NULL CHECK (level >= 1),
    gold INT NOT NULL DEFAULT 0 CHECK (gold >= 0),
    rank VARCHAR(10) NOT NULL DEFAULT 'D' CHECK (rank IN ('D', 'C', 'B', 'A', 'S')),
    experience INT NOT NULL DEFAULT 0 CHECK (experience >= 0),
    guild_id BIGINT NOT NULL REFERENCES guilds(id) ON DELETE CASCADE
);

CREATE TABLE hero_skills (
    hero_id BIGINT NOT NULL REFERENCES heroes(id) ON DELETE CASCADE,
    skill_id BIGINT NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    PRIMARY KEY (hero_id, skill_id)
);

CREATE TABLE quests (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    rank VARCHAR(10) NOT NULL CHECK (rank IN ('D', 'C', 'B', 'A', 'S')),
    reward_gold INT NOT NULL CHECK (reward_gold > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'IN_PROGRESS', 'COMPLETED')),
    guild_id BIGINT NOT NULL REFERENCES guilds(id) ON DELETE CASCADE
);

CREATE TABLE contracts (
    id BIGSERIAL PRIMARY KEY,
    hero_id BIGINT NOT NULL REFERENCES heroes(id) ON DELETE CASCADE,
    quest_id BIGINT NOT NULL REFERENCES quests(id) ON DELETE CASCADE,
    signed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE trophies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    rarity VARCHAR(20) NOT NULL CHECK (rarity IN ('COMMON', 'RARE', 'EPIC', 'LEGENDARY')),
    estimated_value INT NOT NULL CHECK (estimated_value >= 0),
    owner_hero_id BIGINT NOT NULL REFERENCES heroes(id) ON DELETE CASCADE
);
