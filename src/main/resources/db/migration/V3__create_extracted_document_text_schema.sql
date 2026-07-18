CREATE TABLE document_texts (
    id UUID PRIMARY KEY,
    document_id UUID NOT NULL,
    extracted_text TEXT NOT NULL,
    character_count INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_document_texts_document_id UNIQUE (document_id),
    CONSTRAINT fk_document_texts_document FOREIGN KEY (document_id) REFERENCES documents (id) ON DELETE CASCADE,
    CONSTRAINT chk_document_texts_character_count CHECK (character_count >= 0)
);
