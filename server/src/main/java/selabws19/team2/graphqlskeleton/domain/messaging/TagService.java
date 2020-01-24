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
     * Method to update a tag.
     * @return true or false
     */
    @PreAuthorize("hasAnyAuthority('ADMIN')")
    public TagDTO updateTag(TagDTO tag) {
        Tag edited = tagRepository.findById(tag.getId())
          .orElse(tagFactory.crateDomain(tag));

        if (tag.isAlias()) {
            try {
                Tag origin = tagRepository.findById(tag.getAliasOf()).orElse(null);
                if (origin.isAlias()) {
                    throw new Exception("Origin tag is already an alias!");
                }
            } catch (Exception e) {
                logger.info("Tag {} could not be set as an alias and was therefore not updated!", edited.getId());
                return null;
            }
        }

        edited.setName(tag.getName());
        edited.setAlias(tag.getIsAlias());
        edited.setAliasOf(tag.getAliasOf());
        Tag saved = tagRepository.save(edited);
        return tagFactory.createDTO(saved);
    }
}
