
package civicsensee.service;

import civicsensee.entity.CivicIssue;
import civicsensee.repository.CivicIssueRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CivicIssueService {

    @Autowired
    private CivicIssueRepository civicIssueRepository;

    public CivicIssue saveIssue(CivicIssue issue) {
        return civicIssueRepository.save(issue);
    }

    public List<CivicIssue> getAllIssues() {
        return civicIssueRepository.findAll();
    }

    public Optional<CivicIssue> getIssueById(Long id) {
        return civicIssueRepository.findById(id);
    }

    public CivicIssue updateIssue(Long id, CivicIssue updatedIssue) {
        return civicIssueRepository.findById(id)
                .map(issue -> {
                    issue.setTitle(updatedIssue.getTitle());
                    issue.setDescription(updatedIssue.getDescription());
                    issue.setCategory(updatedIssue.getCategory());
                    issue.setLocation(updatedIssue.getLocation());
                    issue.setStatus(updatedIssue.getStatus());

                    return civicIssueRepository.save(issue);
                })
                .orElse(null);
    }

    public void deleteIssue(Long id) {
        civicIssueRepository.deleteById(id);
    }
}
