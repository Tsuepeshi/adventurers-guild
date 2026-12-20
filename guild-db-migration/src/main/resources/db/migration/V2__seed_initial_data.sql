INSERT INTO guilds (city, reputation) VALUES
    ('Штормград', 100),
    ('Новиград', 85);

INSERT INTO skills (name, category) VALUES
    ('Мастерство меча', 'COMBAT'),
    ('Огненный шар', 'MAGIC'),
    ('Скрытность', 'STEALTH');

INSERT INTO heroes (name, hero_class, level, gold, rank, experience, guild_id) VALUES
    ('Артур', 'WARRIOR', 5, 50, 'D', 0, 1),
    ('Мерлин', 'MAGE', 12, 50, 'C', 100, 2);

INSERT INTO hero_skills (hero_id, skill_id) VALUES
    (1, 1),
    (2, 2);

INSERT INTO quests (title, rank, reward_gold, status, guild_id) VALUES
    ('Зачистка подвала от крыс', 'D', 30, 'OPEN', 1),
    ('Охота на Древнего Дракона', 'A', 1500, 'OPEN', 2);
