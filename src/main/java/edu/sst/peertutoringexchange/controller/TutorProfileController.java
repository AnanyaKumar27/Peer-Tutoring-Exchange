package edu.sst.peertutoringexchange.controller;
import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/profiles")
public class TutorProfileController {
    private final TutorProfileService service;
    public TutorProfileController(TutorProfileService service){this.service=service;}
    @PostMapping public ResponseEntity<TutorProfileResponse> create(@Valid @RequestBody TutorProfileCreateRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
    @GetMapping public List<TutorProfileResponse> findAll(){return service.findAll();}
    @GetMapping("/{id}") public TutorProfileResponse findById(@PathVariable Long id){return service.findById(id);}
    @PutMapping("/{id}") public TutorProfileResponse replace(@PathVariable Long id,@Valid @RequestBody TutorProfileReplaceRequest r){return service.replace(id,r);}
    @PatchMapping("/{id}") public TutorProfileResponse patch(@PathVariable Long id,@Valid @RequestBody TutorProfilePatchRequest r){return service.patch(id,r);}
    @GetMapping("/search") public List<TutorProfileResponse> searchByTag(@RequestParam String tag){return service.searchByTag(tag);}
}
