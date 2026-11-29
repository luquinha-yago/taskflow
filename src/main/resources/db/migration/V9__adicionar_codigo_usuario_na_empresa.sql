ALTER TABLE public.empresa
    ADD COLUMN codigo_usuario bigserial;

ALTER TABLE public.empresa
    ADD CONSTRAINT fk_empresa_usuario
    FOREIGN KEY (codigo_usuario) REFERENCES usuario (codigo);