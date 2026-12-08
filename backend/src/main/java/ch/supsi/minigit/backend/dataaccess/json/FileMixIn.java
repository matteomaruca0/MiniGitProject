package ch.supsi.minigit.backend.dataaccess.json;

import ch.supsi.minigit.backend.business.entity.Branch;
import com.fasterxml.jackson.annotation.JsonBackReference;

// JSON mapping of File, applied by EntityMixInModule
abstract class FileMixIn {

    @JsonBackReference
    private Branch branch;
}
