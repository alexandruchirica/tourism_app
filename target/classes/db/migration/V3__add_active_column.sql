-- Coloana care controlează vizibilitatea unui tur în lista publică /tours
ALTER TABLE tour_packages
    ADD COLUMN IF NOT EXISTS active BOOLEAN NOT NULL DEFAULT TRUE;
