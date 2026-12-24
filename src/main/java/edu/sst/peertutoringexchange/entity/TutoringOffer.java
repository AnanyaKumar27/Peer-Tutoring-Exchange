package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "tutoring_offers")
public class TutoringOffer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 160) private String title;
    @Column(nullable = false, length = 2000) private String description;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "offer_tags", joinColumns = @JoinColumn(name = "offer_id"))
    @Column(name = "tag", nullable = false) private Set<String> tags = new LinkedHashSet<>();
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "owner_id", nullable = false)
    private TutorProfile owner;

    protected TutoringOffer() {}
    public TutoringOffer(String title, String description, Set<String> tags, TutorProfile owner) { this.title=title; this.description=description; this.tags=new LinkedHashSet<>(tags); this.owner=owner; }
    public Long getId(){return id;} public String getTitle(){return title;} public String getDescription(){return description;} public Set<String> getTags(){return tags;} public TutorProfile getOwner(){return owner;}
    public void setTitle(String v){title=v;} public void setDescription(String v){description=v;} public void setTags(Set<String> v){tags=new LinkedHashSet<>(v);} public void setOwner(TutorProfile v){owner=v;}
}
