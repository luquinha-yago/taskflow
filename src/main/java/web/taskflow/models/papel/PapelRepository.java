package web.taskflow.models.papel;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PapelRepository extends JpaRepository<Papel, Long> {
    public Papel findByNome(String nome);
}

