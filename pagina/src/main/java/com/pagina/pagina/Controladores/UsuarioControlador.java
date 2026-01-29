package com.pagina.pagina.Controladores;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pagina.pagina.Modelos.Estado;
import com.pagina.pagina.Modelos.Rol;
import com.pagina.pagina.Modelos.Usuario;
import com.pagina.pagina.Servicios.UsuarioServicio;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "API para la gestión de usuarios")
public class UsuarioControlador {

    @Autowired
    private UsuarioServicio usuarioServicio;

    // GET - Obtener todos los usuarios
    @Operation(summary = "Obtener todos los usuarios", description = "Retorna una lista con todos los usuarios registrados en el sistema")
    @GetMapping
    public ResponseEntity<List<Usuario>> obtenerTodosLosUsuarios() {
        List<Usuario> usuarios = usuarioServicio.obtenerTodosLosUsuarios();
        return ResponseEntity.ok(usuarios);
    }

    // GET - Obtener usuario por ID
    @Operation(summary = "Obtener usuario por ID", description = "Retorna un usuario específico basado en su ID")
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerUsuarioPorId(
            @Parameter(description = "ID del usuario a buscar", required = true) @PathVariable Long id) {
        return usuarioServicio.obtenerUsuarioPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST - Crear un nuevo usuario (REGISTRO)
    @Operation(summary = "Crear un nuevo usuario", description = "Crea y registra un nuevo usuario en el sistema")
    @PostMapping
    public ResponseEntity<Usuario> crearUsuario(@RequestBody Map<String, String> datos) {
        try {
            Usuario usuario = new Usuario();

            // Campos básicos del request
            usuario.setNombreUsuario(datos.get("nombreUsuario"));
            usuario.setCorreo(datos.get("correo"));
            usuario.setAvatarUrl(datos.get("avatarUrl"));

            // Hashear la contraseña de forma simple
            String contrasenaPlana = datos.get("contrasena");
            String contrasenaHash = hashContrasenaSimple(contrasenaPlana);
            usuario.setContrasenaHash(contrasenaHash);

            // Establecer valores por defecto (asegurando que no sean nulos)
            usuario.setFechaRegistro(LocalDateTime.now());

            // Usar valores por defecto seguros si el Enum falla o no se envía
            usuario.setRol(Rol.USUARIO);
            usuario.setEstado(Estado.ACTIVO);

            Usuario nuevoUsuario = usuarioServicio.crearUsuario(usuario);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
        } catch (Exception e) {
            e.printStackTrace(); // Para depuración en consola
            return ResponseEntity.badRequest().build();
        }
    }

    // POST - Iniciar Sesión (LOGIN)
    @Operation(summary = "Iniciar sesión", description = "Verifica credenciales y retorna credenciales de usuario")
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> iniciarSesion(@RequestBody Map<String, String> credenciales) {
        String username = credenciales.get("username");
        String password = credenciales.get("password");

        // Buscar usuario por nombre de usuario
        Usuario usuario = usuarioServicio.buscarPorNombreUsuario(username);

        // Verificación básica
        if (usuario != null) {
            String hashEntrante = hashContrasenaSimple(password);
            // Comparar hasheo (en producción usar BCrypt)
            if (usuario.getContrasenaHash() != null && usuario.getContrasenaHash().equals(hashEntrante)) {
                // Login exitoso -> Retornar info básica + token fake
                Map<String, Object> respuesta = Map.of(
                        "token", "fake-jwt-token-" + System.currentTimeMillis(),
                        "user", usuario,
                        "success", true);
                return ResponseEntity.ok(respuesta);
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    // Métodos auxiliares
    private String hashContrasenaSimple(String contrasena) {
        if (contrasena == null)
            return "";
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(contrasena.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            return "error_hash";
        }
    }

    private String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    // DELETE - Eliminar un usuario
    @Operation(summary = "Eliminar un usuario", description = "Elimina un usuario del sistema basado en su ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @Parameter(description = "ID del usuario a eliminar", required = true) @PathVariable Long id) {
        if (!usuarioServicio.existeUsuario(id)) {
            return ResponseEntity.notFound().build();
        }
        usuarioServicio.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
