package ru.lexeq.SpringBootProject.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.lexeq.SpringBootProject.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    User findByEmail(String email);
}
