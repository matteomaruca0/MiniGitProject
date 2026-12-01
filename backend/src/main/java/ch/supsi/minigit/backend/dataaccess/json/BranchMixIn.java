package ch.supsi.minigit.backend.dataaccess.json;

import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.entity.Version;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.List;

// JSON mapping of Branch, applied by EntityMixInModule
abstract class BranchMixIn {

    @JsonManagedReference
    private List<File> files;

    @JsonManagedReference
    private List<Version> versions;

    @JsonBackReference
    private Repository repository;
}
