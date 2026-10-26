package ch.supsi.minigit.backend.business.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "branches")
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 50, nullable = false)
    private String nameBranch;

    @Column(name = "last_commit_message", length = 200)
    private String lastCommitMessage;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<File> files = new ArrayList<>();

    @ManyToOne
    @JsonBackReference
    private Repository repository;

    public Branch() {
    }

    public Branch(String nameBranch, Repository repository) {
        this.nameBranch = nameBranch;
        this.repository = repository;
        this.files = new ArrayList<>();
    }

    //Getter
    public Long getId() {
        return id;
    }

    public String getNameBranch() {
        return nameBranch;
    }

    public String getLastCommitMessage() {
        return lastCommitMessage;
    }

    public List<File> getFiles() {
        return files;
    }

    public Repository getRepository() {
        return repository;
    }

    //Setter
    public void setLastCommitMessage(String lastCommitMessage) {
        this.lastCommitMessage = lastCommitMessage;
    }

    //Methods
    public boolean addFile(File file){
        if (file != null)
            return this.files.add(file);
        else
            return false;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Branch branch = (Branch) o;
        return Objects.equals(nameBranch, branch.nameBranch) && Objects.equals(repository, branch.repository);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nameBranch, repository);
    }
}
