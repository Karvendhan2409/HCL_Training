ALTER TABLE books DROP COLUMN author;

ALTER TABLE books
    ADD COLUMN available BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE books
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE loans (
    id BIGINT NOT NULL AUTO_INCREMENT,
    book_id BIGINT NOT NULL,
    borrower VARCHAR(100) NOT NULL,
    borrowed_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_loans PRIMARY KEY (id),
    CONSTRAINT uk_loans_book UNIQUE (book_id),
    CONSTRAINT fk_loans_book FOREIGN KEY (book_id) REFERENCES books (id)
);
