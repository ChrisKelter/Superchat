package selabws19.team2.graphqlskeleton.domain.systemSettings;

import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.HashSet;
import java.util.Set;

@Entity
public class SystemSettings {

    @Id
    @GeneratedValue
    private Long id;

    @ElementCollection
    private Set<String> supportedFileTypes;

    @ElementCollection
    private Set<String> chosenFileTypes;

    private Integer maxUploadSize;

    public SystemSettings() {
        this.supportedFileTypes = new HashSet<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Set<String> getSupportedFileTypes() {
        return supportedFileTypes;
    }

    public void setSupportedFileTypes(Set<String> supportedFileTypes) {
        this.supportedFileTypes = supportedFileTypes;
    }

    public Set<String> getChosenFileTypes() {
        return chosenFileTypes;
    }

    public void setChosenFileTypes(Set<String> chosenFileTypes) {
        this.chosenFileTypes = chosenFileTypes;
    }

    public Integer getMaxUploadSize() {
        return maxUploadSize;
    }

    public void setMaxUploadSize(Integer maxUploadSize) {
        this.maxUploadSize = maxUploadSize;
    }
}
