CREATE TABLE product_tag_terms (
    normalized_label varchar(60) PRIMARY KEY,
    label varchar(60) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

INSERT INTO product_tag_terms(normalized_label,label)
SELECT lower(btrim(tag.value)),btrim(tag.value)
FROM (
    SELECT content FROM product_drafts
    UNION ALL
    SELECT content FROM product_revisions
) saved
CROSS JOIN LATERAL jsonb_array_elements_text(COALESCE(saved.content->'tags','[]'::jsonb)) tag(value)
WHERE btrim(tag.value)<>''
ON CONFLICT (normalized_label) DO NOTHING;
