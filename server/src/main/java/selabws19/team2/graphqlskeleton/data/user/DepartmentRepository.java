package selabws19.team2.graphqlskeleton.data.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    boolean existsByName(String name);
    Department findFirstById(Long id);
}
