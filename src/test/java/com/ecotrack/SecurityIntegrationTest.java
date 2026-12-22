package com.ecotrack;

import com.ecotrack.model.entity.Zone;
import com.ecotrack.model.enums.Role;
import com.ecotrack.repository.UserRepository;
import com.ecotrack.service.MasterDataService;
import com.ecotrack.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserService users;
    @Autowired UserRepository userRepo;
    @Autowired MasterDataService master;

    @Test
    void anonymousIsRedirectedToLoginButPublicPagesWork() throws Exception {
        mvc.perform(get("/admin/dashboard")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/citizen/dashboard")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/guidance")).andExpect(status().isOk());
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/register")).andExpect(status().isOk());
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void rolesCannotReachOtherRolesAreas() throws Exception {
        mvc.perform(get("/admin/dashboard").with(user("x").roles("CITIZEN"))).andExpect(status().isForbidden());
        mvc.perform(get("/facility/dashboard").with(user("x").roles("COLLECTION_CREW"))).andExpect(status().isForbidden());
        mvc.perform(get("/regulator/dashboard").with(user("x").roles("CITIZEN"))).andExpect(status().isForbidden());
        mvc.perform(get("/reports/ledger.csv").with(user("x").roles("CITIZEN"))).andExpect(status().isForbidden());
        mvc.perform(post("/admin/users").with(csrf()).with(user("x").roles("SUPERVISOR"))).andExpect(status().isForbidden());
    }

    @Test
    void everyRoleDashboardRendersFromRealData() throws Exception {
        String id = UUID.randomUUID().toString().substring(0, 6);
        Zone z = master.createZone("SZ-" + id, "d", null, null);
        Map<Role, String> paths = Map.of(
                Role.CITIZEN, "/citizen/dashboard", Role.COLLECTION_CREW, "/crew/dashboard",
                Role.ADMINISTRATOR, "/admin/dashboard", Role.FACILITY_OPERATOR, "/facility/dashboard",
                Role.SUPERVISOR, "/supervisor/dashboard", Role.REGULATOR, "/regulator/dashboard");
        for (Map.Entry<Role, String> e : paths.entrySet()) {
            String name = e.getKey().name().toLowerCase() + id;
            users.create(name, "password1", "User " + name, null, e.getKey(), z.id);
            mvc.perform(get(e.getValue()).with(user(name).roles(e.getKey().name()))).andExpect(status().isOk());
        }
        String admin = "administrator" + id;
        mvc.perform(get("/admin/manage").with(user(admin).roles("ADMINISTRATOR"))).andExpect(status().isOk());
        mvc.perform(get("/admin/routes").with(user(admin).roles("ADMINISTRATOR"))).andExpect(status().isOk());
        mvc.perform(get("/reports/ledger.csv").with(user("s").roles("SUPERVISOR"))).andExpect(status().isOk());
        mvc.perform(get("/reports/recycling.csv").with(user("r").roles("REGULATOR"))).andExpect(status().isOk());
    }

    @Test
    void citizenCanSelfRegisterAsCitizenOnly() throws Exception {
        String name = "reg" + UUID.randomUUID().toString().substring(0, 6);
        mvc.perform(post("/register").with(csrf()).param("username", name).param("password", "password1")
                .param("confirm", "password1").param("fullName", "Reg User").param("role", "ADMINISTRATOR"))
                .andExpect(status().is3xxRedirection());
        var u = userRepo.findByUsername(name).orElseThrow();
        assertTrue(u.role == Role.CITIZEN);
        assertTrue(u.passwordHash.startsWith("$2"));
    }
}
