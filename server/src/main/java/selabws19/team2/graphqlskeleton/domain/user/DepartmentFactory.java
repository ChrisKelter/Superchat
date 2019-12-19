package selabws19.team2.graphqlskeleton.domain.user;

import selabws19.team2.graphqlskeleton.domain.ModelFactory;

import java.util.List;

class DepartmentFactory extends ModelFactory {
    public static DepartmentDTO createDTO(Department department) {
        return create(department, DepartmentDTO.class);
    }

    public static List<DepartmentDTO> createDTO(List<Department> departments) {
        return createList(departments, DepartmentDTO.class);
    }

    public static Department createEntity(DepartmentDTO departmentDTO) {
        return create(departmentDTO, Department.class);
    }
}
