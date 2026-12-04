CREATE TABLE checklists (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL CHECK (btrim(name) <> ''),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_checklists_user_updated ON checklists(user_id, updated_at DESC, id);

CREATE TABLE checklist_items (
    id UUID PRIMARY KEY,
    checklist_id UUID NOT NULL REFERENCES checklists(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL CHECK (btrim(name) <> ''),
    quantity INTEGER NOT NULL CHECK (quantity BETWEEN 1 AND 999),
    checked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_checklist_items_checklist ON checklist_items(checklist_id, created_at, id);
CREATE UNIQUE INDEX uq_checklist_items_name ON checklist_items(checklist_id, upper(name));
