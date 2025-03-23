package nz.ac.canterbury.seng302.homehelper.unit.security;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


@SpringBootTest
@AutoConfigureMockMvc
public class SecurityTest {
    @MockBean
    private JavaMailSender javaMailSender;

    @Autowired
    MockMvc mockMvc;

    @Test
    @WithMockUser
    void IndexAccess_AllUsers_IndexAccessible() throws Exception {
        mockMvc.perform(get("/index")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void RegisterAccess_AllUsers_RegisterAccessible() throws Exception {
        mockMvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void LoginAccess_AllUsers_LoginAccessible() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "userh", roles = {"USER"})
    void MainAccess_RoleUser_MainAccessible() throws Exception {
        mockMvc.perform(get("/main")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "userh", roles = {"ADMI"})
    void MainAccess_RoleNotUser_MainNotAccessible() throws Exception {
        mockMvc.perform(get("/main")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "userh", roles = {})
    void MainAccess_RoleEmpty_MainNotAccessible() throws Exception {
        mockMvc.perform(get("/main")).andExpect(status().isForbidden());
    }
}


