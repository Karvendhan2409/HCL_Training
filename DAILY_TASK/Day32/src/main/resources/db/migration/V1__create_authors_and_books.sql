CREATE TABLE authors (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    CONSTRAINT pk_authors PRIMARY KEY (id),
    CONSTRAINT uk_authors_name UNIQUE (name)
);

CREATE TABLE books (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(200) NOT NULL,
    author_id BIGINT NOT NULL,
    isbn VARCHAR(20) NOT NULL,
    genre VARCHAR(100) NOT NULL,
    CONSTRAINT pk_books PRIMARY KEY (id),
    CONSTRAINT fk_books_author FOREIGN KEY (author_id) REFERENCES authors (id)
);

CREATE INDEX idx_books_author ON books (author);
CREATE INDEX idx_books_author_id ON books (author_id);
CREATE INDEX idx_books_title ON books (title);
