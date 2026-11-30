package ch.supsi.minigit.backend.business.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "branches", uniqueConstraints = @UniqueConstraint(columnNames = {"repository_id", "name"}))
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public static final int MAX_NAME_LENGTH = 50;

    @Column(name = "name", length = MAX_NAME_LENGTH, nullable = false)
    private String nameBranch;

    @Column(name = "last_commit_message", length = 200)
    private String lastCommitMessage;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT) //visto che è una lista annidata potrebbe dare MultipleBagFetchException
    @JsonManagedReference
    private List<File> files = new ArrayList<>();

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @JsonManagedReference
    private List<Version> versions = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "repository_id", nullable = false)
    @JsonBackReference
    private Repository repository;

    @Transient
    private List<String> deletedFiles = new ArrayList<>();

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

    public List<Version> getVersions() {
        return versions;
    }

    public Repository getRepository() {
        return repository;
    }

    public List<String> getDeletedFiles() {
        return deletedFiles;
    }

    //Setter
    public void setLastCommitMessage(String lastCommitMessage) {
        this.lastCommitMessage = lastCommitMessage;
    }

    public void setRepository(Repository repository) {
        this.repository = repository;
    }

    //Methods
    public boolean addFile(File file){
        if (file != null)
            return this.files.add(file);
        else
            return false;
    }

    public boolean addVersion(Version version) {
        if (version == null || version.getBranch() != this)
            return false;
        return this.versions.add(version);
    }

    public void commit(String message, List<String> fileNames) {
        this.lastCommitMessage = message;
        LocalDateTime committedAt = LocalDateTime.now();

        for (String fileName : fileNames) {
            commitFile(fileName, committedAt);
        }

        addVersion(createVersion(message, committedAt));
    }

    private void commitFile(String fileName, LocalDateTime committedAt) {
        for (File file : files) {
            if (file.getNameFile().equals(fileName)) {
                file.setCommittedContent(file.getContentFile());
                file.setLastCommit(committedAt);
                break;
            }
        }
        deletedFiles.remove(fileName);
    }

    private Version createVersion(String message, LocalDateTime committedAt) {
        Map<String, String> committedFiles = new LinkedHashMap<>();
        for (File file : files) {
            if (file.getCommittedContent() != null) {
                committedFiles.put(file.getNameFile(), file.getCommittedContent());
            }
        }

        return new Version(nextVersionNumber(), message, committedFiles, committedAt, this);
    }

    private int nextVersionNumber() {
        return versions.stream()
                .mapToInt(Version::getNumber)
                .max()
                .orElse(0) + 1;
    }

    public Branch deepCopy(String newName){
        Branch copy = new Branch(newName, this.repository);
        for (File f : this.files) {
            copy.getFiles().add(f.deepCopy(copy));
        }
        return copy;
    }

    // a copy of the whole branch (files, versions and last commit) for another repository, without the ids of the database
    public Branch copyFor(Repository newRepository){
        Branch copy = new Branch(this.nameBranch, newRepository);
        copy.lastCommitMessage = this.lastCommitMessage;
        for (File f : this.files) {
            copy.files.add(f.deepCopy(copy));
        }
        for (Version v : this.versions) {
            Version versionCopy = v.copy();
            versionCopy.setBranch(copy);
            copy.versions.add(versionCopy);
        }
        copy.deletedFiles.addAll(this.deletedFiles);
        return copy;
    }

    public void mergeFrom(Branch source){
        this.lastCommitMessage = source.lastCommitMessage;

        if (this == source) {
            return;
        }

        List<File> copied = source.files.stream()
                .map(file -> file.deepCopy(this))
                .toList();

        this.files.clear();
        this.files.addAll(copied);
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
