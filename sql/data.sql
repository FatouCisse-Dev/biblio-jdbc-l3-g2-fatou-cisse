-- CATEGORIES (5)
INSERT INTO category (label) VALUES
                                 ('Informatique'),
                                 ('Littérature africaine'),
                                 ('Mathématiques'),
                                 ('Histoire'),
                                 ('Économie');

-- AUTEURS (10)
INSERT INTO author (last_name, first_name, nationality) VALUES
                                                            ('Ba', 'Mariama', 'Sénégalaise'),
                                                            ('Sembène', 'Ousmane', 'Sénégalaise'),
                                                            ('Senghor', 'Léopold Sédar', 'Sénégalaise'),
                                                            ('Kane', 'Cheikh Hamidou', 'Sénégalaise'),
                                                            ('Achebe', 'Chinua', 'Nigériane'),
                                                            ('Tanenbaum', 'Andrew', 'Américaine'),
                                                            ('Knuth', 'Donald', 'Américaine'),
                                                            ('Ki-Zerbo', 'Joseph', 'Burkinabè'),
                                                            ('Diop', 'Cheikh Anta', 'Sénégalaise'),
                                                            ('Piketty', 'Thomas', 'Française');

-- LIVRES (30) : isbn, titre, année, éditeur, pages, total, disponible, catégorie, auteur
INSERT INTO book (isbn, title, publication_year, publisher, page_count, total_copies, available_copies, category_id, author_id) VALUES
                                                                                                                                    ('978-2-0000-0001-1', 'Une si longue lettre', 1979, 'NEA', 131, 3, 3, 2, 1),
                                                                                                                                    ('978-2-0000-0002-8', 'Un chant écarlate', 1981, 'NEA', 180, 3, 3, 2, 1),
                                                                                                                                    ('978-2-0000-0003-5', 'Les bouts de bois de Dieu', 1960, 'Presence Africaine', 384, 3, 3, 2, 2),
                                                                                                                                    ('978-2-0000-0004-2', 'Le docker noir', 1956, 'Presence Africaine', 220, 3, 3, 2, 2),
                                                                                                                                    ('978-2-0000-0005-9', 'Xala', 1973, 'Presence Africaine', 150, 3, 3, 2, 2),
                                                                                                                                    ('978-2-0000-0006-6', 'Chants d''ombre', 1945, 'Seuil', 96, 3, 3, 2, 3),
                                                                                                                                    ('978-2-0000-0007-3', 'Éthiopiques', 1956, 'Seuil', 110, 3, 3, 2, 3),
                                                                                                                                    ('978-2-0000-0008-0', 'L''aventure ambiguë', 1961, 'Julliard', 192, 3, 3, 2, 4),
                                                                                                                                    ('978-2-0000-0009-7', 'Les gardiens du temple', 1995, 'Stock', 250, 3, 3, 2, 4),
                                                                                                                                    ('978-2-0000-0010-3', 'Le monde s''effondre', 1958, 'Heinemann', 209, 3, 3, 2, 5),
                                                                                                                                    ('978-2-0000-0011-0', 'Le Malaise', 1960, 'Heinemann', 180, 3, 3, 2, 5),
                                                                                                                                    ('978-2-0000-0012-7', 'Systèmes d''exploitation', 2014, 'Pearson', 1136, 3, 3, 1, 6),
                                                                                                                                    ('978-2-0000-0013-4', 'Réseaux', 2011, 'Pearson', 960, 3, 3, 1, 6),
                                                                                                                                    ('978-2-0000-0014-1', 'Architecture des ordinateurs', 2013, 'Pearson', 800, 3, 3, 1, 6),
                                                                                                                                    ('978-2-0000-0015-8', 'Systèmes distribués', 2017, 'Pearson', 702, 3, 3, 1, 6),
                                                                                                                                    ('978-2-0000-0016-5', 'The Art of Computer Programming 1', 1968, 'Addison-Wesley', 672, 3, 3, 1, 7),
                                                                                                                                    ('978-2-0000-0017-2', 'The Art of Computer Programming 2', 1969, 'Addison-Wesley', 784, 3, 3, 1, 7),
                                                                                                                                    ('978-2-0000-0018-9', 'Algorithmes fondamentaux', 1973, 'Addison-Wesley', 780, 3, 3, 3, 7),
                                                                                                                                    ('978-2-0000-0019-6', 'Mathématiques concrètes', 1989, 'Addison-Wesley', 657, 3, 3, 3, 7),
                                                                                                                                    ('978-2-0000-0020-2', 'Algèbre et logique', 1992, 'Addison-Wesley', 400, 3, 3, 3, 7),
                                                                                                                                    ('978-2-0000-0021-9', 'Histoire générale de l''Afrique', 1978, 'UNESCO', 600, 3, 3, 4, 8),
                                                                                                                                    ('978-2-0000-0022-6', 'Histoire de l''Afrique noire', 1972, 'Hatier', 731, 3, 3, 4, 8),
                                                                                                                                    ('978-2-0000-0023-3', 'La natte des autres', 1992, 'CODESRIA', 350, 3, 3, 4, 8),
                                                                                                                                    ('978-2-0000-0024-0', 'Nations nègres et culture', 1954, 'Presence Africaine', 580, 3, 3, 4, 9),
                                                                                                                                    ('978-2-0000-0025-7', 'Antériorité des civilisations nègres', 1967, 'Presence Africaine', 300, 3, 3, 4, 9),
                                                                                                                                    ('978-2-0000-0026-4', 'Civilisation ou barbarie', 1981, 'Presence Africaine', 526, 3, 3, 4, 9),
                                                                                                                                    ('978-2-0000-0027-1', 'Le Capital au XXIe siècle', 2013, 'Seuil', 970, 3, 3, 5, 10),
                                                                                                                                    ('978-2-0000-0028-8', 'Capital et idéologie', 2019, 'Seuil', 1200, 3, 3, 5, 10),
                                                                                                                                    ('978-2-0000-0029-5', 'Économie des inégalités', 1997, 'La Découverte', 120, 3, 3, 5, 10),
                                                                                                                                    ('978-2-0000-0030-1', 'Une brève histoire de l''égalité', 2021, 'Seuil', 288, 3, 3, 5, 10);

-- ETUDIANTS (15)
INSERT INTO student (student_number, last_name, first_name, email, program, level) VALUES
                                                                                       ('ETU001', 'Diallo', 'Aminata', 'aminata.diallo@isi.sn', 'Génie logiciel', 'L3'),
                                                                                       ('ETU002', 'Ndiaye', 'Moussa', 'moussa.ndiaye@isi.sn', 'Génie logiciel', 'L3'),
                                                                                       ('ETU003', 'Fall', 'Awa', 'awa.fall@isi.sn', 'Réseaux', 'L2'),
                                                                                       ('ETU004', 'Sow', 'Ibrahima', 'ibrahima.sow@isi.sn', 'Réseaux', 'L2'),
                                                                                       ('ETU005', 'Sarr', 'Fatou', 'fatou.sarr@isi.sn', 'Gestion', 'L1'),
                                                                                       ('ETU006', 'Ba', 'Cheikh', 'cheikh.ba@isi.sn', 'Gestion', 'L1'),
                                                                                       ('ETU007', 'Gueye', 'Khady', 'khady.gueye@isi.sn', 'Génie logiciel', 'M1'),
                                                                                       ('ETU008', 'Diop', 'Mamadou', 'mamadou.diop@isi.sn', 'Génie logiciel', 'M1'),
                                                                                       ('ETU009', 'Faye', 'Rokhaya', 'rokhaya.faye@isi.sn', 'Data science', 'M2'),
                                                                                       ('ETU010', 'Mbaye', 'Oumar', 'oumar.mbaye@isi.sn', 'Data science', 'M2'),
                                                                                       ('ETU011', 'Thiam', 'Seynabou', 'seynabou.thiam@isi.sn', 'Réseaux', 'L3'),
                                                                                       ('ETU012', 'Seck', 'Pape', 'pape.seck@isi.sn', 'Gestion', 'L2'),
                                                                                       ('ETU013', 'Cissé', 'Mariama', 'mariama.cisse@isi.sn', 'Génie logiciel', 'L1'),
                                                                                       ('ETU014', 'Camara', 'Abdou', 'abdou.camara@isi.sn', 'Data science', 'M1'),
                                                                                       ('ETU015', 'Gaye', 'Ndeye', 'ndeye.gaye@isi.sn', 'Réseaux', 'L3');

-- EMPRUNTS (20)
-- 10 rendus (return_date renseignée)
INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) VALUES
                                                                                      (1, 12, CURRENT_DATE - 60, CURRENT_DATE - 46, CURRENT_DATE - 50, 0),
                                                                                      (2, 13, CURRENT_DATE - 55, CURRENT_DATE - 41, CURRENT_DATE - 45, 0),
                                                                                      (3, 1,  CURRENT_DATE - 50, CURRENT_DATE - 36, CURRENT_DATE - 40, 0),
                                                                                      (4, 3,  CURRENT_DATE - 45, CURRENT_DATE - 31, CURRENT_DATE - 30, 0),
                                                                                      (5, 27, CURRENT_DATE - 40, CURRENT_DATE - 26, CURRENT_DATE - 20, 600),
                                                                                      (6, 21, CURRENT_DATE - 38, CURRENT_DATE - 24, CURRENT_DATE - 22, 0),
                                                                                      (7, 16, CURRENT_DATE - 35, CURRENT_DATE - 21, CURRENT_DATE - 25, 0),
                                                                                      (8, 12, CURRENT_DATE - 30, CURRENT_DATE - 16, CURRENT_DATE - 18, 0),
                                                                                      (9, 18, CURRENT_DATE - 28, CURRENT_DATE - 14, CURRENT_DATE - 20, 0),
                                                                                      (1, 1,  CURRENT_DATE - 25, CURRENT_DATE - 11, CURRENT_DATE - 15, 0);

-- 5 en cours, dans les délais
INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) VALUES
                                                                                      (2, 5,  CURRENT_DATE - 3,  CURRENT_DATE + 11, NULL, 0),
                                                                                      (7, 12, CURRENT_DATE - 5,  CURRENT_DATE + 9,  NULL, 0),
                                                                                      (10, 27, CURRENT_DATE - 2, CURRENT_DATE + 12, NULL, 0),
                                                                                      (11, 8, CURRENT_DATE - 7,  CURRENT_DATE + 7,  NULL, 0),
                                                                                      (7, 21, CURRENT_DATE - 1,  CURRENT_DATE + 13, NULL, 0);

-- 5 en retard (en cours, due_date dépassée)
INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) VALUES
                                                                                      (12, 1,  CURRENT_DATE - 30, CURRENT_DATE - 16, NULL, 0),
                                                                                      (13, 16, CURRENT_DATE - 25, CURRENT_DATE - 11, NULL, 0),
                                                                                      (14, 27, CURRENT_DATE - 22, CURRENT_DATE - 8,  NULL, 0),
                                                                                      (15, 3,  CURRENT_DATE - 20, CURRENT_DATE - 6,  NULL, 0),
                                                                                      (6, 13,  CURRENT_DATE - 18, CURRENT_DATE - 4,  NULL, 0);

-- Recalcul du stock disponible : total - emprunts en cours
UPDATE book b
SET available_copies = b.total_copies - (
    SELECT COUNT(*) FROM loan l
    WHERE l.book_id = b.id AND l.return_date IS NULL
);