package ch.supsi.minigit.frontend.controller;

public interface RepositoryEventController {
    void showNewRepoDialog();
    void createNewRepository(String repositoryName);
    void saveRepository();
}
