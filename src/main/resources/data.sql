INSERT INTO users (email, password, role)
VALUES ('anna.nowak@clinic.pl', 'DoctorPass123!', 'DOCTOR'),
       ('piotr.zielinski@clinic.pl', 'DoctorPass123!', 'DOCTOR'),
       ('jan.kowalski@example.com', 'PatientPass123!', 'PATIENT'),
       ('maria.wisniewska@example.com', 'PatientPass123!', 'PATIENT')
    ON CONFLICT (email) DO NOTHING;

INSERT INTO doctors (first_name, last_name, specialization, user_id)
SELECT 'Anna', 'Nowak', 'Cardiology', id
FROM users WHERE email = 'anna.nowak@clinic.pl'
    ON CONFLICT (user_id) DO NOTHING;

INSERT INTO doctors (first_name, last_name, specialization, user_id)
SELECT 'Piotr', 'Zielinski', 'Internal Medicine', id
FROM users WHERE email = 'piotr.zielinski@clinic.pl'
    ON CONFLICT (user_id) DO NOTHING;

INSERT INTO patients (first_name, last_name, birthday, id_card_no, phone_number, user_id)
SELECT 'Jan', 'Kowalski', DATE '1990-05-15', 'ABC123456', '+48500100200', id
FROM users WHERE email = 'jan.kowalski@example.com'
    ON CONFLICT DO NOTHING;

INSERT INTO patients (first_name, last_name, birthday, id_card_no, phone_number, user_id)
SELECT 'Maria', 'Wisniewska', DATE '1992-08-20', 'DEF654321', '+48500300400', id
FROM users WHERE email = 'maria.wisniewska@example.com'
    ON CONFLICT DO NOTHING;

INSERT INTO facilities (name, city, postal_code, street, building_number)
VALUES ('Central Clinic', 'Warsaw', '00-001', 'Marszalkowska', '10A')
    ON CONFLICT (name) DO NOTHING;