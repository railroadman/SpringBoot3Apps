package demo;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import demo.Records.JobResult;
import demo.Repos.JobResultRepo;

@Component
public class Jobs {
    private final JobResultRepo repo;
    private int ticks;

    public Jobs(JobResultRepo repo) { this.repo = repo; }

    @Scheduled(fixedRate = 10_000, initialDelay = 2_000)
    public void fixedRate() {
        save("scheduled-fixedRate", "tick #" + (++ticks));
    }

    @Scheduled(cron = "0 * * * * *") // top of every minute
    public void cron() {
        save("scheduled-cron", "minute job");
    }

    @Async("jobExecutor")
    public void runAsync(String name) throws InterruptedException {
        Thread.sleep(1_000); // simulate slow work
        save("async", "finished " + name);
    }

    private void save(String source, String msg) {
        JobResult r = new JobResult();
        r.source = source;
        r.message = msg;
        r.thread = Thread.currentThread().getName();
        repo.save(r);
    }
}
