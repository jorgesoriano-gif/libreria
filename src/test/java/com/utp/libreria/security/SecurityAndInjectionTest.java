package com.utp.libreria.security;

import com.utp.libreria.model.Categoria;
import com.utp.libreria.model.Cliente;
import com.utp.libreria.model.Producto;
import com.utp.libreria.model.Proveedor;
import com.utp.libreria.model.Rol;
import com.utp.libreria.model.Usuario;
import com.utp.libreria.repository.CategoriaRepository;
import com.utp.libreria.repository.ClienteRepository;
import com.utp.libreria.repository.ProductoRepository;
import com.utp.libreria.repository.ProveedorRepository;
import com.utp.libreria.repository.RolRepository;
import com.utp.libreria.repository.UsuarioRepository;
import com.utp.libreria.repository.VentaRepository;
import com.utp.libreria.service.CarritoVenta;
import com.utp.libreria.service.NegocioException;
import com.utp.libreria.service.VentaService;
import com.utp.libreria.web.CategoriaForm;
import com.utp.libreria.web.ClienteForm;
import com.utp.libreria.web.ProductoForm;
import com.utp.libreria.web.ProveedorForm;
import com.utp.libreria.web.UsuarioForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de seguridad OWASP A01 (Broken Access Control) y A05 (Injection).
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityAndInjectionTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private Validator validator;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private RolRepository roles;
    @Autowired private PasswordEncoder encoder;
    @Autowired private ProductoRepository productos;
    @Autowired private CategoriaRepository categorias;
    @Autowired private ClienteRepository clientes;
    @Autowired private ProveedorRepository proveedores;
    @Autowired private VentaRepository ventas;
    @Autowired private VentaService ventaService;

    private static final String ADMIN_USER = "sec_admin_tst";
    private static final String VENDEDOR_USER = "sec_vend_tst";
    private static final String INVENTARIO_USER = "sec_inv_tst";
    private static final String INACTIVO_USER = "sec_inact_tst";
    private static final String PASS_PRUEBA = "ClaveSegura123";

    @BeforeEach
    void prepararUsuariosDePrueba() {
        Rol rAdmin = roles.findByNombre(Rol.ADMINISTRADOR)
                .orElseGet(() -> roles.save(new Rol(Rol.ADMINISTRADOR)));
        Rol rVend = roles.findByNombre(Rol.VENDEDOR)
                .orElseGet(() -> roles.save(new Rol(Rol.VENDEDOR)));
        Rol rInv = roles.findByNombre(Rol.INVENTARIO)
                .orElseGet(() -> roles.save(new Rol(Rol.INVENTARIO)));

        asegurarUsuario(ADMIN_USER, "Admin Seguridad", rAdmin, true);
        asegurarUsuario(VENDEDOR_USER, "Vendedor Seguridad", rVend, true);
        asegurarUsuario(INVENTARIO_USER, "Inventario Seguridad", rInv, true);
        asegurarUsuario(INACTIVO_USER, "Inactivo Seguridad", rVend, false);
    }

    @AfterEach
    void limpiarUsuariosDePrueba() {
        // Evitar dejar un segundo administrador activo que altere UsuarioServiceTest
        for (String uName : List.of(ADMIN_USER, VENDEDOR_USER, INVENTARIO_USER, INACTIVO_USER)) {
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

    private void asegurarUsuario(String username, String nombre, Rol rol, boolean activo) {
        Usuario u = usuarios.findByUsuario(username).orElseGet(Usuario::new);
        u.setUsuario(username);
        u.setNombre(nombre);
        u.setRol(rol);
        u.setActivo(activo);
        if (u.getId() == null || !encoder.matches(PASS_PRUEBA, u.getPasswordHash())) {
            u.setPasswordHash(encoder.encode(PASS_PRUEBA));
        }
        usuarios.save(u);
    }

    private MockHttpSession iniciarSesion(String username, String password) throws Exception {
        MvcResult loginGet = mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginGet.getRequest().getSession(true);
        CsrfToken csrf = (CsrfToken) loginGet.getRequest().getAttribute(CsrfToken.class.getName());
        assertNotNull(csrf);

        MvcResult loginPost = mockMvc.perform(post("/login")
                        .session(session)
                        .param("username", username)
                        .param("password", password)
                        .param(csrf.getParameterName(), csrf.getToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();
        return (MockHttpSession) loginPost.getRequest().getSession(false);
    }

    private CsrfToken obtenerCsrf(MockHttpSession session) throws Exception {
        MvcResult res = mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andReturn();
        CsrfToken csrf = (CsrfToken) res.getRequest().getAttribute(CsrfToken.class.getName());
        assertNotNull(csrf);
        return csrf;
    }

    // =========================================================================
    // OWASP A01 – Broken Access Control
    // =========================================================================

    @Test
    void a01_usuarioSinSesionNoPuedeIngresarAModulosProtegidos() throws Exception {
        String[] rutasProtegidas = {
                "/", "/productos", "/productos/nuevo", "/categorias",
                "/usuarios", "/usuarios/nuevo", "/reportes",
                "/inventario", "/proveedores", "/compras",
                "/clientes", "/ventas", "/ventas/nueva", "/api/busqueda-global?q=a"
        };
        for (String ruta : rutasProtegidas) {
            mockMvc.perform(get(ruta))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    void a01_vendedorNoPuedeIngresarAUsuariosNiReportesNiModulosRestringidos() throws Exception {
        MockHttpSession session = iniciarSesion(VENDEDOR_USER, PASS_PRUEBA);

        // Acceso denegado a /usuarios (GET, POST, PUT, DELETE)
        mockMvc.perform(get("/usuarios").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/usuarios/nuevo").session(session)).andExpect(status().isForbidden());
        CsrfToken csrf = obtenerCsrf(session);
        mockMvc.perform(post("/usuarios").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken())
                        .param("usuario", "intruso").param("nombre", "Intruso").param("rolId", "1"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/usuarios/1").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken()))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/usuarios/1").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken()))
                .andExpect(status().isForbidden());

        // Acceso denegado a /reportes
        mockMvc.perform(get("/reportes").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/reportes/existencias.csv").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/reportes/existencias.xlsx").session(session)).andExpect(status().isForbidden());

        // Acceso denegado a categorías, inventario, proveedores, compras y edición de productos
        mockMvc.perform(get("/categorias").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/inventario").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/proveedores").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/compras").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/productos/nuevo").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(post("/productos").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken()))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/productos/1").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken()))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/productos/1").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken()))
                .andExpect(status().isForbidden());

        // Sí puede acceder a consulta de productos, clientes y ventas
        mockMvc.perform(get("/productos").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/clientes").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/ventas/nueva").session(session)).andExpect(status().isOk());
    }

    @Test
    void a01_inventarioNoPuedeModificarUsuariosNiAccederAReportesOVentas() throws Exception {
        MockHttpSession session = iniciarSesion(INVENTARIO_USER, PASS_PRUEBA);
        CsrfToken csrf = obtenerCsrf(session);

        // Acceso denegado a /usuarios (GET, POST, PUT, DELETE)
        mockMvc.perform(get("/usuarios").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(post("/usuarios").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken())
                        .param("usuario", "hack").param("nombre", "Hack").param("rolId", "1"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/usuarios/1/estado").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken()))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/usuarios/1").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken()))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/usuarios/1").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken()))
                .andExpect(status().isForbidden());

        // Acceso denegado a /reportes, /categorias, /clientes, /ventas, /productos/nuevo
        mockMvc.perform(get("/reportes").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/categorias").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/clientes").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/ventas").session(session)).andExpect(status().isForbidden());
        mockMvc.perform(get("/productos/nuevo").session(session)).andExpect(status().isForbidden());

        // Sí puede acceder a productos (lectura), inventario, proveedores y compras
        mockMvc.perform(get("/productos").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/inventario").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/proveedores").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/compras").session(session)).andExpect(status().isOk());
    }

    @Test
    void a01_administradorAccedeATodosLosModulosYLogoutInvalidaSesion() throws Exception {
        MockHttpSession session = iniciarSesion(ADMIN_USER, PASS_PRUEBA);

        mockMvc.perform(get("/").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/productos").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/categorias").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/usuarios").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/reportes").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/inventario").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/proveedores").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/compras").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/clientes").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/ventas").session(session)).andExpect(status().isOk());

        // Logout invalida la sesión
        CsrfToken csrf = obtenerCsrf(session);
        mockMvc.perform(post("/logout").session(session)
                        .header(csrf.getHeaderName(), csrf.getToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        mockMvc.perform(get("/usuarios").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void a01_usuarioInactivoNoPuedeIniciarSesionYBusquedaGlobalFiltraPorRol() throws Exception {
        MvcResult loginGet = mockMvc.perform(get("/login")).andReturn();
        MockHttpSession anonSession = (MockHttpSession) loginGet.getRequest().getSession(true);
        CsrfToken csrf = (CsrfToken) loginGet.getRequest().getAttribute(CsrfToken.class.getName());

        mockMvc.perform(post("/login")
                        .session(anonSession)
                        .param("username", INACTIVO_USER)
                        .param("password", PASS_PRUEBA)
                        .param(csrf.getParameterName(), csrf.getToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?inactivo"));

        // Búsqueda global como Vendedor: no debe filtrar datos de Proveedores ni Categorías
        MockHttpSession vendSession = iniciarSesion(VENDEDOR_USER, PASS_PRUEBA);
        String respVend = mockMvc.perform(get("/api/busqueda-global").param("q", "a").session(vendSession))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertFalse(respVend.contains("\"categoria\":\"Proveedores\""));
        assertFalse(respVend.contains("\"categoria\":\"Categorías\""));

        // Búsqueda global como Inventario: no debe filtrar datos de Clientes ni Categorías
        MockHttpSession invSession = iniciarSesion(INVENTARIO_USER, PASS_PRUEBA);
        String respInv = mockMvc.perform(get("/api/busqueda-global").param("q", "a").session(invSession))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertFalse(respInv.contains("\"categoria\":\"Clientes\""));
        assertFalse(respInv.contains("\"categoria\":\"Categorías\""));
    }

    // =========================================================================
    // OWASP A05 – Injection & Input Validation
    // =========================================================================

    @Test
    void a05_busquedasNoPermitenInyeccionSqlEnRepositoriosNiControladores() throws Exception {
        String[] payloads = {
                "' OR '1'='1",
                "'; DROP TABLE producto; --",
                "\" OR \"\"=\"",
                "1' UNION SELECT * FROM usuario --"
        };

        long totalProductosAntes = productos.count();
        MockHttpSession adminSession = iniciarSesion(ADMIN_USER, PASS_PRUEBA);

        for (String payload : payloads) {
            // Consultas parametrizadas en repositorios devuelven vacío y nunca alteran tablas
            assertTrue(productos.buscar(payload, 0, false).isEmpty());
            assertTrue(clientes.buscar(payload).isEmpty());
            assertTrue(proveedores.buscar(payload).isEmpty());
            assertTrue(ventas.buscar(
                    LocalDateTime.of(2000, 1, 1, 0, 0),
                    LocalDateTime.of(2999, 1, 1, 0, 0),
                    payload, payload).isEmpty());

            // Consultas HTTP vía controladores funcionan con normalidad y sin error 500
            mockMvc.perform(get("/productos").param("q", payload).session(adminSession))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/clientes").param("q", payload).session(adminSession))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/proveedores").param("q", payload).session(adminSession))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/ventas").param("nro", payload).param("cliente", payload).session(adminSession))
                    .andExpect(status().isOk());
        }

        // Verificar que la tabla no fue alterada
        assertEquals(totalProductosAntes, productos.count());

        // También null seguro gracias a coalesce(:q, '')
        assertDoesNotThrow(() -> productos.buscar(null, 0, false));
        assertDoesNotThrow(() -> clientes.buscar(null));
        assertDoesNotThrow(() -> proveedores.buscar(null));
        assertDoesNotThrow(() -> ventas.buscar(
                LocalDateTime.of(2000, 1, 1, 0, 0),
                LocalDateTime.of(2999, 1, 1, 0, 0),
                null, null));
    }

    @Test
    void a05_formulariosRechazanDatosInvalidosEInyecciones() {
        // UsuarioForm: rechaza caracteres especiales / SQLi / vacío
        UsuarioForm uf = new UsuarioForm();
        uf.setUsuario("admin' OR '1'='1");
        uf.setNombre("   ");
        uf.setRolId(null);
        Set<ConstraintViolation<UsuarioForm>> vUser = validator.validate(uf);
        assertFalse(vUser.isEmpty());
        assertTrue(vUser.stream().anyMatch(v -> v.getPropertyPath().toString().equals("usuario")));
        assertTrue(vUser.stream().anyMatch(v -> v.getPropertyPath().toString().equals("nombre")));
        assertTrue(vUser.stream().anyMatch(v -> v.getPropertyPath().toString().equals("rolId")));

        // ClienteForm: rechaza documento inválido, teléfono con inyección y correo inválido
        ClienteForm cf = new ClienteForm();
        cf.setDocumento("12345';--");
        cf.setNombre("Juan");
        cf.setTelefono("999'; DROP--");
        cf.setCorreo("correo-invalido");
        Set<ConstraintViolation<ClienteForm>> vCli = validator.validate(cf);
        assertTrue(vCli.stream().anyMatch(v -> v.getPropertyPath().toString().equals("documento")));
        assertTrue(vCli.stream().anyMatch(v -> v.getPropertyPath().toString().equals("telefono")));
        assertTrue(vCli.stream().anyMatch(v -> v.getPropertyPath().toString().equals("correo")));

        // ProveedorForm: rechaza RUC nulo/inválido, correo inválido y teléfono inválido
        ProveedorForm prf = new ProveedorForm();
        prf.setRuc(null);
        prf.setRazonSocial(" ");
        prf.setTelefono("abc';--");
        prf.setCorreo("no-valido");
        Set<ConstraintViolation<ProveedorForm>> vProv = validator.validate(prf);
        assertTrue(vProv.stream().anyMatch(v -> v.getPropertyPath().toString().equals("ruc")));
        assertTrue(vProv.stream().anyMatch(v -> v.getPropertyPath().toString().equals("razonSocial")));
        assertTrue(vProv.stream().anyMatch(v -> v.getPropertyPath().toString().equals("telefono")));
        assertTrue(vProv.stream().anyMatch(v -> v.getPropertyPath().toString().equals("correo")));

        // ProductoForm: rechaza código con espacios/SQLi y precio negativo
        ProductoForm pf = new ProductoForm();
        pf.setCodigo("LIB' OR 1=1");
        pf.setTitulo("Libro");
        pf.setCategoriaId(1L);
        pf.setPrecio(new BigDecimal("-5.00"));
        pf.setStock(1);
        pf.setStockMinimo(0);
        Set<ConstraintViolation<ProductoForm>> vProd = validator.validate(pf);
        assertTrue(vProd.stream().anyMatch(v -> v.getPropertyPath().toString().equals("codigo")));
        assertTrue(vProd.stream().anyMatch(v -> v.getPropertyPath().toString().equals("precio")));

        // CategoriaForm: rechaza nombre en blanco
        CategoriaForm catF = new CategoriaForm();
        catF.setNombre("   ");
        assertFalse(validator.validate(catF).isEmpty());
    }

    @Test
    void a05_controladoresYServiciosRechazanEntradasManipuladas() throws Exception {
        MockHttpSession vendSession = iniciarSesion(VENDEDOR_USER, PASS_PRUEBA);
        CsrfToken csrf = obtenerCsrf(vendSession);

        // Endpoint AJAX /clientes/rapido rechaza teléfono o documento malicioso
        mockMvc.perform(post("/clientes/rapido")
                        .session(vendSession)
                        .header(csrf.getHeaderName(), csrf.getToken())
                        .param("nombre", "Cliente Test")
                        .param("documento", "4587';--")
                        .param("telefono", "987654321"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/clientes/rapido")
                        .session(vendSession)
                        .header(csrf.getHeaderName(), csrf.getToken())
                        .param("nombre", "Cliente Test")
                        .param("telefono", "<script>alert(1)</script>"))
                .andExpect(status().isBadRequest());

        // VentaService rechaza comprobantes y métodos de pago fuera de la lista permitida
        Categoria cat = categorias.findAllByOrderByNombre().get(0);
        Producto p = new Producto();
        p.setCategoria(cat);
        p.setCodigo("SEC-" + (System.nanoTime() % 10_000_000_000L));
        p.setTitulo("Producto Seguridad");
        p.setPrecio(new BigDecimal("10.00"));
        p.setStock(5);
        p.setStockMinimo(1);
        p = productos.save(p);

        CarritoVenta carrito = new CarritoVenta();
        carrito.agregar(p, 1);
        List<CarritoVenta.Item> items = carrito.getItems();

        assertThrows(NegocioException.class, () ->
                ventaService.registrar(null, VENDEDOR_USER, "TIPO_FALSO' OR 1=1", "EFECTIVO", null, items));
        assertThrows(NegocioException.class, () ->
                ventaService.registrar(null, VENDEDOR_USER, "NOTA_VENTA", "BITCOIN_FAKE", null, items));
        assertThrows(NegocioException.class, () ->
                ventaService.registrar(null, VENDEDOR_USER, "NOTA_VENTA", "EFECTIVO", new BigDecimal("-10.00"), items));
    }
}
