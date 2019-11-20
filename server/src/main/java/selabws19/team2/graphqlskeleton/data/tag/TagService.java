package selabws19.team2.graphqlskeleton.data.tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Collection;

@Service
public class TagService implements Serializable {
    @Autowired
    private TagRepository tagRepository;

    @PreAuthorize("hasAuthority('ADMIN') or #username eq authentication.name")
    public Collection<Tag> getAllTags() { return tagRepository.findAll(); }

    @PreAuthorize("hasAuthority('ADMIN') or #username eq authentication.name")
    public Tag getTag(String name) { return tagRepository.findByName(name); }

}
