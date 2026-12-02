-- Step 1: Inspect existing indexes.
SHOW INDEX FROM medicine;


-- Step 2: Check index names and indexed columns.
SELECT
    INDEX_NAME,
    NON_UNIQUE,
    GROUP_CONCAT(
            COLUMN_NAME ORDER BY SEQ_IN_INDEX
    ) AS indexed_columns
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'medicine'
GROUP BY INDEX_NAME, NON_UNIQUE;


-- Step 3: Check for duplicate medicine identities.
SELECT
    medicine_name,
    strength,
    composition_fingerprint,
    COUNT(*) AS duplicate_count,
    GROUP_CONCAT(
            medicine_id ORDER BY medicine_id
    ) AS medicine_ids
FROM medicine
GROUP BY
    medicine_name,
    strength,
    composition_fingerprint
HAVING COUNT(*) > 1;


-- Step 4: Only after verifying the old index and
-- confirming that the duplicate check returns no rows,
-- remove the old global unique index.

ALTER TABLE medicine
DROP INDEX UKtduxwncjhr2nb0f6fif1l9wcg;


-- Step 5: Add composite unique constraint.

ALTER TABLE medicine
    ADD CONSTRAINT uk_medicine_name_strength_composition
        UNIQUE (
                medicine_name,
                strength,
                composition_fingerprint
            );


-- Step 6: Verify the final indexes.
SHOW INDEX FROM medicine;