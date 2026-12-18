package demo.acl;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Uses its own private documents (owner alice, not shared) so seeded data checks in AclTest stay valid. */
@SpringBootTest
@AutoConfigureMockMvc
class DocumentApiTest {

    @Autowired MockMvc mvc;

    private long createPrivateAsAlice() throws Exception {
        String body = mvc.perform(post("/documents").with(httpBasic("alice", "pass"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"t\",\"content\":\"c\",\"shared\":false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.owner").value("alice"))
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(body.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }

    @Test
    void unauthenticatedIsRejected() throws Exception {
        mvc.perform(get("/documents")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(get("/documents").with(httpBasic("alice", "bad"))).andExpect(status().isUnauthorized());
    }

    @Test
    void ownerUpdatesAndDeletes() throws Exception {
        long id = createPrivateAsAlice();
        mvc.perform(put("/documents/" + id).with(httpBasic("alice", "pass"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"new\",\"content\":\"x\",\"shared\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("new"))
                .andExpect(jsonPath("$.shared").value(true));
        mvc.perform(delete("/documents/" + id).with(httpBasic("alice", "pass")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/documents/" + id).with(httpBasic("alice", "pass")))
                .andExpect(status().isNotFound());
    }

    @Test
    void otherCannotUpdateOrDelete() throws Exception {
        long id = createPrivateAsAlice();
        mvc.perform(put("/documents/" + id).with(httpBasic("bob", "pass"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"x\",\"content\":\"y\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/documents/" + id).with(httpBasic("bob", "pass")))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/documents/" + id).with(httpBasic("admin", "pass")))
                .andExpect(status().isNoContent());
    }

    @Test
    void adminReadsPrivateDocument() throws Exception {
        mvc.perform(get("/documents/1").with(httpBasic("admin", "pass"))).andExpect(status().isOk());
    }

    @Test
    void missingDocumentUpdateIsForbidden() throws Exception {
        mvc.perform(put("/documents/9999").with(httpBasic("admin", "pass"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"x\",\"content\":\"y\"}"))
                .andExpect(status().isForbidden());
    }
}
