INSERT INTO workouts (id, name, description, created_at, updated_at) VALUES
('11111111-1111-1111-1111-111111111111', 'Push A — Força de Peito & Ombros', 'Foco em sobrecarga progressiva nos compostos empurrando.', CURRENT_TIMESTAMP - INTERVAL '2' DAY, CURRENT_TIMESTAMP - INTERVAL '2' DAY),
('22222222-2222-2222-2222-222222222222', 'Pull B — Dorsal & Bíceps Pesado', 'Volume controlado para largura dorsal e remadas.', CURRENT_TIMESTAMP - INTERVAL '1' DAY, CURRENT_TIMESTAMP - INTERVAL '1' DAY),
('33333333-3333-3333-3333-333333333333', 'Legs C — Quadríceps & Posterior', 'Sessão base de membros inferiores com controle de cadência.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO exercise_sets (workout_id, set_order, exercise_name, repetitions, weight_kg, rest_seconds) VALUES
('11111111-1111-1111-1111-111111111111', 0, 'Supino Reto com Barra', 6, 90.0, 150),
('11111111-1111-1111-1111-111111111111', 1, 'Supino Inclinado com Halteres', 10, 34.0, 120),
('11111111-1111-1111-1111-111111111111', 2, 'Desenvolvimento Militar', 8, 50.0, 120),
('11111111-1111-1111-1111-111111111111', 3, 'Tríceps Corda na Polia', 12, 27.5, 60),

('22222222-2222-2222-2222-222222222222', 0, 'Barra Fixa com Carga', 8, 15.0, 120),
('22222222-2222-2222-2222-222222222222', 1, 'Remada Curvada Pronada', 8, 75.0, 120),
('22222222-2222-2222-2222-222222222222', 2, 'Rosca Direta Barra W', 10, 38.0, 90),

('33333333-3333-3333-3333-333333333333', 0, 'Agachamento Livre', 5, 120.0, 180),
('33333333-3333-3333-3333-333333333333', 1, 'Leg Press 45°', 12, 240.0, 120),
('33333333-3333-3333-3333-333333333333', 2, 'Stiff com Barra', 10, 95.0, 120);
