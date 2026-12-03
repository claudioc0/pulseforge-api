-- Catálogo inicial de exercícios por grupo muscular
INSERT INTO exercises (id, name, muscle_group, equipment) VALUES
('a0000001-0000-0000-0000-000000000001', 'Supino Reto com Barra', 'CHEST', 'BARBELL'),
('a0000001-0000-0000-0000-000000000002', 'Supino Inclinado com Halteres', 'CHEST', 'DUMBBELL'),
('a0000001-0000-0000-0000-000000000003', 'Crucifixo na Polia (Crossover)', 'CHEST', 'CABLE'),
('a0000001-0000-0000-0000-000000000004', 'Barra Fixa com Carga', 'BACK', 'BODYWEIGHT'),
('a0000001-0000-0000-0000-000000000005', 'Remada Curvada Pronada', 'BACK', 'BARBELL'),
('a0000001-0000-0000-0000-000000000006', 'Puxada Alta Frontal', 'BACK', 'CABLE'),
('a0000001-0000-0000-0000-000000000007', 'Agachamento Livre', 'LEGS', 'BARBELL'),
('a0000001-0000-0000-0000-000000000008', 'Leg Press 45°', 'LEGS', 'MACHINE'),
('a0000001-0000-0000-0000-000000000009', 'Stiff com Barra', 'LEGS', 'BARBELL'),
('a0000001-0000-0000-0000-000000000010', 'Cadeira Extensora', 'LEGS', 'MACHINE'),
('a0000001-0000-0000-0000-000000000011', 'Desenvolvimento Militar', 'SHOULDERS', 'BARBELL'),
('a0000001-0000-0000-0000-000000000012', 'Elevação Lateral com Halteres', 'SHOULDERS', 'DUMBBELL'),
('a0000001-0000-0000-0000-000000000013', 'Rosca Direta Barra W', 'ARMS', 'BARBELL'),
('a0000001-0000-0000-0000-000000000014', 'Tríceps Corda na Polia', 'ARMS', 'CABLE'),
('a0000001-0000-0000-0000-000000000015', 'Tríceps Testa com Halteres', 'ARMS', 'DUMBBELL'),
('a0000001-0000-0000-0000-000000000016', 'Prancha Abdominal Isométrica', 'CORE', 'BODYWEIGHT'),
('a0000001-0000-0000-0000-000000000017', 'Abdominal Infra na Paralela', 'CORE', 'BODYWEIGHT');

-- Histórico inicial de sessões executadas (alimenta consistência de 90 dias, streak e linha de base de PRs)
INSERT INTO workout_sessions (id, workout_id, workout_name, duration_seconds, completed_at) VALUES
('b0000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Push A — Força de Peito & Ombros', 2520, CURRENT_TIMESTAMP - INTERVAL '38' DAY),
('b0000001-0000-0000-0000-000000000002', '22222222-2222-2222-2222-222222222222', 'Pull B — Dorsal & Bíceps Pesado', 2340, CURRENT_TIMESTAMP - INTERVAL '24' DAY),
('b0000001-0000-0000-0000-000000000003', '33333333-3333-3333-3333-333333333333', 'Legs C — Quadríceps & Posterior', 2880, CURRENT_TIMESTAMP - INTERVAL '14' DAY),
('b0000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'Push A — Força de Peito & Ombros', 2400, CURRENT_TIMESTAMP - INTERVAL '5' DAY),
('b0000001-0000-0000-0000-000000000005', '22222222-2222-2222-2222-222222222222', 'Pull B — Dorsal & Bíceps Pesado', 2280, CURRENT_TIMESTAMP - INTERVAL '2' DAY),
('b0000001-0000-0000-0000-000000000006', '33333333-3333-3333-3333-333333333333', 'Legs C — Quadríceps & Posterior', 2760, CURRENT_TIMESTAMP - INTERVAL '1' DAY);

INSERT INTO workout_session_sets (session_id, set_order, exercise_name, repetitions, weight_kg, rest_seconds) VALUES
('b0000001-0000-0000-0000-000000000001', 0, 'Supino Reto com Barra', 6, 82.5, 150),
('b0000001-0000-0000-0000-000000000001', 1, 'Desenvolvimento Militar', 8, 45.0, 120),

('b0000001-0000-0000-0000-000000000002', 0, 'Remada Curvada Pronada', 8, 70.0, 120),
('b0000001-0000-0000-0000-000000000002', 1, 'Rosca Direta Barra W', 10, 35.0, 90),

('b0000001-0000-0000-0000-000000000003', 0, 'Agachamento Livre', 5, 110.0, 180),
('b0000001-0000-0000-0000-000000000003', 1, 'Leg Press 45°', 12, 220.0, 120),

('b0000001-0000-0000-0000-000000000004', 0, 'Supino Reto com Barra', 6, 87.5, 150),
('b0000001-0000-0000-0000-000000000004', 1, 'Supino Inclinado com Halteres', 10, 32.0, 120),
('b0000001-0000-0000-0000-000000000004', 2, 'Desenvolvimento Militar', 8, 47.5, 120),

('b0000001-0000-0000-0000-000000000005', 0, 'Barra Fixa com Carga', 8, 12.5, 120),
('b0000001-0000-0000-0000-000000000005', 1, 'Remada Curvada Pronada', 8, 72.5, 120),
('b0000001-0000-0000-0000-000000000005', 2, 'Rosca Direta Barra W', 10, 38.0, 90),

('b0000001-0000-0000-0000-000000000006', 0, 'Agachamento Livre', 5, 115.0, 180),
('b0000001-0000-0000-0000-000000000006', 1, 'Leg Press 45°', 12, 230.0, 120),
('b0000001-0000-0000-0000-000000000006', 2, 'Stiff com Barra', 10, 90.0, 120);
