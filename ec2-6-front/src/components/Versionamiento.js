import React, { useState } from "react";
import { useApi, mensajeError } from "../api";
import Alerta from "./Alerta";

/** Muestra la misma consulta en las dos versiones de la API para comparar las respuestas. */
export default function Versionamiento() {
  const api = useApi();
  const [v1, setV1] = useState(null);
  const [v2, setV2] = useState(null);
  const [alerta, setAlerta] = useState(null);

  const consultar = async () => {
    try {
      const a = (await api("get", "/v1/solicitudes")) || [];
      const b = (await api("get", "/v2/solicitudes")) || [];
      setV1(a.slice(0, 2));
      setV2(b.slice(0, 2));
    } catch (e) {
      setAlerta(mensajeError(e));
    }
  };

  return (
    <div>
      <Alerta alerta={alerta} onCerrar={() => setAlerta(null)} />
      <button className="btn btn-primary btn-sm mb-3" onClick={consultar}>
        Consultar GET /v1/solicitudes y GET /v2/solicitudes
      </button>
      <div className="row g-3">
        <div className="col-md-6">
          <h6>v1: solo identificadores</h6>
          <pre className="json">{v1 ? JSON.stringify(v1, null, 2) : "Sin consultar"}</pre>
        </div>
        <div className="col-md-6">
          <h6>v2: categoria y prioridad como objeto, mas atencion y seguimiento</h6>
          <pre className="json">{v2 ? JSON.stringify(v2, null, 2) : "Sin consultar"}</pre>
        </div>
      </div>
    </div>
  );
}
