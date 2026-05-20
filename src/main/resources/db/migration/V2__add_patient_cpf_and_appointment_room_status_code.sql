ALTER TABLE patients
    ADD COLUMN cpf CHAR(11);

ALTER TABLE patients
    ADD CONSTRAINT uk_patients_cpf UNIQUE (cpf);

ALTER TABLE appointments
    ADD COLUMN room INT;

ALTER TABLE appointments
    ADD COLUMN status_code INTEGER NOT NULL DEFAULT 1;
