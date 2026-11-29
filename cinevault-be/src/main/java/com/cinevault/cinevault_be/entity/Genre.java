package com.cinevault.cinevault_be.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Entity 
@Table(name = "genres")
public class Genre extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false, unique = true, length = 60)
    private String slug;
    
    @ManyToMany(mappedBy = "genres")
    private Set<Movie> movies = new HashSet<>();  //aynı film aynı listede 2 kez görünmez

    public Genre(String name, String slug) {
        this.name = name;
        this.slug = slug;
    }
    
}
