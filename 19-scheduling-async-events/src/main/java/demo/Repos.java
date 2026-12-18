package demo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import demo.Records.Audit;
import demo.Records.JobResult;
import demo.Records.Order;

public class Repos {
    public interface JobResultRepo extends JpaRepository<JobResult, Long> {
        List<JobResult> findTop50ByOrderByIdDesc();
    }

    public interface AuditRepo extends JpaRepository<Audit, Long> {
        List<Audit> findTop50ByOrderByIdDesc();
    }

    public interface OrderRepo extends JpaRepository<Order, Long> {}
}
