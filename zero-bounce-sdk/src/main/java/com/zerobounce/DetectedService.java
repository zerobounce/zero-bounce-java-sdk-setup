package com.zerobounce;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * One integration or service found on the domain, as listed in
 * {@link DomainDetectedServices}.
 */
public class DetectedService {

    @NotNull
    @com.google.gson.annotations.JsonAdapter(value = StrictTypes.NullAsEmptyText.class, nullSafe = false)
    private String name = "";

    @NotNull
    @com.google.gson.annotations.JsonAdapter(value = StrictTypes.NullAsEmptyText.class, nullSafe = false)
    private String key = "";

    @NotNull
    @com.google.gson.annotations.JsonAdapter(value = StrictTypes.NullAsEmptyText.class, nullSafe = false)
    private String category = "";

    public @NotNull String getName() {
        return name;
    }

    public void setName(@NotNull String name) {
        this.name = name;
    }

    public @NotNull String getKey() {
        return key;
    }

    public void setKey(@NotNull String key) {
        this.key = key;
    }

    public @NotNull String getCategory() {
        return category;
    }

    public void setCategory(@NotNull String category) {
        this.category = category;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DetectedService that = (DetectedService) o;
        return Objects.equals(name, that.name) && Objects.equals(key, that.key)
                && Objects.equals(category, that.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, key, category);
    }

    @Override
    public String toString() {
        return "DetectedService{" +
                "name='" + name + '\'' +
                ", key='" + key + '\'' +
                ", category='" + category + '\'' +
                '}';
    }
}
