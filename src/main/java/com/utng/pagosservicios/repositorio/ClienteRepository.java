package com.utng.pagosservicios.repositorio;

import com.utng.pagosservicios.dominio.cliente.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);

    boolean existsByCurp(String curp);

    boolean existsByRfc(String rfc);

    /** Para editar el perfil: la CURP solo esta ocupada si la tiene otro cliente. */
    boolean existsByCurpAndIdNot(String curp, Long id);

    boolean existsByRfcAndIdNot(String rfc, Long id);
}