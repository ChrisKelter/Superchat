package selabws19.team2.graphqlskeleton.domain.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Util for accessing and manipulating {@link Department}
 * @author Christopher Kelter
 * @version 1.1
 */
@Component
class DepartmentUtil {
    private final Logger logger = LoggerFactory.getLogger(DepartmentUtil.class);
    private final DepartmentRepository departmentRepository;

    public DepartmentUtil(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    /**
     * Retrieves a List of Departments
     * @return List of {@link Department}
     */
    public List<Department> loadAll() {
        return departmentRepository.findAll();
    }

    /**
     * Loads {@link Department} from database and if department with given name does
     * not exist, it will be created.
     * @param department to load
     * @return Department
     */
    public Department load(Department department) {
        if(exists(department)) {
            return departmentRepository.findFirstById(department.getId());
        }

        else {
            Department newDepartment = new Department();
            newDepartment.setName(department.getName());
            logger.info("new department with name '{}' has been created", newDepartment.getName());
            return save(newDepartment);
        }
    }

    /**
     * Save a {@link Department}
     * @param department to save
     * @return Department
     */
    public Department save(Department department) {
        return departmentRepository.save(department);
    }

    /**
     * Checks if department with name exists
     * @param department to check if exists
     * @return true if department with name exists
     */
    public boolean exists(Department department) {
        return departmentRepository.existsByName(department.getName());
    }

    /**
     * Deletes the given department if it is not assigned to a single user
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
