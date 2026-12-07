package com.barbercita.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(nullable = false, length = 100)
    @NotBlank
    @Size(max = 100)
    private String nombre;

    @Column(unique = true, nullable = false, length = 100)
    @NotBlank
    @Size(max = 100)
    private String correo;

    @Column(length = 20)
    @Size(max = 20)
    private String telefono;

    @Column(nullable = false)
    private boolean activo;

    //Se trabaja en esta clase en el rol, el password y la foto para el login

    //La contrasena se guarda encriptada con BCrypt
    @Column(length = 512)
    @Size(max = 512)
    private String password;

    /*
    //Rol del usuario: CLIENTE, BARBERO o ADMIN
    @Column(length = 20)
    @Size(max = 20)
    private String rol;
    */
    
    //Rol del usuario (tabla rol): CLIENTE, BARBERO o ADMIN
    @ManyToOne
    @JoinColumn(name = "id_rol")
    private Rol rol;

    //Ruta de la foto del usuario (es opcional)
    @Column(length = 1024)
    @Size(max = 1024)
    private String foto;
}