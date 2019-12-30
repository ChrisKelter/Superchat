package selabws19.team2.graphqlskeleton.domain.messaging;

import javax.persistence.*;
import java.util.Set;


@Entity
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;


    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    Set<Message> messages;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
