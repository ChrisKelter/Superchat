package selabws19.team2.graphqlskeleton.domain.messaging.DTO;


import lombok.EqualsAndHashCode;

import java.util.HashSet;
import java.util.Set;

@EqualsAndHashCode(of = "id")
public class TagDTO {
    private long id;
    private String name;
    private boolean isAlias;
    private long aliasOf;
    private Set<MessageDTO> messages=new HashSet<>();;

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

    public boolean getIsAlias() {
        return isAlias;
    }

    public void setIsAlias(boolean alias) {
        isAlias = alias;
    }

    public long getAliasOf() { return aliasOf; }

    public void setAliasOf(long aliasOf) { this.aliasOf = aliasOf; }
}
