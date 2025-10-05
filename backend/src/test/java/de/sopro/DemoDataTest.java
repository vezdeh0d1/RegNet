package de.sopro;

import de.sopro.repository.AdminRepository;
import de.sopro.repository.UserRepository;
import de.sopro.repository.ReporterRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DemoDataTest {

    @Autowired
    private AdminRepository adminRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private ReporterRepository reporterRepo;

    @Test
    void demoDataLoaded() {
        assertTrue(adminRepo.count() > 0);
        assertTrue(userRepo.count() > 0);
        assertTrue(reporterRepo.count() > 0);
    }
}
