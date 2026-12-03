import React, { useCallback, useEffect, useState } from "react";
import { useApi, mensajeError } from "../api";
import Alerta from "./Alerta";
import { InsigniaAtencion, InsigniaSeguimiento } from "./Insignias";

export default function Seguimiento() {
  const api = useApi();
  const [atenciones, setAtenciones] = useState([]);
  const [historial, setHistorial] = useState([]);
  const [solicitudId, setSolicitudId] = useState("");
  const [alerta, setAlerta] = useState(null);

  const cargar = useCallback(async () => {
    const filtro = solicitudId ? `?solicitudId=${encodeURIComponent(solicitudId)}` : "";
    try {
      setAtenciones((await api("get", `/v2/seguimiento/atenciones${filtro}`)) || []);
      setHistorial((await api("get", `/v2/seguimiento/historial${filtro}`)) || []);
    } catch (e) {
      setAlerta(mensajeError(e));
    }
  }, [api, solicitudId]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  return (
    <div>
      <Alerta alerta={alerta} onCerrar={() => setAlerta(null)} />
      <div className="d-flex gap-2 mb-3">
        <input className="form-control form-control-sm" style={{ maxWidth: 200 }} placeholder="Filtrar por solicitud #"
               value={solicitudId} onChange={(e) => setSolicitudId(e.target.value.replace(/\D/g, ""))} />
        <button className="btn btn-outline-primary btn-sm" onClick={cargar}>Actualizar</button>
        <span className="text-muted small align-self-center">
          Cada fila muestra topico, particion y offset donde se leyo el evento.
        </span>
      </div>

      <h5>Atencion (solicitud.creada)</h5>
      <div className="table-responsive tabla-scroll bg-white border rounded mb-4">
        <table className="table table-sm mb-0">
          <thead className="table-light">
            <tr><th>Solicitud</th><th>Prioridad</th><th>Decision</th><th>Particion</th><th>Offset</th><th>eventId</th></tr>
          </thead>
          <tbody>
            {atenciones.map((a) => (
              <tr key={a.id}>
                <td>{a.solicitudId}</td>
                <td>{a.prioridadNombre} (nivel {a.prioridadNivel})</td>
                <td><InsigniaAtencion valor={a.decision} /></td>
                <td>{a.kafkaPartition}</td>
                <td>{a.kafkaOffset}</td>
                <td><code className="small">{a.eventId}</code></td>
              </tr>
            ))}
            {atenciones.length === 0 && <tr><td colSpan={6} className="text-center text-muted py-3">Sin registros</td></tr>}
          </tbody>
        </table>
      </div>

      <h5>Historial de estados (solicitud.estado-cambiado)</h5>
      <div className="table-responsive tabla-scroll bg-white border rounded">
        <table className="table table-sm mb-0">
          <thead className="table-light">
            <tr><th>Solicitud</th><th>Anterior</th><th>Nuevo</th><th>Decision</th><th>Particion</th><th>Offset</th><th>eventId</th></tr>
          </thead>
          <tbody>
            {historial.map((h) => (
              <tr key={h.id}>
                <td>{h.solicitudId}</td>
                <td>{h.estadoAnterior}</td>
                <td>{h.estadoNuevo}</td>
                <td><InsigniaSeguimiento valor={h.decision} /></td>
                <td>{h.kafkaPartition}</td>
                <td>{h.kafkaOffset}</td>
                <td><code className="small">{h.eventId}</code></td>
              </tr>
            ))}
            {historial.length === 0 && <tr><td colSpan={7} className="text-center text-muted py-3">Sin registros</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
