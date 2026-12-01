package ch.supsi.minigit.backend.dataaccess.json;

import ch.supsi.minigit.backend.business.entity.Branch;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.List;

// JSON mapping of Repository: the annotations are applied to the entity by EntityMixInModule,
// so the entity does not depend on Jackson (like orm.xml does for JPA)
abstract class RepositoryMixIn {

    @JsonManagedReference
    private List<Branch> branches;

    @JsonIgnore
    abstract Branch getCurrentBranch();
}
