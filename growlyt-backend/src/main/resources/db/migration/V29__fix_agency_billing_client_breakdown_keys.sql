-- V29: Fix agency_billing client_breakdown JSON keys to match service expectations
-- The service expects: clientId, clientName, plan, wholesalePrice, retailPrice, margin
-- But V27 inserted: client_id, name, amount
-- Author: Growlyt System
-- Date: 2026-01-03

-- Update existing records to transform the client breakdown structure
UPDATE agency_billing
SET client_breakdown = jsonb_build_object(
    'clients', (
        SELECT jsonb_agg(
            jsonb_build_object(
                'clientId', client_obj->>'client_id',
                'clientName', client_obj->>'name',
                'plan', 'professional',
                'wholesalePrice', (client_obj->>'amount')::numeric * 0.6,
                'retailPrice', (client_obj->>'amount')::numeric,
                'margin', (client_obj->>'amount')::numeric * 0.4
            )
        )
        FROM jsonb_array_elements(client_breakdown->'clients') AS client_obj
    ),
    'total_clients', client_breakdown->'total_clients'
)
WHERE client_breakdown->'clients' IS NOT NULL
  AND jsonb_array_length(client_breakdown->'clients') > 0
  AND (client_breakdown->'clients'->0->>'client_id') IS NOT NULL;
