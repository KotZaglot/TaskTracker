-- Run only against the seeded benchmark database with the composite index.
BEGIN;
CREATE TEMP TABLE timings(mode text, sample int, ms numeric) ON COMMIT DROP;
DO $$
DECLARE
  plan json;
  variant text;
BEGIN
  FOREACH variant IN ARRAY ARRAY['off','on'] LOOP
    PERFORM set_config('enable_indexscan',variant,true);
    FOR i IN 0..30 LOOP
      EXECUTE 'EXPLAIN (ANALYZE, TIMING OFF, FORMAT JSON) SELECT * FROM tasks ORDER BY due_date,id LIMIT 50' INTO plan;
      IF i > 0 THEN
        INSERT INTO timings VALUES (variant,i,(plan->0->>'Execution Time')::numeric);
      END IF;
    END LOOP;
  END LOOP;
END $$;
COPY timings TO STDOUT WITH CSV HEADER;
ROLLBACK;
