package selabws19.team2.graphqlskeleton.domain.messaging;

import javax.persistence.*;

/**
 * Entity representing a Tag.
 *
 * @author ..., Lukas Dötlinger
 */
@Entity
class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(nullable = false)
    private boolean isAlias;

    private Long aliasOf;


    public Tag() {
        this.isAlias = false;
    }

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

    public boolean isAlias() {
        return isAlias;
    }

    public void setAlias(boolean alias) {
        isAlias = alias;
    }

    public Long getAliasOf() {
        return aliasOf;
    }

    public void setAliasOf(Long aliasOf) {
        this.aliasOf = aliasOf;
    }
}
