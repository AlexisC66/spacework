package com.spacework.auditoria.aop;

import com.spacework.auditoria.service.AuditoriaService;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditoriaAspect {

    private final AuditoriaService auditoriaService;

    @Autowired
    public AuditoriaAspect(
            AuditoriaService auditoriaService) {

        this.auditoriaService = auditoriaService;
    }

    @AfterReturning(
        pointcut = "@annotation(auditable)",
        returning = "result"
    )
    public void registrarAuditoria(
            JoinPoint joinPoint,
            Auditable auditable,
            Object result) {

        String accion = auditable.accion();
        String entidad = auditable.entidad();

        // Registrar únicamente información de la operación.
        // No almacenar argumentos ni resultados sensibles.

        String detalles =
                "Método: "
                + joinPoint.getSignature().getName()
                + " | Operación completada";

        auditoriaService.registrarAuditoria(
                accion,
                entidad,
                detalles);
    }
}
