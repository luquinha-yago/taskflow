ALTER TABLE public.funcionario
    ADD COLUMN codigo_usuario bigserial;

ALTER TABLE public.funcionario
    ADD CONSTRAINT fk_funcionario_usuario
        FOREIGN KEY (codigo_usuario) REFERENCES usuario (codigo);