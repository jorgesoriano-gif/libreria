package com.utp.libreria.security;

import com.utp.libreria.model.Rol;
import com.utp.libreria.model.Usuario;
import com.utp.libreria.repository.RolRepository;
import com.utp.libreria.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de monitoreo: /actuator/health es público y /actuator/metrics está protegido.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "management.endpoints.web.exposure.include=health,metrics")
class MonitoreoTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private RolRepository roles;
    @Autowired private PasswordEncoder encoder;

    private static final String ADMIN_MON = "mon_admin_tst";
    private static final String VEND_MON = "mon_vend_tst";
    private static final String PASS = "ClaveSegura123";

    @BeforeEach
    void prepararUsuarios() {
        Rol rAdmin = roles.findByNombre(Rol.ADMINISTRADOR)
                .orElseGet(() -> roles.save(new Rol(Rol.ADMINISTRADOR)));
        Rol rVend = roles.findByNombre(Rol.VENDEDOR)
                .orElseGet(() -> roles.save(new Rol(Rol.VENDEDOR)));

        crearOActualizar(ADMIN_MON, "Admin Monitoreo", rAdmin);
        crearOActualizar(VEND_MON, "Vendedor Monitoreo", rVend);
    }

    @AfterEach
    void limpiarUsuarios() {
        for (String uName : List.of(ADMIN_MON, VEND_MON)) {
            usuarios.findByUsuario(uName).ifPresent(u -> {
                try {
                    usuarios.delete(u);
                } catch (Exception e) {
                    u.setActivo(false);
                    usuarios.save(u);
                }
            });
        }
    }

    private void crearOActualizar(String username, String nombre, Rol rol) {
        Usuario u = usuarios.findByUsuario(username).orElseGet(Usuario::new);
        u.setUsuario(username);
        u.setNombre(nombre);
        u.setRol(rol);
        u.setActivo(true);
        u.setPasswordHash(encoder.encode(PASS));
        usuarios.save(u);
    }

    private MockHttpSession iniciarSesion(String username) throws Exception {
        MvcResult loginGet = mockMvc.perform(get("/login")).andReturn();
        MockHttpSession session = (MockHttpSession) loginGet.getRequest().getSession(true);
        CsrfToken csrf = (CsrfToken) loginGet.getRequest().getAttribute(CsrfToken.class.getName());
        assertNotNull(csrf);

        MvcResult loginPost = mockMvc.perform(post("/login")
                        .session(session)
                        .param("username", username)
                        .param("password", PASS)
                        .param(csrf.getParameterName(), csrf.getToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();
        return (MockHttpSession) loginPost.getRequest().getSession(false);
    }

    @Test
    void estadoEsPublico() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void metricasNoSonPublicas() throws Exception {
        // Sin sesión -> redirige a /login
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        // Con rol Vendedor -> 403 Forbidden
        MockHttpSession vendSession = iniciarSesion(VEND_MON);
        mockMvc.perform(get("/actuator/metrics").session(vendSession))
                .andExpect(status().isForbidden());

        // Con rol Administrador -> 200 OK
        MockHttpSession adminSession = iniciarSesion(ADMIN_MON);
        mockMvc.perform(get("/actuator/metrics").session(adminSession))
                .andExpect(status().isOk());
    }
}
