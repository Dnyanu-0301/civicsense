package civicsensee.service;

import civicsensee.entity.Admin;
import civicsensee.repository.AdminRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Save Admin
    public Admin saveAdmin(Admin admin) {

        String password = admin.getPassword();

        if (password != null && !password.startsWith("$2")) {
            admin.setPassword(passwordEncoder.encode(password));
        }

        return adminRepository.save(admin);
    }

    // Get All Admins
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    // Get Admin By ID
    public Optional<Admin> getAdminById(Long id) {
        return adminRepository.findById(id);
    }

    // Get Admin By Email
    public Admin getAdminByEmail(String email) {
        return adminRepository.findByEmail(email);
    }

    // Delete Admin
    public void deleteAdmin(Long id) {
        adminRepository.deleteById(id);
    }

    // Admin Login
    public boolean loginAdmin(String email, String rawPassword) {

        Admin admin = adminRepository.findByEmail(email);

        if (admin == null) {
            return false;
        }

        return passwordEncoder.matches(rawPassword, admin.getPassword());
    }
}