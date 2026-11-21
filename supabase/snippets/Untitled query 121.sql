WITH webhook_secrets AS (
    SELECT
        MAX(decrypted_secret)
            FILTER (WHERE name = 'fcm_webhook_url') AS url,
        MAX(decrypted_secret)
            FILTER (WHERE name = 'fcm_webhook_secret') AS secret
    FROM vault.decrypted_secrets
    WHERE name IN (
        'fcm_webhook_url',
        'fcm_webhook_secret'
    )
)
SELECT net.http_post(
    url := url,
    body := '{}'::jsonb,
    headers := jsonb_build_object(
        'Content-Type', 'application/json',
        'x-webhook-secret', secret
    ),
    timeout_milliseconds := 5000
) AS request_id
FROM webhook_secrets
WHERE url IS NOT NULL
  AND secret IS NOT NULL;