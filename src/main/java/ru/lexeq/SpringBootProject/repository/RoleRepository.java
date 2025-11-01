package ru.lexeq.SpringBootProject.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.lexeq.SpringBootProject.entity.Role;

import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    Role findByName(String name);
    List<Role> findAll();
}
