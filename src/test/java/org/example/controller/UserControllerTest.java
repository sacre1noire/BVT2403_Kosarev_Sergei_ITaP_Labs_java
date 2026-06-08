package org.example.controller;

import org.example.mapper.UserMapper;
import org.example.security.JwtService;
import org.example.service.AuthService;
import org.example.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@SpringJUnitConfig // Просто запускаем Spring контекст без лишней магии автоконфигураций
class UserControllerTest {

    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    
    @MockitoBean                           
    private UserMapper userMapper; 

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private AuthService authService;

    @Test
    void shouldReturnOk() throws Exception {
        // Создаем MockMvc вручную вокруг одного контроллера. 
        // Это игнорирует всю безопасность и другие контроллеры.
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService, userMapper)).build();

        mockMvc.perform(get("/users/all"))
               .andExpect(status().isOk());
    }
}