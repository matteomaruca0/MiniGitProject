package ch.supsi.minigit.backend.dataaccess.json;

import ch.supsi.minigit.backend.business.entity.Branch;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.List;

abstract class RepositoryMixIn {

    @JsonManagedReference
    private List<Branch> branches;

    @JsonIgnore
    abstract Branch getCurrentBranch();
}
