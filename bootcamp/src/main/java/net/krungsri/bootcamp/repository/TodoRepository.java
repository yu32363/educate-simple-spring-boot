package net.krungsri.bootcamp.repository;

import net.krungsri.bootcamp.entity.TodoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<TodoEntity, Long> {}
