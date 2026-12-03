import React from "react";

export default function Alerta({ alerta, onCerrar }) {
  if (!alerta) return null;
  return (
    <div className={`alert alert-${alerta.nivel} alert-dismissible`} role="alert">
      {alerta.texto}
      <button type="button" className="btn-close" aria-label="Cerrar" onClick={onCerrar} />
    </div>
  );
}
