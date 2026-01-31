-- DREAM MANAGEMENT API - Database Schema
--PostgreSQL 16

DROP TABLE IF EXISTS dream_characters CASCADE;
DROP TABLE IF EXISTS dreams CASCADE;


--Table: dreams
--Stores all dreams records (Both nightmares and lucid dreams)
CREATE TABLE dreams (
                        dream_id SERIAL PRIMARY KEY NOT NULL,
                        dream_type VARCHAR(20) NOT NULL CHECK (dream_type IN ('NIGHTMARE', 'LUCID')),
                        title VARCHAR (100) NOT NULL,
                        description TEXT,
                        dream_date TIMESTAMP NOT NULL,
                        duration_minutes INT NOT NULL CHECK  (duration_minutes > 0 AND duration_minutes <= 180),
                        mood_score INT CHECK (mood_score BETWEEN 1 AND 10),

--Nightmare specific field
                        fear_level INT CHECK (fear_level BETWEEN 1 AND 10 OR fear_level IS NULL ),

-- LucidDream specific fields
                        control_level INT CHECK (control_level BETWEEN 1 AND 10 OR control_level IS NULL),
                        awareness_level INT CHECK (awareness_level BETWEEN 1 AND 10 OR awareness_level IS NULL),


                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

--Unique constraint: same title cannot appear on same date
                        CONSTRAINT unique_dream_title_date UNIQUE (title, dream_date)
);


--Table: dream_characters
--Stores characters that appearr in dreams (COMPOSITION)
CREATE TABLE dream_characters (
                                  id SERIAL PRIMARY KEY,
                                  dream_id INT NOT NULL,
                                  name VARCHAR(50) NOT NULL,
                                  role VARCHAR(20) CHECK (role IN('PROTAGONIST', 'ANTAGONIST', 'GUIDE', 'OBSERVER', 'OTHER')),
                                  appearance_count INT DEFAULT 1 CHECK (appearance_count>0),
                                  significance VARCHAR (255),


--Foreign Key constraint
                                  CONSTRAINT fk_dream FOREIGN KEY (dream_id)
                                      REFERENCES dreams(dream_id)
                                      ON DELETE CASCADE
                                      ON UPDATE CASCADE,

                                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE dream_characters
    ADD CONSTRAINT uq_dream_character UNIQUE (dream_id, name, role);



--Indexes for better query performance
CREATE INDEX idx_dreams_type ON dreams(dream_type);
CREATE INDEX idx_dreams_date ON dreams(dream_date);
CREATE INDEX idx_characters_dream ON dream_characters(dream_id);

--Sample Data - Nightmares
INSERT INTO dreams (dream_type, title, description, dream_date, duration_minutes, mood_score, fear_level)
VALUES
    ('NIGHTMARE', 'The Dark Forest', 'Lost in an endless forest with strange shadows following me',
     '2025-01-10 03:30:00', 45, 3, 8),

    ('NIGHTMARE', 'Falling from Sky', 'Endless falling through clouds, unable to wake up',
     '2025-01-12 02:15:00', 30, 2, 9),

    ('NIGHTMARE', 'Being Chased', 'Running through empty streets, something dark pursuing',
     '2025-01-14 04:00:00', 60, 4, 7);

-- Sample Data - Lucid Dreams
INSERT INTO dreams (dream_type, title, description, dream_date, duration_minutes, mood_score, control_level, awareness_level)
VALUES
    ('LUCID', 'Flying Over Ocean', 'Realized I was dreaming and flew over a beautiful blue ocean',
     '2025-01-11 05:00:00', 90, 9, 8, 9),

    ('LUCID', 'Meeting Dream Guide', 'Met a wise figure who taught me to control dream elements',
     '2025-01-13 06:30:00', 120, 10, 7, 8),

    ('LUCID', 'Creating Dream World', 'Built an entire city with my thoughts',
     '2025-01-15 05:45:00', 105, 9, 9, 10);


-- Sample Data - Dream Characters

-- The Dark Forest 2025-01-10 03:30:00
INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'Shadow Figure', 'ANTAGONIST', 3, 'Appeared 3 times chasing me'
FROM dreams d
WHERE d.title = 'The Dark Forest'
  AND d.dream_date = TIMESTAMP '2025-01-10 03:30:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;

INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'Dream Self', 'PROTAGONIST', 1, 'I was there the whole time'
FROM dreams d
WHERE d.title = 'The Dark Forest'
  AND d.dream_date = TIMESTAMP '2025-01-10 03:30:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;

INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'Lost Child', 'OBSERVER', 2, 'Appeared twice asking for help'
FROM dreams d
WHERE d.title = 'The Dark Forest'
  AND d.dream_date = TIMESTAMP '2025-01-10 03:30:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;


--Flying Over Ocean 2025-01-11 05:00:00
INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'Dream Self', 'PROTAGONIST', 1, 'My conscious self in dream'
FROM dreams d
WHERE d.title = 'Flying Over Ocean'
  AND d.dream_date = TIMESTAMP '2025-01-11 05:00:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;

INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'Dolphin Guide', 'GUIDE', 1, 'Helped me navigate the dream'
FROM dreams d
WHERE d.title = 'Flying Over Ocean'
  AND d.dream_date = TIMESTAMP '2025-01-11 05:00:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;


--Meeting Dream Guide 2025-01-13 06:30:00
INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'Wise Elder', 'GUIDE', 7, 'Taught lucid dreaming techniques'
FROM dreams d
WHERE d.title = 'Meeting Dream Guide'
  AND d.dream_date = TIMESTAMP '2025-01-13 06:30:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;

INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'Dream Self', 'PROTAGONIST', 1, 'My conscious self'
FROM dreams d
WHERE d.title = 'Meeting Dream Guide'
  AND d.dream_date = TIMESTAMP '2025-01-13 06:30:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;


--Being Chased 2025-01-14 04:00:00
INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'Unknown Pursuer', 'ANTAGONIST', 1, 'Represents stress and anxiety'
FROM dreams d
WHERE d.title = 'Being Chased'
  AND d.dream_date = TIMESTAMP '2025-01-14 04:00:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;

--Dream Architect 2025-01-15 05:45:00
INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'Dream Architect', 'PROTAGONIST', 1, 'I created the city'
FROM dreams d
WHERE d.title = 'Creating Dream World'
  AND d.dream_date = TIMESTAMP '2025-01-15 05:45:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;

--City Citizens 2025-01-15 05:45:00
INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance)
SELECT d.dream_id, 'City Citizens', 'OBSERVER', 5, 'Background characters'
FROM dreams d
WHERE d.title = 'Creating Dream World'
  AND d.dream_date = TIMESTAMP '2025-01-15 05:45:00'
    ON CONFLICT (dream_id, name, role) DO NOTHING;


-- Verification Queries

--View all dreams with their type
SELECT dream_id, dream_type, title, dream_date, duration_minutes
FROM dreams
ORDER BY dream_date DESC;


-- View lucid dreams with control levels
SELECT dream_id, title, control_level, awareness_level, mood_score
FROM dreams
WHERE dream_type = 'LUCID'
ORDER BY control_level DESC;

-- View dreams with their characters (JOIN)
SELECT
    d.title as dream_title,
    d.dream_type,
    dc.name as character_name,
    dc.role
FROM dreams d
         LEFT JOIN dream_characters dc ON d.dream_id = dc.dream_id
ORDER BY d.dream_date DESC;

-- Statistics: Count dreams by type
SELECT dream_type, COUNT(*) as count, AVG(mood_score) as avg_mood
FROM dreams
GROUP BY dream_type;


-- TRIGGER: Auto-update updated_at column

--Function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ language 'plpgsql';

DROP TRIGGER IF EXISTS update_dreams_updated_at ON dreams;

--Trigger for dreams table
CREATE TRIGGER update_dreams_updated_at
    BEFORE UPDATE ON dreams
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();


SELECT * FROM dream_characters;

SELECT id, title, dream_date
FROM dreams
ORDER BY id;

SELECT * FROM dream_characters;
SELECT COUNT(*) FROM dreams;

SELECT COUNT(*) FROM dream_characters;

SELECT COUNT(*)
FROM dream_characters dc
         LEFT JOIN dreams d ON d.dream_id = dc.dream_id
WHERE d.dream_id IS NULL;

SELECT * FROM dream_characters ORDER BY dream_id, id;

SELECT d.dream_id, d.title, dc.name, dc.role
FROM dreams d
         LEFT JOIN dream_characters dc ON dc.dream_id = d.dream_id
ORDER BY d.dream_id, dc.id;

