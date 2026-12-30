
package civicsensee.controller;

import civicsensee.entity.CivicIssue;
import civicsensee.entity.User;
import civicsensee.repository.CivicIssueRepository;
import civicsensee.service.CivicIssueService;
import civicsensee.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
public class CivicIssueController {

    @Autowired
    private CivicIssueService civicIssueService;

    @Autowired
    private UserService userService;

    @Autowired
    private CivicIssueRepository civicIssueRepository;

    // CITIZEN: Submit complaint with GPS location
    @PostMapping
    public ResponseEntity<?> createIssue(
            @RequestBody CivicIssue issue,
            Authentication authentication) {

        User citizen = userService.getUserByEmail(
                authentication.getName());

        if (citizen == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Citizen not found");
        }

        // Validate GPS coordinates if provided
        if (issue.getLatitude() != null
                && (issue.getLatitude() < -90
                || issue.getLatitude() > 90)) {

            return ResponseEntity.badRequest()
                    .body("Invalid latitude");
        }

        if (issue.getLongitude() != null
                && (issue.getLongitude() < -180
                || issue.getLongitude() > 180)) {

            return ResponseEntity.badRequest()
                    .body("Invalid longitude");
        }

        // Assign complaint to logged-in citizen
        issue.setCitizen(citizen);

        // Save complaint including GPS coordinates
        CivicIssue savedIssue =
                civicIssueService.saveIssue(issue);

        return ResponseEntity.ok(savedIssue);
    }

    // ADMIN: View all complaints
    @GetMapping
    public List<CivicIssue> getAllIssues() {
        return civicIssueService.getAllIssues();
    }

    // CITIZEN: View only own complaints
    @GetMapping("/my")
    public List<CivicIssue> getMyIssues(
            Authentication authentication) {

        return civicIssueRepository.findByCitizen_Email(
                authentication.getName());
    }

    // View complaint by ID
    @GetMapping("/{id}")
    public ResponseEntity<CivicIssue> getIssueById(
            @PathVariable Long id) {

        return civicIssueService.getIssueById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update complaint
    @PutMapping("/{id}")
    public ResponseEntity<CivicIssue> updateIssue(
            @PathVariable Long id,
            @RequestBody CivicIssue issue) {

        CivicIssue updatedIssue =
                civicIssueService.updateIssue(id, issue);

        if (updatedIssue == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedIssue);
    }

    // ADMIN: Update complaint status
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateIssueStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        if (!status.equals("PENDING")
                && !status.equals("IN_PROGRESS")
                && !status.equals("RESOLVED")) {

            return ResponseEntity.badRequest()
                    .body("Invalid status");
        }

        return civicIssueService.getIssueById(id)
                .map(issue -> {
                    issue.setStatus(status);

                    CivicIssue updatedIssue =
                            civicIssueService.saveIssue(issue);

                    return ResponseEntity.ok(updatedIssue);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ADMIN: Delete complaint
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteIssue(
            @PathVariable Long id) {

        civicIssueService.deleteIssue(id);

        return ResponseEntity.ok(
                "Issue deleted successfully");
    }
}
