package demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import demo.Records.JobResult;
import demo.Repos.JobResultRepo;

@ExtendWith(MockitoExtension.class)
class JobsTest {
    @Mock JobResultRepo repo;
    @InjectMocks Jobs jobs;

    private JobResult captured() {
        ArgumentCaptor<JobResult> c = ArgumentCaptor.forClass(JobResult.class);
        verify(repo, org.mockito.Mockito.atLeastOnce()).save(c.capture());
        return c.getValue();
    }

    @Test
    void fixedRateIncrementsTicks() {
        jobs.fixedRate();
        jobs.fixedRate();
        JobResult r = captured();
        assertThat(r.source).isEqualTo("scheduled-fixedRate");
        assertThat(r.message).isEqualTo("tick #2");
        assertThat(r.thread).isEqualTo(Thread.currentThread().getName());
    }

    @Test
    void cronSavesResult() {
        jobs.cron();
        JobResult r = captured();
        assertThat(r.source).isEqualTo("scheduled-cron");
        assertThat(r.message).isEqualTo("minute job");
    }

    @Test
    void runAsyncSavesResult() throws Exception {
        jobs.runAsync("x");
        JobResult r = captured();
        assertThat(r.source).isEqualTo("async");
        assertThat(r.message).isEqualTo("finished x");
    }
}
