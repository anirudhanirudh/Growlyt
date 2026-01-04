-- V28: Fix agency_billing client_breakdown JSON format
-- Converts JSON array to JSON object format for Map<String, Object> compatibility
-- Author: Growlyt System
-- Date: 2026-01-03

-- Update existing records where client_breakdown is a JSON array
-- Convert from: [{"client_id": ..., "name": ..., "amount": ...}, ...]
-- Convert to: {"clients": [...], "total_clients": N}

UPDATE agency_billing
SET client_breakdown = jsonb_build_object(
    'clients', client_breakdown,
    'total_clients', jsonb_array_length(client_breakdown)
)
WHERE jsonb_typeof(client_breakdown) = 'array';
