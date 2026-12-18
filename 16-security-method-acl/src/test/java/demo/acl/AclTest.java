package demo.acl;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AclTest {

    @Autowired MockMvc mvc;

    @Test
    void ownerReadsOwn() throws Exception {
        mvc.perform(get("/documents/1").with(httpBasic("alice", "pass"))).andExpect(status().isOk());
    }

    @Test
    void otherCannotReadPrivate() throws Exception {
        mvc.perform(get("/documents/1").with(httpBasic("bob", "pass"))).andExpect(status().isForbidden());
    }

    @Test
    void otherReadsSharedButCannotWrite() throws Exception {
        mvc.perform(get("/documents/2").with(httpBasic("bob", "pass"))).andExpect(status().isOk());
        mvc.perform(put("/documents/2").with(httpBasic("bob", "pass"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"x\",\"content\":\"y\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void listIsFiltered() throws Exception {
        mvc.perform(get("/documents").with(httpBasic("bob", "pass")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }
}
