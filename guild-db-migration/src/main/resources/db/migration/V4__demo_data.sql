INSERT INTO guilds (city, reputation)
SELECT 'Штормград', 90
WHERE NOT EXISTS (SELECT 1 FROM guilds WHERE city = 'Штормград');

INSERT INTO guilds (city, reputation)
SELECT 'Новиград', 85
WHERE NOT EXISTS (SELECT 1 FROM guilds WHERE city = 'Новиград');

INSERT INTO skills (name, category)
SELECT 'Мастерство меча', 'COMBAT'
WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Мастерство меча');

INSERT INTO skills (name, category)
SELECT 'Огненный шар', 'MAGIC'
WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Огненный шар');

INSERT INTO skills (name, category)
SELECT 'Скрытность', 'STEALTH'
WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Скрытность');

INSERT INTO skills (name, category)
SELECT 'Алхимия', 'CRAFT'
WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Алхимия');

INSERT INTO skills (name, category)
SELECT 'Свет исцеления', 'SUPPORT'
WHERE NOT EXISTS (SELECT 1 FROM skills WHERE name = 'Свет исцеления');

INSERT INTO heroes (name, hero_class, level, gold, rank, experience, guild_id)
SELECT 'Геральт', 'WARRIOR', 10, 500, 'B', 120, g.id
FROM guilds g
WHERE g.city = 'Каэр Морхен'
  AND NOT EXISTS (SELECT 1 FROM heroes WHERE name = 'Геральт');

INSERT INTO heroes (name, hero_class, level, gold, rank, experience, guild_id)
SELECT 'Йеннифэр', 'MAGE', 9, 420, 'C', 100, g.id
FROM guilds g
WHERE g.city = 'Штормград'
  AND NOT EXISTS (SELECT 1 FROM heroes WHERE name = 'Йеннифэр');

INSERT INTO heroes (name, hero_class, level, gold, rank, experience, guild_id)
SELECT 'Лютик', 'CLERIC', 4, 120, 'D', 30, g.id
FROM guilds g
WHERE g.city = 'Новиград'
  AND NOT EXISTS (SELECT 1 FROM heroes WHERE name = 'Лютик');

INSERT INTO hero_skills (hero_id, skill_id)
SELECT h.id, s.id
FROM heroes h, skills s
WHERE h.name = 'Цири' AND s.name = 'Скрытность'
ON CONFLICT DO NOTHING;

INSERT INTO hero_skills (hero_id, skill_id)
SELECT h.id, s.id
FROM heroes h, skills s
WHERE h.name = 'Геральт' AND s.name IN ('Мастерство меча', 'Алхимия')
ON CONFLICT DO NOTHING;

INSERT INTO hero_skills (hero_id, skill_id)
SELECT h.id, s.id
FROM heroes h, skills s
WHERE h.name = 'Йеннифэр' AND s.name = 'Огненный шар'
ON CONFLICT DO NOTHING;

INSERT INTO hero_skills (hero_id, skill_id)
SELECT h.id, s.id
FROM heroes h, skills s
WHERE h.name = 'Лютик' AND s.name = 'Свет исцеления'
ON CONFLICT DO NOTHING;

INSERT INTO quests (title, rank, reward_gold, status, guild_id)
SELECT 'Зачистка подвала от крыс', 'D', 30, 'OPEN', g.id
FROM guilds g
WHERE g.city = 'Штормград'
  AND NOT EXISTS (SELECT 1 FROM quests WHERE title = 'Зачистка подвала от крыс');

INSERT INTO quests (title, rank, reward_gold, status, guild_id)
SELECT 'Пропавший караван', 'C', 120, 'OPEN', g.id
FROM guilds g
WHERE g.city = 'Штормград'
  AND NOT EXISTS (SELECT 1 FROM quests WHERE title = 'Пропавший караван');

INSERT INTO quests (title, rank, reward_gold, status, guild_id)
SELECT 'Охота на виверну', 'B', 400, 'OPEN', g.id
FROM guilds g
WHERE g.city = 'Новиград'
  AND NOT EXISTS (SELECT 1 FROM quests WHERE title = 'Охота на виверну');

INSERT INTO quests (title, rank, reward_gold, status, guild_id)
SELECT 'Охота на Древнего Дракона', 'A', 1500, 'OPEN', g.id
FROM guilds g
WHERE g.city = 'Новиград'
  AND NOT EXISTS (SELECT 1 FROM quests WHERE title = 'Охота на Древнего Дракона');

INSERT INTO quests (title, rank, reward_gold, status, guild_id)
SELECT 'Ночная стража у стен', 'D', 60, 'IN_PROGRESS', g.id
FROM guilds g
WHERE g.city = 'Каэр Морхен'
  AND NOT EXISTS (SELECT 1 FROM quests WHERE title = 'Ночная стража у стен');

INSERT INTO quests (title, rank, reward_gold, status, guild_id)
SELECT 'Тайник контрабандистов', 'C', 200, 'IN_PROGRESS', g.id
FROM guilds g
WHERE g.city = 'Новиград'
  AND NOT EXISTS (SELECT 1 FROM quests WHERE title = 'Тайник контрабандистов');

INSERT INTO contracts (hero_id, quest_id, signed_at, completed)
SELECT h.id, q.id, CURRENT_TIMESTAMP, FALSE
FROM heroes h, quests q
WHERE h.name = 'Геральт'
  AND q.title = 'Ночная стража у стен'
  AND NOT EXISTS (
      SELECT 1 FROM contracts c WHERE c.hero_id = h.id AND c.quest_id = q.id
  );

INSERT INTO contracts (hero_id, quest_id, signed_at, completed)
SELECT h.id, q.id, CURRENT_TIMESTAMP, FALSE
FROM heroes h, quests q
WHERE h.name = 'Йеннифэр'
  AND q.title = 'Тайник контрабандистов'
  AND NOT EXISTS (
      SELECT 1 FROM contracts c WHERE c.hero_id = h.id AND c.quest_id = q.id
  );

INSERT INTO trophies (name, rarity, estimated_value, owner_hero_id)
SELECT 'Медальон Волка', 'RARE', 250, h.id
FROM heroes h
WHERE h.name = 'Геральт'
  AND NOT EXISTS (SELECT 1 FROM trophies WHERE name = 'Медальон Волка');

INSERT INTO trophies (name, rarity, estimated_value, owner_hero_id)
SELECT 'Серебряный меч', 'EPIC', 600, h.id
FROM heroes h
WHERE h.name = 'Геральт'
  AND NOT EXISTS (SELECT 1 FROM trophies WHERE name = 'Серебряный меч');

INSERT INTO trophies (name, rarity, estimated_value, owner_hero_id)
SELECT 'Драконья чешуя', 'LEGENDARY', 1200, h.id
FROM heroes h
WHERE h.name = 'Цири'
  AND NOT EXISTS (SELECT 1 FROM trophies WHERE name = 'Драконья чешуя');

INSERT INTO trophies (name, rarity, estimated_value, owner_hero_id)
SELECT 'Кубок турнира', 'COMMON', 80, h.id
FROM heroes h
WHERE h.name = 'Лютик'
  AND NOT EXISTS (SELECT 1 FROM trophies WHERE name = 'Кубок турнира');

INSERT INTO trophies (name, rarity, estimated_value, owner_hero_id)
SELECT 'Реликвия Ложи', 'RARE', 350, h.id
FROM heroes h
WHERE h.name = 'Йеннифэр'
  AND NOT EXISTS (SELECT 1 FROM trophies WHERE name = 'Реликвия Ложи');
