# Medical Schedule

Sistema de agendamento medico com API Spring Boot, PostgreSQL, Flyway e interface web servida pela propria aplicacao.

## Requisitos

- Java 25 ou superior
- PostgreSQL
- Banco de dados `medical_schedule`

## Configuracao do Banco

A aplicacao usa estas variaveis de ambiente, com valores padrao definidos em `application.yml`:

```text
DB_URL=jdbc:postgresql://localhost:5432/medical_schedule
DB_USERNAME=postgres
DB_PASSWORD=Lucas123
```

Ao iniciar, o Flyway executa as migrations em `src/main/resources/db/migration`.

## Como Rodar

```powershell
.\mvnw.cmd spring-boot:run
```

Depois acesse:

```text
http://localhost:8080/
```

## Funcionalidades

- Cadastro, edicao, listagem e exclusao de especialidades
- Cadastro, edicao, listagem e exclusao de pacientes
- Cadastro, edicao, listagem e exclusao de medicos
- Criacao, remarcacao, cancelamento e conclusao de consultas
- Validacao de duplicidade de CPF, CRM, e-mail e especialidade
- Validacao de conflito de horario para o mesmo medico
- Interface web integrada aos endpoints REST

## Testes

```powershell
.\mvnw.cmd test
```

## Endpoints Principais

```text
GET    /api/specialties
POST   /api/specialties
PUT    /api/specialties/{id}
DELETE /api/specialties/{id}

GET    /api/patients
POST   /api/patients
PUT    /api/patients/{id}
DELETE /api/patients/{id}

GET    /api/doctors
POST   /api/doctors
PUT    /api/doctors/{id}
DELETE /api/doctors/{id}

GET    /api/appointments
POST   /api/appointments
PUT    /api/appointments/{id}
PATCH  /api/appointments/{id}/cancel
PATCH  /api/appointments/{id}/complete
```
