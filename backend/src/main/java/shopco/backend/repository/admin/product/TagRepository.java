package shopco.backend.repository.admin.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import shopco.backend.model.Tag;

@Repository
public interface TagRepository extends JpaRepository<Tag, String> {
    
    // Find tag by name
    Tag findByName(String name);
    
    // Find tag by slug
    Tag findBySlug(String slug);
    
    // Check if tag name exists
    boolean existsByName(String name);
    
    // Check if tag slug exists
    boolean existsBySlug(String slug);
}
