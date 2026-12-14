-- Use only an empty, isolated benchmark database.
DO $$
BEGIN
  IF current_database() <> 'tasktracker_load' OR EXISTS (SELECT 1 FROM tasks) THEN
    RAISE EXCEPTION 'An empty tasktracker_load database is required';
  END IF;
  INSERT INTO tasks(title, subject, due_date, completed)
  SELECT 'Лабораторная работа ' || n,
    (ARRAY['Java','SQL','Математика','Алгоритмы','Сети'])[1 + n % 5],
    DATE '2026-09-01' + (n * 127 % 365), n % 3 = 0
  FROM generate_series(1, 50000) AS n;
END $$;
ANALYZE tasks;
SELECT count(*) FROM tasks;
