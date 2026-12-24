package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service @Transactional
public class TutorProfileService {
    private final TutorProfileRepository repo;
    public TutorProfileService(TutorProfileRepository repo){this.repo=repo;}
    public TutorProfileResponse create(TutorProfileCreateRequest r){checkEmail(r.email(),null); return map(repo.save(new TutorProfile(clean(r.name()),cleanEmail(r.email()),clean(r.bio()),cleanTags(r.tags()))));}
    @Transactional(readOnly=true) public List<TutorProfileResponse> findAll(){return repo.findAll().stream().map(this::map).toList();}
    @Transactional(readOnly=true) public TutorProfileResponse findById(Long id){return map(get(id));}
    public TutorProfileResponse replace(Long id,TutorProfileReplaceRequest r){TutorProfile p=get(id); checkEmail(r.email(),id); p.setName(clean(r.name())); p.setEmail(cleanEmail(r.email())); p.setBio(clean(r.bio())); p.setTags(cleanTags(r.tags())); return map(repo.save(p));}
    public TutorProfileResponse patch(Long id,TutorProfilePatchRequest r){TutorProfile p=get(id); if(r.name()!=null)p.setName(clean(r.name())); if(r.email()!=null){checkEmail(r.email(),id);p.setEmail(cleanEmail(r.email()));} if(r.bio()!=null)p.setBio(clean(r.bio())); if(r.tags()!=null)p.setTags(cleanTags(r.tags())); return map(repo.save(p));}
    @Transactional(readOnly=true) public List<TutorProfileResponse> searchByTag(String tag){if(tag==null||tag.isBlank())throw new IllegalArgumentException("Tag must not be blank");return repo.findDistinctByTag(clean(tag)).stream().map(this::map).toList();}
    private TutorProfile get(Long id){return repo.findById(id).orElseThrow(()->new NoSuchElementException("Tutor profile not found: "+id));}
    private void checkEmail(String e,Long ownId){repo.findByEmailIgnoreCase(cleanEmail(e)).filter(p->!Objects.equals(p.getId(),ownId)).ifPresent(p->{throw new DuplicateEmailException("Contact email already exists");});}
    private TutorProfileResponse map(TutorProfile p){return new TutorProfileResponse(p.getId(),p.getName(),p.getEmail(),p.getBio(),Set.copyOf(p.getTags()));}
    static String clean(String s){return s==null?null:s.trim();} static String cleanEmail(String s){return clean(s).toLowerCase(Locale.ROOT);} static Set<String> cleanTags(Set<String> tags){Set<String> out=new LinkedHashSet<>(); for(String t:tags)out.add(clean(t)); return out;}
}
