package edu.sst.peertutoringexchange;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:peer-exchange-tests;DB_CLOSE_DELAY=-1;WRITE_DELAY=0",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.h2.console.enabled=false"
})
@AutoConfigureMockMvc
class PeertutoringexchangeApplicationTests {

    @Autowired MockMvc mvc;

    @Test
    void profileAndListingApisMeetLabRequirements() throws Exception {
        MvcResult profileResult = mvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java to beginners","tags":["java"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andReturn();
        Integer profileId = JsonPath.read(profileResult.getResponse().getContentAsString(), "$.id");

        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Another Tutor","email":"ASHA@example.test","bio":"Other tutor","tags":["java"]}
                        """))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"","email":"not-an-email","bio":"","tags":[]}
                        """))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/profiles/{id}", profileId)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(profileId));
        mvc.perform(get("/api/profiles/search").param("tag", "JAVA"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/profiles/search").param("tag", "missing"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get("/api/profiles/search").param("tag", " ")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java to beginners","tags":["java","programming"]}
                        """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tags", hasSize(2)));
        mvc.perform(patch("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\":\"Teaches Java and collections\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.tags", hasSize(2)));
        mvc.perform(patch("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.bio").value("Teaches Java and collections"));
        mvc.perform(patch("/api/profiles/{id}", profileId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());

        MvcResult offerResult = mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content("""
                        {"title":"Java collections practice","description":"Beginner exercises on lists and maps","tags":["collections"],"ownerId":%d}
                        """.formatted(profileId)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.ownerId").value(profileId)).andReturn();
        Integer offerId = JsonPath.read(offerResult.getResponse().getContentAsString(), "$.id");

        mvc.perform(get("/api/listings")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/listings/{id}", offerId)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(offerId));
        mvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/listings/search").param("tag", "missing"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/listings/by-owner/999999")).andExpect(status().isNotFound());
        mvc.perform(put("/api/listings/{id}", offerId).contentType(MediaType.APPLICATION_JSON).content("""
                        {"title":"Java collections practice","description":"Beginner exercises on lists and maps","tags":["collections","java"],"ownerId":%d}
                        """.formatted(profileId)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tags", hasSize(2)));
        mvc.perform(patch("/api/listings/{id}", offerId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Collections practice\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Beginner exercises on lists and maps"))
                .andExpect(jsonPath("$.ownerId").value(profileId));
        mvc.perform(patch("/api/listings/{id}", offerId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content("""
                        {"title":"Orphan offer","description":"No owner","tags":["java"],"ownerId":999999}
                        """))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());
    }
}
