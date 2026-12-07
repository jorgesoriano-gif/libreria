package com.utp.libreria.web;

import com.utp.libreria.model.Cliente;
import com.utp.libreria.repository.ClienteRepository;
import jakarta.validation.Valid;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/** M06 - Clientes (RF06, RF13). Vendedor y Administrador. */
@Controller
@RequestMapping("/clientes")
@PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
public class ClienteController {

    private final ClienteRepository clientes;

    public ClienteController(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    @GetMapping
    public String lista(@RequestParam(defaultValue = "") String q, Model model) {
        String cleanQ = StringUtils.left(StringUtils.normalizeSpace(q), 100);
        model.addAttribute("clientes", clientes.buscar(cleanQ));
        model.addAttribute("q", q);
        return "clientes";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new ClienteForm());
        return "cliente-form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return clientes.findById(id).map(c -> {
            model.addAttribute("form", ClienteForm.desde(c));
            return "cliente-form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "El cliente no existe.");
            return "redirect:/clientes";
        });
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("form") ClienteForm form, BindingResult result, RedirectAttributes ra) {
        String doc = form.getDocumento() == null || form.getDocumento().isBlank() ? null : form.getDocumento().trim();
        if (doc != null) {
            clientes.findByDocumento(doc).ifPresent(otro -> {
                if (!otro.getId().equals(form.getId())) {
                    result.rejectValue("documento", "duplicado", "El documento ya está registrado (" + otro.getNombre() + ").");
                }
            });
        }
        Cliente existente = null;
        if (form.getId() != null) {
            existente = clientes.findById(form.getId()).orElse(null);
            if (existente == null) {
                ra.addFlashAttribute("error", "El cliente no existe.");
                return "redirect:/clientes";
            }
        }
        if (result.hasErrors()) {
            return "cliente-form";
        }
        Cliente c = existente == null ? new Cliente() : existente;
        c.setDocumento(doc);
        c.setNombre(StringUtils.normalizeSpace(form.getNombre()));
        c.setTelefono(form.getTelefono() == null || form.getTelefono().isBlank() ? null : form.getTelefono().trim());
        c.setCorreo(form.getCorreo() == null || form.getCorreo().isBlank() ? null : form.getCorreo().trim());
        clientes.save(c);
        ra.addFlashAttribute("ok", "Cliente guardado: " + c.getNombre() + ".");
        return "redirect:/clientes";
    }

    /**
     * Endpoint AJAX para registrar un cliente de forma rápida desde la pantalla de nueva venta.
     */
    @PostMapping("/rapido")
    @ResponseBody
    public ResponseEntity<?> registrarRapido(
            @RequestParam(required = false) String documento,
            @RequestParam String nombre,
            @RequestParam(required = false) String telefono,
            @RequestParam(required = false) String correo) {

        String docLimpio = (documento == null || documento.isBlank()) ? null : documento.trim();
        String nomLimpio = (nombre == null || nombre.isBlank()) ? null : StringUtils.normalizeSpace(nombre);
        String telLimpio = (telefono == null || telefono.isBlank()) ? null : telefono.trim();
        String correoLimpio = (correo == null || correo.isBlank()) ? null : correo.trim();

        if (nomLimpio == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("ok", false, "error", "El nombre o razón social es obligatorio."));
        }
        if (nomLimpio.length() > 80) {
            return ResponseEntity.badRequest()
                    .body(Map.of("ok", false, "error", "El nombre admite hasta 80 caracteres."));
        }
        if (docLimpio != null) {
            if (!docLimpio.matches("^(\\d{8}|\\d{11})$")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("ok", false, "error", "El documento debe tener 8 dígitos (DNI) u 11 dígitos (RUC)."));
            }
            var existente = clientes.findByDocumento(docLimpio);
            if (existente.isPresent()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("ok", false, "error", "El documento ya está registrado (" + existente.get().getNombre() + ")."));
            }
        }
        if (telLimpio != null) {
            if (telLimpio.length() > 15 || !telLimpio.matches("^[0-9+\\-\\s()]+$")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("ok", false, "error", "El teléfono solo admite números, espacios o guiones (hasta 15 caracteres)."));
            }
        }
        if (correoLimpio != null) {
            if (correoLimpio.length() > 120) {
                return ResponseEntity.badRequest()
                        .body(Map.of("ok", false, "error", "El correo admite hasta 120 caracteres."));
            }
            if (!correoLimpio.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("ok", false, "error", "El formato del correo electrónico no es válido."));
            }
        }

        Cliente c = new Cliente();
        c.setDocumento(docLimpio);
        c.setNombre(nomLimpio);
        c.setTelefono(telLimpio);
        c.setCorreo(correoLimpio);
        Cliente guardado = clientes.save(c);

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "id", guardado.getId(),
                "nombre", guardado.getNombre(),
                "documento", guardado.getDocumento() != null ? guardado.getDocumento() : "",
                "telefono", guardado.getTelefono() != null ? guardado.getTelefono() : "",
                "correo", guardado.getCorreo() != null ? guardado.getCorreo() : ""
        ));
    }
}
