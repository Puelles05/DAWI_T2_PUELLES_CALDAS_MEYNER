CREATE TABLE IF NOT EXISTS libros (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    titulo  VARCHAR(150) NOT NULL,
    autor   VARCHAR(100) NOT NULL,
    isbn    VARCHAR(150) NOT NULL,
    stock   INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_libros_isbn UNIQUE (isbn)
);
