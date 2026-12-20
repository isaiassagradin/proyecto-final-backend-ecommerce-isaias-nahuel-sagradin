package com.talentotech.ecommerce.service;

import com.talentotech.ecommerce.exception.UsuarioNoEncontradoException;
import com.talentotech.ecommerce.model.Usuario;
import com.talentotech.ecommerce.model.RolUsuario;
import com.talentotech.ecommerce.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new UsuarioNoEncontradoException(
                                "Usuario no encontrado: " + id
                        ));
    }

    public Usuario crearUsuario(Usuario usuario) {

        validarUsuario(usuario);

        if (usuarioRepository.existsByEmailIgnoreCase(
                usuario.getEmail())) {
            throw new IllegalArgumentException(
                    "El email ya se encuentra registrado"
            );
        }

        usuario.setId(null);
        usuario.setRol(RolUsuario.CLIENTE);

        return usuarioRepository.save(usuario);
    }

    private void validarUsuario(Usuario usuario) {

        if (usuario.getNombre() == null ||
                usuario.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio"
            );
        }

        if (usuario.getApellido() == null ||
                usuario.getApellido().isBlank()) {
            throw new IllegalArgumentException(
                    "El apellido es obligatorio"
            );
        }

        if (usuario.getEmail() == null ||
                usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException(
                    "El email es obligatorio"
            );
        }
    }
}