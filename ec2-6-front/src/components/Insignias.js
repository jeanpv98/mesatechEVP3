import React from "react";

/** Atencion decidida por el consumidor Kafka de solicitud.creada. */
export function InsigniaAtencion({ valor }) {
  if (valor === "PREFERENTE") return <span className="badge text-bg-danger badge-estado">Preferente</span>;
  if (valor === "NORMAL") return <span className="badge text-bg-secondary badge-estado">Normal</span>;
  return <span className="badge text-bg-light border badge-estado">Procesando...</span>;
}

/** Seguimiento decidido por el consumidor Kafka de solicitud.estado-cambiado. */
export function InsigniaSeguimiento({ valor }) {
  if (valor === "SALIO_DE_ATENCION") return <span className="badge text-bg-dark badge-estado">Salio de atencion</span>;
  if (valor === "EN_SEGUIMIENTO") return <span className="badge text-bg-info badge-estado">En seguimiento</span>;
  return <span className="text-muted">-</span>;
}

const COLORES = {
  CREADA: "secondary",
  ASIGNADA: "primary",
  EN_PROCESO: "warning",
  RESUELTA: "success",
  CERRADA: "dark",
  CANCELADA: "danger",
};

export function InsigniaEstado({ valor }) {
  return <span className={`badge text-bg-${COLORES[valor] || "secondary"}`}>{valor}</span>;
}

export function InsigniaDecisionRevision({ valor }) {
  return valor === "REQUIERE_REVISION"
    ? <span className="badge text-bg-warning">Requiere revision</span>
    : <span className="badge text-bg-secondary">Correccion de formato</span>;
}
