package ch.supsi.minigit.backend.business.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "repository")
public class Repository {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "name", nullable = false, length = 50, unique = true)
    private String nameRepo;

    @Transient
    private boolean unsavedChanges;

    @Column(name = "current_branch_name", length = 50)
    private String currentBranchName;

    @Column(name = "last_commit_message", length = 200)
    private String lastCommitMessage;

    @OneToMany(mappedBy = "repository", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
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

    public String getLastCommitMessage() {
        return lastCommitMessage;
    }

    @JsonIgnore
    public Branch getCurrentBranch(){
        return branches.stream()
                .filter(b -> b.getNameBranch().equals(currentBranchName))
                .findFirst()
                .orElse(null);
    }

    public List<Branch> getBranches() {
        return branches;
    }

    //Setter
    public void setCurrentBranch(Branch currentBranch) {
        this.currentBranchName = currentBranch == null ? null : currentBranch.getNameBranch();
    }

    public void setCurrentBranchName(String currentBranchName) {
        this.currentBranchName = currentBranchName;
    }

    public void setLastCommitMessage(String lastCommitMessage) {
        this.lastCommitMessage = lastCommitMessage;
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
    public boolean addBranch(Branch branch){
        if (branch == null || branch.getRepository() != this)
            return false;

        return this.branches.add(branch);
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
