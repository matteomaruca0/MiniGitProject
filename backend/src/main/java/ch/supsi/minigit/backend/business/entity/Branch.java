package ch.supsi.minigit.backend.business.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.time.LocalDateTime;
import java.util.Map;

public class Branch {

    private Long id;

    public static final int MAX_NAME_LENGTH = 50;

    private String nameBranch;

    private String lastCommitMessage;

    private List<File> files = new ArrayList<>();

    private List<Version> versions = new ArrayList<>();

    private Repository repository;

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

    // read-only views: the lists are changed only through the methods of the branch
    public List<File> getFiles() {
        return Collections.unmodifiableList(files);
    }

    public List<Version> getVersions() {
        return Collections.unmodifiableList(versions);
    }

    public Repository getRepository() {
        return repository;
    }

    public List<String> getDeletedFiles() {
        return Collections.unmodifiableList(deletedFiles);
    }

    //Setter
    public void setLastCommitMessage(String lastCommitMessage) {
        this.lastCommitMessage = lastCommitMessage;
    }

    public void setRepository(Repository repository) {
        this.repository = repository;
    }

    //Methods
    // a file created again with the name of a deleted one is no longer deleted
    public boolean addFile(File file){
        if (file == null)
            return false;

        this.deletedFiles.remove(file.getNameFile());
        return this.files.add(file);
    }

    // a removed file that was committed is deleted: the next commit leaves it out of the version
    public boolean removeFile(File file){
        if (file == null || !this.files.remove(file))
            return false;

        if (file.getCommittedContent() != null && !this.deletedFiles.contains(file.getNameFile()))
            this.deletedFiles.add(file.getNameFile());
        return true;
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
            copy.files.add(f.deepCopy(copy));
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
