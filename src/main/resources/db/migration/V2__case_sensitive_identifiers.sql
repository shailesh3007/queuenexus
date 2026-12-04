-- Keep identifiers case-sensitive on fresh and existing S00 databases.
ALTER TABLE establishment MODIFY code VARCHAR(48) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL;
ALTER TABLE service MODIFY code VARCHAR(48) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL;
ALTER TABLE counter MODIFY code VARCHAR(48) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL;
