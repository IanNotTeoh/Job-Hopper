package nz.ac.canterbury.seng302.homehelper.unit.security;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


@SpringBootTest
@AutoConfigureMockMvc
public class SecurityTest {
    @Autowired
    MockMvc mockMvc;


    @Test
    @WithMockUser
    void test_index_access_usable_to_everyone() throws Exception {
        mockMvc.perform(get("/index")).andExpect(status().isOk());


    }


    @Test
    @WithMockUser
    void test_register_access_usable_to_everyone() throws Exception {
        mockMvc.perform(get("/register")).andExpect(status().isOk());


    }

    @Test
    @WithMockUser
    void test_login_access_usable_to_everyone() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());


    }


    @Test
    @WithMockUser(username = "userh", roles = {"USER"})
        // helpful when we want to put
        // it in security context
    void test_main_access_to_users_with_role_USER() throws Exception {

        mockMvc.perform(get("/main")).andExpect(status().isOk());
    }
    @Test
    @WithMockUser(username = "userh", roles = {"ADMI"})
        // helpful when we want to put
        // it in security context
    void test_main_does_not_let_access_to_users_with_role_different_of_USER() throws Exception {

        mockMvc.perform(get("/main")).andExpect(status().isForbidden());


    }

    @Test
    @WithMockUser(username = "userh", roles = {})
    void test_main_does_not_let_access_to_users_with_role_no_role() throws Exception {

        mockMvc.perform(get("/main")).andExpect(status().isForbidden());


    }


}


