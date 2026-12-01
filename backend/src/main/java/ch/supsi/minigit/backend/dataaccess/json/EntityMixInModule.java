package ch.supsi.minigit.backend.dataaccess.json;

import ch.supsi.minigit.backend.business.entity.Branch;
import ch.supsi.minigit.backend.business.entity.File;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.entity.Version;
import com.fasterxml.jackson.databind.module.SimpleModule;

// Registers the JSON mapping of the entities (the mix-ins) on an ObjectMapper:
// the Jackson counterpart of orm.xml, so the business entities stay free of framework annotations
public class EntityMixInModule extends SimpleModule {

    public EntityMixInModule() {
        super("EntityMixInModule");
        setMixInAnnotation(Repository.class, RepositoryMixIn.class);
        setMixInAnnotation(Branch.class, BranchMixIn.class);
        setMixInAnnotation(Version.class, VersionMixIn.class);
        setMixInAnnotation(File.class, FileMixIn.class);
    }
}
