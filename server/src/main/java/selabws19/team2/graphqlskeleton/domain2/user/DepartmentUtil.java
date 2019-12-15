package selabws19.team2.graphqlskeleton.domain2.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.user.data.model.DepartmentDomain;

import java.util.List;

@Component
public class DepartmentUtil {
    private final Logger logger = LoggerFactory.getLogger(DepartmentUtil.class);
    private final DepartmentRepository departmentRepository;

    public DepartmentUtil(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }


    /**
     * Retrieves a List of Departments
     * @return List<Department>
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
            return save(newDepartment);
        }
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
