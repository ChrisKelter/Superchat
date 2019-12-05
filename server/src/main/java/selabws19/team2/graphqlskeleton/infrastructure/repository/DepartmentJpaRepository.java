package selabws19.team2.graphqlskeleton.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.model.Department;

public interface DepartmentJpaRepository extends JpaRepository<Department, Long> {
    boolean existsByName(String name);
    Department findFirstById(Long id);
}
