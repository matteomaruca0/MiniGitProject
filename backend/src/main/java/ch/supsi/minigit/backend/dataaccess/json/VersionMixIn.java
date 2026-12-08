package ch.supsi.minigit.backend.dataaccess.json;

import ch.supsi.minigit.backend.business.entity.Branch;
import com.fasterxml.jackson.annotation.JsonBackReference;

abstract class VersionMixIn {

    @JsonBackReference
    private Branch branch;
}
