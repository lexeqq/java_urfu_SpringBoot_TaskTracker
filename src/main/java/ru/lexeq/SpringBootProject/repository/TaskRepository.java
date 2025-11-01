package ru.lexeq.SpringBootProject.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.lexeq.SpringBootProject.entity.Task;
import ru.lexeq.SpringBootProject.entity.User;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Integer> {

    List<Task> findByUserOrderByDueDateAsc(User user);

    List<Task> findByUserOrderByDueDateAscCreatedDateAsc(User user);

    @Query("SELECT t FROM Task t ORDER BY t.dueDate ASC, t.createdDate ASC")
    List<Task> findAllOrderByDueDate();

    @Query("SELECT t FROM Task t WHERE t.user = :user ORDER BY t.dueDate ASC")
    List<Task> findUserTasksWithDeadline(@Param("user") User user);

    List<Task> findByUserIdOrderByDueDateAsc(Integer userId);
}
