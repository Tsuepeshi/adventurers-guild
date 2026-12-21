INSERT INTO heroes (name, hero_class, level, gold, rank, experience, guild_id)
SELECT 'Линк', 'WARRIOR', 6, 320, 'D', 100, g.id
FROM guilds g
WHERE g.city = 'Каэр Морхен'
  AND NOT EXISTS (SELECT 1 FROM heroes WHERE name = 'Линк');

INSERT INTO heroes (name, hero_class, level, gold, rank, experience, guild_id)
SELECT 'Гарри Поттер', 'MAGE', 3, 40, 'D', 20, g.id
FROM guilds g
WHERE g.city = 'Штормград'
  AND NOT EXISTS (SELECT 1 FROM heroes WHERE name = 'Гарри Поттер');

INSERT INTO heroes (name, hero_class, level, gold, rank, experience, guild_id)
SELECT 'Леголас', 'ROGUE', 8, 580, 'B', 320, g.id
FROM guilds g
WHERE g.city = 'Штормград'
  AND NOT EXISTS (SELECT 1 FROM heroes WHERE name = 'Леголас');

INSERT INTO heroes (name, hero_class, level, gold, rank, experience, guild_id)
SELECT 'Лара Крофт', 'ROGUE', 6, 360, 'C', 180, g.id
FROM guilds g
WHERE g.city = 'Новиград'
  AND NOT EXISTS (SELECT 1 FROM heroes WHERE name = 'Лара Крофт');

INSERT INTO hero_skills (hero_id, skill_id)
SELECT h.id, s.id
FROM heroes h, skills s
WHERE h.name = 'Линк' AND s.name = 'Мастерство меча'
ON CONFLICT DO NOTHING;

INSERT INTO hero_skills (hero_id, skill_id)
SELECT h.id, s.id
FROM heroes h, skills s
WHERE h.name = 'Леголас' AND s.name = 'Скрытность'
ON CONFLICT DO NOTHING;

INSERT INTO hero_skills (hero_id, skill_id)
SELECT h.id, s.id
FROM heroes h, skills s
WHERE h.name = 'Лара Крофт' AND s.name = 'Алхимия'
ON CONFLICT DO NOTHING;

INSERT INTO trophies (name, rarity, estimated_value, owner_hero_id)
SELECT 'Щит Хайлиана', 'EPIC', 750, h.id
FROM heroes h
WHERE h.name = 'Линк'
  AND NOT EXISTS (SELECT 1 FROM trophies WHERE name = 'Щит Хайлиана');

INSERT INTO trophies (name, rarity, estimated_value, owner_hero_id)
SELECT 'Лук Галадриэли', 'EPIC', 850, h.id
FROM heroes h
WHERE h.name = 'Леголас'
  AND NOT EXISTS (SELECT 1 FROM trophies WHERE name = 'Лук Галадриэли');

INSERT INTO trophies (name, rarity, estimated_value, owner_hero_id)
SELECT 'Дневник исследователя', 'RARE', 180, h.id
FROM heroes h
WHERE h.name = 'Лара Крофт'
  AND NOT EXISTS (SELECT 1 FROM trophies WHERE name = 'Дневник исследователя');

INSERT INTO quests (title, rank, reward_gold, status, guild_id)
SELECT 'Тайна Туманного леса', 'D', 70, 'OPEN', g.id
FROM guilds g
WHERE g.city = 'Каэр Морхен'
  AND NOT EXISTS (SELECT 1 FROM quests WHERE title = 'Тайна Туманного леса');

INSERT INTO quests (title, rank, reward_gold, status, guild_id)
SELECT 'Погоня за Ковчегом', 'B', 450, 'OPEN', g.id
FROM guilds g
WHERE g.city = 'Штормград'
  AND NOT EXISTS (SELECT 1 FROM quests WHERE title = 'Погоня за Ковчегом');

INSERT INTO quests (title, rank, reward_gold, status, guild_id)
SELECT 'Проклятие старой усадьбы', 'C', 180, 'OPEN', g.id
FROM guilds g
WHERE g.city = 'Новиград'
  AND NOT EXISTS (SELECT 1 FROM quests WHERE title = 'Проклятие старой усадьбы');
