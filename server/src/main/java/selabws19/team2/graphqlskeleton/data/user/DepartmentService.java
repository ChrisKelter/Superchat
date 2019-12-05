package selabws19.team2.graphqlskeleton.data.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.infrastructure.model.Department;
import selabws19.team2.graphqlskeleton.infrastructure.repository.DepartmentJpaRepository;

import java.util.List;

@Service
public class DepartmentService {
    private final DepartmentJpaRepository departmentRepository;
    private static final Logger logger = LoggerFactory.getLogger(DepartmentService.class);

    public DepartmentService(DepartmentJpaRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    /**
     * Retrieves a List of Departments
     * @return List<Department>
     */
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    /**
     * Loads {@link Department} from database
     * @param department to load
     * @return Department
     */
    public Department load(Department department) {
        return departmentRepository.findFirstById(department.getId());
    }

    /**
     * Saves department
     * @param department to save
     * @return Department
     */
    public Department save(Department department) {
        return departmentRepository.save(department);
    }

    /**
     * Checks if department with name exists
     * @param department to check if exists
     * @return boolean
     */
    public boolean exists(Department department) {
        return departmentRepository.existsByName(department.getName());
    }

    /**
     * Deletes the given department if it is not assigned a single user
     * @param dep to delete
     */
    public void delete(Department dep) {
        Department department = load(dep);
        if (department.getUsers() == null || department.getUsers().isEmpty()) {
            departmentRepository.delete(department);
            logger.info("Department '{}' deleted", department.getName());
        }
    }
}
