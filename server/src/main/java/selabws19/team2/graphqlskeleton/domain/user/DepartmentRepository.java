package selabws19.team2.graphqlskeleton.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;

interface DepartmentRepository extends JpaRepository<Department, Long> {
    boolean existsByName(String name);
    Department findFirstById(Long id);
}
