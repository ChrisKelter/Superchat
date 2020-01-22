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
    @GeneratedValue
    private long id;

    private String name;

    @Column(nullable = false)
    private boolean isAlias;

    @Column(nullable = true)
    private long aliasOf;


    public Tag() {
        this.isAlias = false;
        this.aliasOf = 0;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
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

    public long getAliasOf() {
        return aliasOf;
    }

    public void setAliasOf(long aliasOf) {
        this.aliasOf = aliasOf;
    }
}
