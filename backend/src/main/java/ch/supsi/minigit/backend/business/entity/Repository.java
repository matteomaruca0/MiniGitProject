package ch.supsi.minigit.backend.business.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Repository {
    private Long id;
    private String nameRepo;

    // never persisted: JPA skips transient fields. Not listed in orm.xml as <transient>: Hibernate looks for a
    // get/is method of the property and, since hasUnsavedChanges is not one, warns that it is not found
    private transient boolean unsavedChanges;

    private String currentBranchName;

    private List<Branch> branches = new ArrayList<>();

    public Repository() {

    }

    //Constructor used to create a new repo (Chiediamo se è possibile creare un metodo senza parametri che fa da costruttore perche il costruttore senza parametri serve ad h2)
    public Repository(String nameRepo) {
        this.nameRepo = nameRepo;

        Branch branchMain = new Branch("main", this);

        branches.add(branchMain);
        this.currentBranchName = branchMain.getNameBranch();
    }

    //Getter
    public Long getId() {
        return id;
    }

    public String getNameRepo() {
        return nameRepo;
    }

    public boolean hasUnsavedChanges() {
        return unsavedChanges;
    }

    public String getCurrentBranchName() {
        return currentBranchName;
    }

    public Branch getCurrentBranch(){
        return branches.stream()
                .filter(b -> b.getNameBranch().equals(currentBranchName))
                .findFirst()
                .orElse(null);
    }

    public List<Branch> getBranches() {
        return Collections.unmodifiableList(branches);
    }

    //Setter
    public void setCurrentBranch(Branch currentBranch) {
        this.currentBranchName = currentBranch == null ? null : currentBranch.getNameBranch();
    }

    public void setCurrentBranchName(String currentBranchName) {
        this.currentBranchName = currentBranchName;
    }

    public void setName(String repositoryName) {
        this.nameRepo = repositoryName;
    }

    public void markUnsavedChanges() {
        this.unsavedChanges = true;
    }

    public void clearUnsavedChanges() {
        this.unsavedChanges = false;
    }

    //Methods
    public void addBranch(Branch branch){
        if (branch == null || branch.getRepository() != this)
            return;

        this.branches.add(branch);
    }

    public void removeBranch(Branch branch) {
        if (branch == null || branch.getRepository() != this)
            return;

        this.branches.remove(branch);
    }

    // a copy of the whole repository under another name, without the ids of the database:
    // "save as" saves the copy, so the repository saved under the old name is not renamed
    public Repository copyAs(String repositoryName){
        Repository copy = new Repository();
        copy.nameRepo = repositoryName;
        copy.currentBranchName = this.currentBranchName;
        copy.unsavedChanges = this.unsavedChanges;
        for (Branch branch : this.branches) {
            copy.branches.add(branch.copyFor(copy));
        }
        return copy;
    }

    public Optional<Branch> findBranchByName(String branchName){
        return branches.stream()
                .filter(branch -> branch.getNameBranch().equals(branchName))
                .findFirst();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Repository that = (Repository) o;
        return Objects.equals(nameRepo, that.nameRepo);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(nameRepo);
    }


}
