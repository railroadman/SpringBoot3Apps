package demo;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.*;

import demo.Records.Audit;
import demo.Records.JobResult;
import demo.Records.Order;
import demo.Repos.AuditRepo;
import demo.Repos.JobResultRepo;

@RestController
public class Api {
    private final OrderService orders;
    private final Jobs jobs;
    private final JobResultRepo results;
    private final AuditRepo audit;

    public Api(OrderService orders, Jobs jobs, JobResultRepo results, AuditRepo audit) {
        this.orders = orders;
        this.jobs = jobs;
        this.results = results;
        this.audit = audit;
    }

    @PostMapping("/orders")
    public Order create(@RequestParam String item, @RequestParam(defaultValue = "false") boolean fail) {
        return orders.create(item, fail);
    }

    @PostMapping("/async/{name}")
    public Map<String, String> async(@PathVariable String name) throws InterruptedException {
        jobs.runAsync(name); // returns immediately
        return Map.of("status", "submitted", "thread", Thread.currentThread().getName());
    }

    @GetMapping("/results")
    public List<JobResult> results() { return results.findTop50ByOrderByIdDesc(); }

    @GetMapping("/audit")
    public List<Audit> audit() { return audit.findTop50ByOrderByIdDesc(); }
}
