package demo;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import demo.Records.Audit;
import demo.Records.JobResult;
import demo.Records.Order;
import demo.Repos.AuditRepo;
import demo.Repos.JobResultRepo;

@WebMvcTest(Api.class)
class ApiTest {
    @Autowired MockMvc mvc;
    @MockitoBean OrderService orders;
    @MockitoBean Jobs jobs;
    @MockitoBean JobResultRepo results;
    @MockitoBean AuditRepo audit;

    @Test
    void createOrder() throws Exception {
        Order o = new Order();
        o.id = 1L;
        o.item = "pen";
        when(orders.create("pen", false)).thenReturn(o);
        mvc.perform(post("/orders").param("item", "pen"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.item").value("pen"));
    }

    @Test
    void asyncSubmits() throws Exception {
        mvc.perform(post("/async/foo"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.status").value("submitted"));
        verify(jobs).runAsync("foo");
    }

    @Test
    void resultsAndAudit() throws Exception {
        JobResult r = new JobResult();
        r.source = "async";
        Audit a = new Audit();
        a.kind = "EVENT_SYNC";
        when(results.findTop50ByOrderByIdDesc()).thenReturn(List.of(r));
        when(audit.findTop50ByOrderByIdDesc()).thenReturn(List.of(a));
        mvc.perform(get("/results")).andExpect(status().isOk()).andExpect(jsonPath("$[0].source").value("async"));
        mvc.perform(get("/audit")).andExpect(status().isOk()).andExpect(jsonPath("$[0].kind").value("EVENT_SYNC"));
    }
}
