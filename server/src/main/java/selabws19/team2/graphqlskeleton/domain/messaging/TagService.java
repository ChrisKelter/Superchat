package selabws19.team2.graphqlskeleton.domain.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;

import java.io.Serializable;
import java.util.Collection;

@Service
public class TagService implements Serializable {
    @Autowired
    private TagRepository tagRepository;

    private final TagFactory tagFactory;


    private Logger logger= LoggerFactory.getLogger(TagService.class);

    public TagService(TagFactory tagFactory) {
        this.tagFactory = tagFactory;
    }

    public Collection<TagDTO> getAllTags() {
        return tagFactory.createDTOSet(tagRepository.findAll());
    }

    @PreAuthorize("hasAuthority('USER')")
    public TagDTO create(TagDTO tagDTO){
        Tag tag= tagFactory.crateDomain(tagDTO);
        logger.info("New Tag {} created", tag.getName());
        Tag savedTag= tagRepository.save(tag);
        return tagFactory.createDTO(savedTag);
    }
}
