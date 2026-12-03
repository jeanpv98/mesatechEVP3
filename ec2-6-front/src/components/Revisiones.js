import React, { useCallback, useEffect, useState } from "react";
import { useApi, mensajeError } from "../api";
import Alerta from "./Alerta";
import { InsigniaDecisionRevision } from "./Insignias";

export default function Revisiones() {
  const api = useApi();
  const [filas, setFilas] = useState([]);
  const [alerta, setAlerta] = useState(null);

  const cargar = useCallback(async () => {
    try {
      setFilas((await api("get", "/v2/catalogo/revisiones-prioridad")) || []);
    } catch (e) {
      setAlerta(mensajeError(e));
    }
  }, [api]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  return (
    <div>
      <Alerta alerta={alerta} onCerrar={() => setAlerta(null)} />
      <div className="d-flex justify-content-between mb-2">
        <span className="text-muted">Cambios de nombre de prioridad procesados desde Kafka (RDS del Catalogo)</span>
        <button className="btn btn-outline-primary btn-sm" onClick={cargar}>Actualizar</button>
      </div>
      <div className="table-responsive tabla-scroll bg-white border rounded">
        <table className="table table-sm mb-0">
          <thead className="table-light">
            <tr><th>Prioridad</th><th>Anterior</th><th>Nuevo</th><th>Decision</th><th>Particion</th><th>Offset</th><th>eventId</th></tr>
          </thead>
          <tbody>
            {filas.map((r) => (
              <tr key={r.id}>
                <td>{r.prioridadId}</td>
                <td>{r.nombreAnterior}</td>
                <td>{r.nombreNuevo}</td>
                <td><InsigniaDecisionRevision valor={r.decision} /></td>
                <td>{r.kafkaPartition}</td>
                <td>{r.kafkaOffset}</td>
                <td><code className="small">{r.eventId}</code></td>
              </tr>
            ))}
            {filas.length === 0 && <tr><td colSpan={7} className="text-center text-muted py-3">Sin registros</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
