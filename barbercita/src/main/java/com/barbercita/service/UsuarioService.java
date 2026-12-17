package com.barbercita.service;


import com.barbercita.domain.Usuario;
import com.barbercita.repository.UsuarioRepository;
import com.barbercita.service.FirebaseStorageService;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


    
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final FirebaseStorageService firebaseStorageService;

    
    // Método para obtener el usuario logueado

    @Transactional(readOnly = true)
public Usuario obtenerPorCorreo(String correo) {

    return usuarioRepository.findByCorreo(correo)
            .orElseThrow(() ->
                    new RuntimeException("Usuario no encontrado"));
}

// Método para  actualizar el perfil 
@Transactional
public void actualizarPerfil(String correo,
                             String nombre,
                             String telefono,
                             MultipartFile imagenFile) throws IOException {

    Usuario usuario = usuarioRepository
            .findByCorreo(correo)
            .orElseThrow(() ->
                    new RuntimeException("Usuario no encontrado"));

    usuario.setNombre(nombre);
    usuario.setTelefono(telefono);

    if (imagenFile != null && !imagenFile.isEmpty()) {

        String urlFoto = firebaseStorageService.uploadImage(
                imagenFile,
                "usuario",
                usuario.getIdUsuario());

        usuario.setFoto(urlFoto);
    }

    usuarioRepository.save(usuario);
}
}
    
