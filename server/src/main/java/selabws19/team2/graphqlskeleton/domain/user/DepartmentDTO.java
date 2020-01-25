package selabws19.team2.graphqlskeleton.domain.user;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * Representing the DTO of {@link Department}
 * @author Christopher Kelter
 * @version 1.1
 */
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class DepartmentDTO {
    private long id;
    private String name;
}
