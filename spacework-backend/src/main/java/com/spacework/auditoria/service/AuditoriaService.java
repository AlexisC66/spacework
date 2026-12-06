package com.spacework.auditoria.service;

import com.spacework.auditoria.model.RegistroAuditoria;
import com.spacework.auditoria.repository.RegistroAuditoriaRepository;
import com.spacework.crm.model.Usuario;
import com.spacework.crm.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class AuditoriaService {

    private static final Logger logger =
            LoggerFactory.getLogger(AuditoriaService.class);

    private final RegistroAuditoriaRepository repository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public AuditoriaService(
            RegistroAuditoriaRepository repository,
            UsuarioRepository usuarioRepository) {

        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    public void registrarAuditoria(
            String accion,
            String entidad,
            String detalles) {

        RegistroAuditoria registro = new RegistroAuditoria();

        registro.setAccion(accion);
        registro.setEntidad(entidad);
        registro.setDetalles(detalles);

        // Identificar al usuario autenticado.
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth != null
                && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)) {

            try {

                Object principal = auth.getPrincipal();

                if (principal instanceof Usuario usuario) {

                    registro.setUsuarioId(usuario.getId());

                } else {

                    String email = auth.getName();

                    usuarioRepository
                            .findByCorreoElectronico(email)
                            .ifPresent(usuario ->
                                    registro.setUsuarioId(usuario.getId()));
                }

            } catch (Exception e) {

                logger.warn(
                    "No se pudo identificar al usuario en auditoría.");
            }
        }

        // Registrar información de la solicitud.
        try {

            if (RequestContextHolder.getRequestAttributes()
                    instanceof ServletRequestAttributes attributes) {

                HttpServletRequest request = attributes.getRequest();

                registro.setIpOrigen(request.getRemoteAddr());

                registro.setUserAgent(
                        request.getHeader("User-Agent"));
            }

        } catch (Exception e) {

            registro.setIpOrigen("Desconocida");
            registro.setUserAgent("Desconocido");
        }

        repository.save(registro);
    }

    @Transactional(readOnly = true)
    public List<RegistroAuditoria> obtenerTodos() {

        return repository.findAll();
    }
}
