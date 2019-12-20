package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Collection;

@Service
public class TagService implements Serializable {
    @Autowired
    private TagRepository tagRepository;

    public Collection<Tag> getAllTags() { return tagRepository.findAll(); }

    public Tag getTag(String name) { return tagRepository.findByName(name); }

}
