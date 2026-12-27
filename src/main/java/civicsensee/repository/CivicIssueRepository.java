
package civicsensee.repository;

import civicsensee.entity.CivicIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CivicIssueRepository extends JpaRepository<CivicIssue, Long> {

    List<CivicIssue> findByCitizen_Email(String email);

}
