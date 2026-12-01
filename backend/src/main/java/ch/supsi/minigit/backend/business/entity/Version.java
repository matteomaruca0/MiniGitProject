package ch.supsi.minigit.backend.business.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class Version {

    private Long id;

    private int number;

    private String message;

    private LocalDateTime createdAt;

    private Map<String, String> files = new LinkedHashMap<>(); // nomeFile -> contenutoFile

    @JsonBackReference
    private Branch branch;

    public Version() {
    }

    public Version(int number, String message, Map<String, String> files, Branch branch) {
        this.number = number;
        this.message = message;
        this.createdAt = LocalDateTime.now();
        this.files = new LinkedHashMap<>(files);
        this.branch = branch;
    }

    public Version(int number, String message, Map<String, String> files,
                   LocalDateTime createdAt, Branch branch) {
        this.number = number;
        this.message = message;
        this.createdAt = createdAt;
        this.files = new LinkedHashMap<>(files);
        this.branch = branch;
    }

    public Long getId() {
        return id;
    }

    public int getNumber() {
        return number;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Map<String, String> getFiles() {
        return new LinkedHashMap<>(files);
    }

    public Version copy() {
        return new Version(number, message, new LinkedHashMap<>(files), createdAt, branch);
    }

    public Branch getBranch() {
        return branch;
    }

    public void setBranch(Branch branch) {
        this.branch = branch;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Version version = (Version) o;
        return number == version.number && Objects.equals(branch, version.branch);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, branch);
    }
}
