package ch.supsi.minigit.backend.business.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "files")
public class File {

    // the longest name the database can save
    public static final int MAX_NAME_LENGTH = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = MAX_NAME_LENGTH, nullable = false)
    private String nameFile;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String contentFile;

    @Column(name = "saved_content", columnDefinition = "TEXT")
    private String savedContent;

    @Column(name = "committed_content", columnDefinition = "TEXT")
    private String committedContent;

    @Column(name = "last_modified", nullable = false)
    private LocalDateTime lastModified;

    // null if the file was never committed
    @Column(name = "last_commit")
    private LocalDateTime lastCommit;

    @ManyToOne
    @JoinColumn(name = "branch_id", nullable = false)
    @JsonBackReference
    private Branch branch;

    public File() {
    }

    public File(String nameFile, String contentFile, Branch branch) {
        this.nameFile = nameFile;
        this.contentFile = contentFile;
        this.savedContent = contentFile;
        this.committedContent = null;
        this.lastModified = LocalDateTime.now();
        this.lastCommit = null;
        this.branch = branch;
    }

    //Getter
    public Long getId() {
        return id;
    }

    public String getNameFile() {
        return nameFile;
    }

    public String getContentFile() {
        return contentFile;
    }

    public String getSavedContent() {
        return this.savedContent == null ? this.contentFile : this.savedContent;
    }

    public String getCommittedContent() {
        return committedContent;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public LocalDateTime getLastCommit() {
        return lastCommit;
    }

    public Branch getBranch() {
        return branch;
    }

    //Setter
    public void setContentFile(String contentFile) {
        this.contentFile = contentFile;
    }

    public void setSavedContent(String savedContent) {
        this.savedContent = savedContent;
    }

    public void setCommittedContent(String committedContent) {
        this.committedContent = committedContent;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public void setLastCommit(LocalDateTime lastCommit) {
        this.lastCommit = lastCommit;
    }

    public void setBranch(Branch branch) {
        this.branch = branch;
    }

    //DeepCopy
    public File deepCopy(Branch newBranch){
        File copy = new File();
        copy.nameFile = this.nameFile;
        copy.contentFile = this.contentFile;
        copy.savedContent = this.savedContent;
        copy.committedContent = this.committedContent;
        copy.lastModified = this.lastModified;
        copy.lastCommit = this.lastCommit;
        copy.branch = newBranch;
        return copy;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        File file = (File) o;
        return Objects.equals(nameFile, file.nameFile) && Objects.equals(branch, file.branch);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nameFile, branch);
    }
}
