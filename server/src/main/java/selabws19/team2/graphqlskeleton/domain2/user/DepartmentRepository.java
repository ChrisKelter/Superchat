package selabws19.team2.graphqlskeleton.domain2.user;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.domain2.user.Department;

interface DepartmentRepository extends JpaRepository<Department, Long> {
    boolean existsByName(String name);
    Department findFirstById(Long id);
}
