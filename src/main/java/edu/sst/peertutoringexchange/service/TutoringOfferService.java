package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.*;
import edu.sst.peertutoringexchange.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service @Transactional
public class TutoringOfferService {
    private final TutoringOfferRepository repo; private final TutorProfileRepository profiles;
    public TutoringOfferService(TutoringOfferRepository repo,TutorProfileRepository profiles){this.repo=repo;this.profiles=profiles;}
    public TutoringOfferResponse create(TutoringOfferCreateRequest r){return map(repo.save(new TutoringOffer(clean(r.title()),clean(r.description()),cleanTags(r.tags()),owner(r.ownerId()))));}
    @Transactional(readOnly=true) public List<TutoringOfferResponse> findAll(){return repo.findAll().stream().map(this::map).toList();}
    @Transactional(readOnly=true) public TutoringOfferResponse findById(Long id){return map(get(id));}
    public TutoringOfferResponse replace(Long id,TutoringOfferReplaceRequest r){TutoringOffer o=get(id);o.setTitle(clean(r.title()));o.setDescription(clean(r.description()));o.setTags(cleanTags(r.tags()));o.setOwner(owner(r.ownerId()));return map(repo.save(o));}
    public TutoringOfferResponse patch(Long id,TutoringOfferPatchRequest r){TutoringOffer o=get(id);if(r.title()!=null)o.setTitle(clean(r.title()));if(r.description()!=null)o.setDescription(clean(r.description()));if(r.tags()!=null)o.setTags(cleanTags(r.tags()));if(r.ownerId()!=null)o.setOwner(owner(r.ownerId()));return map(repo.save(o));}
    @Transactional(readOnly=true) public List<TutoringOfferResponse> searchByTag(String tag){if(tag==null||tag.isBlank())throw new IllegalArgumentException("Tag must not be blank");return repo.findDistinctByTag(clean(tag)).stream().map(this::map).toList();}
    @Transactional(readOnly=true) public List<TutoringOfferResponse> findByOwnerId(Long ownerId){owner(ownerId);return repo.findByOwner_Id(ownerId).stream().map(this::map).toList();}
    private TutorProfile owner(Long id){return profiles.findById(id).orElseThrow(()->new NoSuchElementException("Tutor profile not found: "+id));}
    private TutoringOffer get(Long id){return repo.findById(id).orElseThrow(()->new NoSuchElementException("Tutoring offer not found: "+id));}
    private TutoringOfferResponse map(TutoringOffer o){return new TutoringOfferResponse(o.getId(),o.getTitle(),o.getDescription(),Set.copyOf(o.getTags()),o.getOwner().getId());}
    private static String clean(String s){return s==null?null:s.trim();} private static Set<String> cleanTags(Set<String> tags){Set<String> out=new LinkedHashSet<>();for(String t:tags)out.add(clean(t));return out;}
}
