-- Dev-only clinic admin. Password: admin-dev-password (documented in README). Never used in production:
-- a real deployment would create its first admin through a one-off, secured setup step instead.
INSERT INTO app_user (email, password_hash, role)
VALUES (
    'admin@clinic.test',
    '$2a$10$8opuoarS5tMiFLz.lbmG8OsQF8yZbc.6edqRGQl94e9LNyABEUnme',
    'ADMIN'
);
