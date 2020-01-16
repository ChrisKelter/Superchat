package selabws19.team2.graphqlskeleton.domain.systemSettings;

import java.util.Set;

public class SystemSettingsDTO {

    public Long id;
    public Set<String> supportedFileTypes;
    private Set<String> chosenFileTypes;
    public Integer maxUploadSize;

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
