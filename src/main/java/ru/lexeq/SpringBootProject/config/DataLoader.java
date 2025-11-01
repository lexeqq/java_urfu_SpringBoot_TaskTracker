package ru.lexeq.SpringBootProject.config;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.lexeq.SpringBootProject.entity.Role;
import ru.lexeq.SpringBootProject.entity.User;
import ru.lexeq.SpringBootProject.repository.RoleRepository;
import ru.lexeq.SpringBootProject.repository.UserRepository;

import java.util.Arrays;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Создание ролей
        Role adminRole = roleRepository.findByName("ROLE_ADMIN");
        if (adminRole == null) {
            adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            adminRole = roleRepository.save(adminRole); // Сохраняем и получаем управляемую сущность
        }

        Role userRole = roleRepository.findByName("ROLE_USER");
        if (userRole == null) {
            userRole = new Role();
            userRole.setName("ROLE_USER");
            userRole = roleRepository.save(userRole); // Сохраняем и получаем управляемую сущность
        }

        // Создание администратора
        User admin = userRepository.findByEmail("admin@admin.com");
        if (admin == null) {
            admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("Admin");
            admin.setEmail("admin@admin.com");
            admin.setPassword(passwordEncoder.encode("admin"));

            // Получаем управляемые сущности ролей из базы данных
            Role managedAdminRole = roleRepository.findByName("ROLE_ADMIN");
            Role managedUserRole = roleRepository.findByName("ROLE_USER");

            admin.setRoles(Arrays.asList(managedAdminRole, managedUserRole));
            userRepository.save(admin);
        }
    }
}
