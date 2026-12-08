-- Dados sintéticos. Perfil demo: banco isolado e descartável.
INSERT INTO paciente (id,nome,cpf) VALUES (1001,'Paciente Demonstração A','52998224725'),(1002,'Paciente Demonstração B','11144477735');
INSERT INTO profissional (dtype,id,nome,reg_prof,especialidade,area_cirurgica) VALUES ('ClinicoGeral',1001,'Clínico Demonstração','DEMO-1',NULL,NULL),('Especialista',1002,'Especialista Demonstração','DEMO-2','Cardiologia',NULL),('Cirurgiao',1003,'Cirurgião Demonstração','DEMO-3',NULL,'Geral');
INSERT INTO sala_cirurgica (id,nome,ativa) VALUES (1001,'Sala Demonstração',TRUE);
INSERT INTO quarto (id,num_identificacao,andar,cap_max,situacao,tipo) VALUES (1001,101,1,2,'DISPONIVEL','ENFERMARIA'),(1002,102,1,1,'OCUPADO','UTI');
INSERT INTO quarto_pacientes_hospitalizados (quarto_id,pacientes_hospitalizados_id) VALUES (1002,1002);
INSERT INTO atendimento (dtype,id,paciente_id,profissional_id,data,horario,duracao_minutos,motivo,status_consulta,especialidade) VALUES ('ConsultaRotina',1001,1001,1001,'2026-11-01','09:00:00',30,'Check-up','CONCLUIDA',NULL),('ConsultaEspecializada',1002,1002,1002,'2026-11-02','10:00:00',30,'Avaliação cardíaca','CONCLUIDA','Cardiologia'),('ConsultaRotina',1003,1001,1001,'2026-11-03','09:00:00',30,'Retorno cancelado','CANCELADA',NULL),('ConsultaRotina',1004,1001,1001,'2026-10-01','09:00:00',30,'Fora do período','CONCLUIDA',NULL);
INSERT INTO atendimento (dtype,id,paciente_id,profissional_id,data,horario,duracao_minutos,prioridade,status_emergencia) VALUES ('AtendimentoEmergencia',1005,1002,1001,'2026-11-04','11:00:00',30,'ALTA','AGUARDANDO_AVALIACAO');
INSERT INTO atendimento (dtype,id,paciente_id,profissional_id,data,horario,duracao_minutos,sala_cirurgica_id,descricao,tipo_cirurgia,data_hora_prevista,data_hora_efetiva,status_procedimento) VALUES ('ProcedimentoCirurgico',1006,1001,1003,'2026-11-05','12:00:00',60,1001,'Procedimento demo','Geral','2026-11-05 12:00:00','2026-11-05 12:00:00','CONCLUIDO');
INSERT INTO atendimento (dtype,id,paciente_id,profissional_id,data,horario,duracao_minutos,quarto_id,data_entrada,data_prevista_alta) VALUES ('Internacao',1007,1002,1001,'2026-11-04','12:00:00',30,1002,'2026-11-04','2026-11-10');
-- Reinicia as sequências após os IDs sintéticos para evitar colisões.
ALTER TABLE paciente ALTER COLUMN id RESTART WITH 2001;
ALTER TABLE profissional ALTER COLUMN id RESTART WITH 2001;
ALTER TABLE quarto ALTER COLUMN id RESTART WITH 2001;
ALTER TABLE sala_cirurgica ALTER COLUMN id RESTART WITH 2001;
ALTER TABLE atendimento ALTER COLUMN id RESTART WITH 2001;
