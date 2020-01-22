package selabws19.team2.graphqlskeleton.domain.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;

import java.io.Serializable;
import java.util.Collection;

/**
 * Service class for Tag Entity.
 *
 * @author ..., Lukas Dötlinger
 */

@Service
public class TagService implements Serializable {

    @Autowired
    private TagRepository tagRepository;

    private final TagFactory tagFactory;


    private Logger logger = LoggerFactory.getLogger(TagService.class);

    public TagService(TagFactory tagFactory) {
        this.tagFactory = tagFactory;
    }

    public Collection<TagDTO> getAllTags() {
        return tagFactory.createDTOSet(tagRepository.findAll());
    }

    /**
     * @return Collection of TagDTOs that are original tags, meaning they are not an alias of any other tag.
     */
    public Collection<TagDTO> getAllOriginTags() {
        return tagFactory.createDTOSet(tagRepository.findTagsByIsAlias(false));
    }

    /**
     * @return Collection of TagDTOs that are aliases of given tagDTO.
     */
    public Collection<TagDTO> getAliasesForTag(TagDTO tagDTO) {
        return tagFactory.createDTOSet(tagRepository.findTagsByAliasOf(tagDTO.getId()));
    }

    @PreAuthorize("hasAuthority('USER')")
    public TagDTO create(TagDTO tagDTO){
        Tag tag = tagFactory.crateDomain(tagDTO);
        tag.setName(tag.getName().toLowerCase());
        logger.info("New Tag {} created", tag.getName());
        Tag savedTag = tagRepository.save(tag);
        return tagFactory.createDTO(savedTag);
    }

    /**
     * Set tag as alias of another.
     * @param aliasId tag-id to be marked as an alias
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    public boolean combineTags(long originId, long aliasId) {
        Tag origin = tagRepository.findById(originId).orElse(null);
        Tag alias = tagRepository.findById(aliasId).orElse(null);
        try {
            if (origin == null || alias == null) {
                throw new Exception("Submitted Id's were not found!");
            }
            if (origin.isAlias()) {
                throw new Exception("Origin tag is already an alias!");
            }

            alias.setAlias(true);
            alias.setAliasOf(originId);
            logger.info("Tag {} was set as alias of {}",alias.getId(), origin.getId());
            tagRepository.save(alias);

            return true;
        } catch(Exception e) {
            //TODO: Log exception
            return false;
        }
    }
}
