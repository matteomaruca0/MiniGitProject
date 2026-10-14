package ch.supsi.minigit.backend.business.model;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryModelTest {

    //Has to create a new Repo with the initial main branch
    @Test
    public void newRepoTest(){
        RepositoryModel rpmodel = new RepositoryModel();

        rpmodel.newRepository("minigit");

        assertNotNull(rpmodel.getCurrentRepository());
        assertEquals("minigit", rpmodel.getCurrentRepository().getNameRepo());
        assertEquals("main", rpmodel.getCurrentRepository().getBranches().getFirst().getNameBranch());
    }
}
