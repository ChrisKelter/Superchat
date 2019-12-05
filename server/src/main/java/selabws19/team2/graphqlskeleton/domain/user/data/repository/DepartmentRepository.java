package selabws19.team2.graphqlskeleton.domain.user.data.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.user.data.model.DepartmentDomain;
import selabws19.team2.graphqlskeleton.infrastructure.model.Department;
import selabws19.team2.graphqlskeleton.infrastructure.repository.DepartmentJpaRepository;

import java.util.List;

@Repository
public class DepartmentRepository {
    private final Logger logger = LoggerFactory.getLogger(DepartmentRepository.class);
    private final DepartmentJpaRepository departmentJpaRepository;
    private final ModelFactory modelFactory;

    public DepartmentRepository(
            DepartmentJpaRepository departmentJpaRepository,
            ModelFactory modelFactory) {
        this.departmentJpaRepository = departmentJpaRepository;
        this.modelFactory = modelFactory;
    }

    /**
     * Retrieves a List of Departments
     * @return List<Department>
     */
    public List<DepartmentDomain> loadAll() {
        List<Department> departmentsInf = departmentJpaRepository.findAll();
        return modelFactory.createList(departmentsInf, DepartmentDomain.class);
    }

    /**
     * Loads {@link Department} from database
     * @param department to load
     * @return Department
     */
    public DepartmentDomain load(DepartmentDomain department) {
        Department departmentInf = departmentJpaRepository.findFirstById(department.getId());
        return modelFactory.create(departmentInf, DepartmentDomain.class);
    }

    /**
     * Saves department
     * @param department to save
     * @return Department
     */
    public DepartmentDomain save(DepartmentDomain department) {
        Department departmentInf = modelFactory.create(department, Department.class);
        departmentInf = departmentJpaRepository.save(departmentInf);
        return modelFactory.create(departmentInf, DepartmentDomain.class);
    }

    /**
     * Checks if department with name exists
     * @param department to check if exists
     * @return boolean
     */
    public boolean exists(DepartmentDomain department) {
        return departmentJpaRepository.existsByName(department.getName());
    }

    /**
     * Deletes the given department if it is not assigned a single user
     * @param dep to delete
     */
    public void delete(DepartmentDomain dep) {
        DepartmentDomain department = load(dep);
        if (department.getUsers() == null || department.getUsers().isEmpty()) {
            Department departmentInf = modelFactory.create(department, Department.class);
            departmentJpaRepository.delete(departmentInf);
            logger.info("Department '{}' deleted", department.getName());
        }
    }
}
