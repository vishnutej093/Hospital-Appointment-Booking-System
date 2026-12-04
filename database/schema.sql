-- Optional reference schema. Hibernate creates/updates the tables automatically on first run.
CREATE DATABASE IF NOT EXISTS hospital_appointment_db;
USE hospital_appointment_db;

-- The application uses JPA entities for the authoritative schema.
-- Tables: users, departments, doctor_profiles, doctor_schedules,
-- doctor_time_slots, appointments.
-- A unique key on (doctor_id, slot_date, start_time) prevents duplicate generated slots.
