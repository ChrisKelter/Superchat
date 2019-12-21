package selabws19.team2.graphqlskeleton.domain.user;

import selabws19.team2.graphqlskeleton.domain.ModelFactory;

import java.util.List;

/**
 * Factory for converting {@link Department} to {@link DepartmentDTO} and back
 * @author Christopher Kelter
 * @version  1.0
 */
class DepartmentFactory extends ModelFactory {

    /**
     * Converts {@link Department} to {@link DepartmentDTO}
     * @param department to convert
     * @return {@link Department}
     */
    public static DepartmentDTO createDTO(Department department) {
        return create(department, DepartmentDTO.class);
    }

    /**
     * Converts List of {@link Department} to List of {@link DepartmentDTO}
     * @param departments to convert
     * @return List of  {@link DepartmentDTO}
     */
    public static List<DepartmentDTO> createDTO(List<Department> departments) {
        return createList(departments, DepartmentDTO.class);
    }

    /**
     * Converts {@link DepartmentDTO} to {@link Department}
     * @param departmentDTO to convert
     * @return {@link Department}
     */
    public static Department createEntity(DepartmentDTO departmentDTO) {
        return create(departmentDTO, Department.class);
    }
}
