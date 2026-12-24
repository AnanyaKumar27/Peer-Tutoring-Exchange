package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "tutor_profiles", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class TutorProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120) private String name;
    @Column(nullable = false, unique = true, length = 254) private String email;
    @Column(nullable = false, length = 2000) private String bio;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profile_tags", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "tag", nullable = false) private Set<String> tags = new LinkedHashSet<>();

    protected TutorProfile() {}
    public TutorProfile(String name, String email, String bio, Set<String> tags) { this.name=name; this.email=email; this.bio=bio; this.tags=new LinkedHashSet<>(tags); }
    public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;} public String getBio(){return bio;} public Set<String> getTags(){return tags;}
    public void setName(String v){name=v;} public void setEmail(String v){email=v;} public void setBio(String v){bio=v;} public void setTags(Set<String> v){tags=new LinkedHashSet<>(v);}
}
