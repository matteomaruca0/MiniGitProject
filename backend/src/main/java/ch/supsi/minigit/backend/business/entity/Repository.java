package ch.supsi.minigit.backend.business.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "repository")
public class Repository {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    @Column(name = "name", nullable = false, length = 50)
    private String nameRepo;


    // TODO non va persistito tanto rimane sempre false
    @Column(name = "unsaved_changes", nullable = false)
    private boolean unsavedChanges;

    @OneToOne
    @JsonManagedReference
    private Branch currentBranch;

    @OneToMany(mappedBy = "repository", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<Branch> branches;

    public Repository() {

    }

    public Repository(String nameRepo, Branch currentBranch) {
        this.nameRepo = nameRepo;
        this.currentBranch = currentBranch;
        branches = new ArrayList<>();
    }

    //Constructor used to create a new repo (Chiediamo se è possibile creare un metodo senza parametri che fa da costruttore perche il costruttore senza parametri serve ad h2)
    public Repository(String nameRepo) {
        this.nameRepo = nameRepo;
        branches = new ArrayList<>();

        Branch branchMain = new Branch("main", this);

        branches.add(branchMain);
        this.currentBranch = branchMain;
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

    public Branch getCurrentBranch() {
        return currentBranch;
    }

    public List<Branch> getBranches() {
        return branches;
    }

    //Setter
    public void setCurrentBranch(Branch currentBranch) {
        this.currentBranch = currentBranch;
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
        if (branch != null)
            return this.branches.add(branch);
        else
            return false;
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
