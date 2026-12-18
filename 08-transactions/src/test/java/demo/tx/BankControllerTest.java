package demo.tx;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BankController.class)
class BankControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean BankService bank;

    @Test
    void accountsReturnsOwnerAndBalance() throws Exception {
        when(bank.accounts()).thenReturn(List.of(new Account("alice", 100)));
        mvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].owner").value("alice"))
                .andExpect(jsonPath("$[0].balance").value(100));
    }

    @Test
    void auditReturnsMessages() throws Exception {
        when(bank.auditLog()).thenReturn(List.of(new AuditLog("m1")));
        mvc.perform(get("/api/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("m1"));
    }

    @Test
    void transferOk() throws Exception {
        mvc.perform(post("/api/transfer").param("from", "a").param("to", "b").param("amount", "5"))
                .andExpect(status().isOk()).andExpect(content().string("ok"));
        verify(bank).transfer("a", "b", 5, false);
    }

    @Test
    void transferErrorMapsTo400() throws Exception {
        doThrow(new InsufficientFundsException("no money")).when(bank).transfer("a", "b", 5, true);
        mvc.perform(post("/api/transfer").param("from", "a").param("to", "b").param("amount", "5")
                        .param("fail", "true"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("InsufficientFundsException: no money"));
    }

    @Test
    void checkedNoRollbackByDefault() throws Exception {
        mvc.perform(post("/api/transfer/checked").param("from", "a").param("to", "b").param("amount", "5"))
                .andExpect(status().isOk());
        verify(bank).transferCheckedNoRollback("a", "b", 5);
    }

    @Test
    void checkedWithRollback() throws Exception {
        doThrow(new TransferFailedException("x")).when(bank).transferCheckedRollback("a", "b", 5);
        mvc.perform(post("/api/transfer/checked").param("from", "a").param("to", "b").param("amount", "5")
                        .param("rollbackFor", "true"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("TransferFailedException: x"));
    }

    @Test
    void auditedModes() throws Exception {
        for (String mode : new String[] {"required", "self", "requires-new"}) {
            mvc.perform(post("/api/transfer/audited").param("from", "a").param("to", "b").param("amount", "5")
                            .param("mode", mode).param("fail", "false"))
                    .andExpect(status().isOk());
        }
        verify(bank).transferAuditedRequired("a", "b", 5, false);
        verify(bank).transferSelfInvocation("a", "b", 5, false);
        verify(bank).transferAudited("a", "b", 5, false);
    }

    @Test
    void auditedDefaultsToRequiresNewAndFail() throws Exception {
        mvc.perform(post("/api/transfer/audited").param("from", "a").param("to", "b").param("amount", "5"))
                .andExpect(status().isOk());
        verify(bank).transferAudited(eq("a"), eq("b"), anyLong(), eq(true));
    }
}
