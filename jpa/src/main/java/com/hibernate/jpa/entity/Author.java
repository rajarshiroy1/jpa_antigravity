package com.hibernate.jpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.DynamicUpdate;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "author")
@DynamicUpdate
@Data
public class Author {
    @Id
    private Long id;
    private String name;
    private String nationality;
    private Integer age;

    // Lazy loading is default for OneToMany
    @OneToMany(mappedBy = "author")
    private List<Book> books = new ArrayList<>();

    // Getters and Setters...
    public String getName() { return name; }
    public List<Book> getBooks() { return books; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public void setName(String name) { this.name = name; }
}