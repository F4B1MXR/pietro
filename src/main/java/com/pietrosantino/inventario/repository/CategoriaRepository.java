package com.pietrosantino.inventario.repository;

import com.pietrosantino.inventario.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    List<Categoria> findAllByOrderByNombreCategoriaAsc();
}
