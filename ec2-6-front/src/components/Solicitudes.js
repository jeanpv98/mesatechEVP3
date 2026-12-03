import React, { useCallback, useEffect, useState } from "react";
import { useApi, mensajeError } from "../api";
import Alerta from "./Alerta";
import { InsigniaAtencion, InsigniaSeguimiento, InsigniaEstado } from "./Insignias";

// Mismas transiciones que valida ms-solicitudes
const SIGUIENTES = {
  CREADA: ["ASIGNADA", "CANCELADA"],
  ASIGNADA: ["EN_PROCESO", "CANCELADA"],
  EN_PROCESO: ["RESUELTA", "CANCELADA"],
  RESUELTA: ["CERRADA", "EN_PROCESO"],
  CERRADA: [],
  CANCELADA: [],
};

export default function Solicitudes({ roles, refrescar }) {
  const api = useApi();
  const puedeCambiar = roles.includes("Operador") || roles.includes("Administrador");
  const [lista, setLista] = useState([]);
  const [cargando, setCargando] = useState(false);
  const [alerta, setAlerta] = useState(null);
  const [nuevoEstado, setNuevoEstado] = useState({});

  const cargar = useCallback(async () => {
    setCargando(true);
    try {
      setLista((await api("get", "/v2/solicitudes")) || []);
    } catch (e) {
      setAlerta(mensajeError(e));
    } finally {
      setCargando(false);
    }
  }, [api]);

  useEffect(() => {
    cargar();
    // el consumidor Kafka escribe un instante despues: se vuelve a leer
    const t = setTimeout(cargar, 2500);
    return () => clearTimeout(t);
  }, [cargar, refrescar]);

  const cambiar = async (id) => {
    const estado = nuevoEstado[id];
    if (!estado) return;
    try {
      await api("patch", `/v2/solicitudes/${id}/estado`, { estado });
      setAlerta({ nivel: "success", texto: `Solicitud ${id} paso a ${estado}.` });
      setNuevoEstado((p) => ({ ...p, [id]: "" }));
      await cargar();
      setTimeout(cargar, 2500);
    } catch (e) {
      setAlerta(mensajeError(e));
      cargar();
    }
  };

  return (
    <div>
      <Alerta alerta={alerta} onCerrar={() => setAlerta(null)} />
      <div className="d-flex justify-content-between mb-2">
        <span className="text-muted">{lista.length} solicitud(es)</span>
        <button className="btn btn-outline-primary btn-sm" onClick={cargar} disabled={cargando}>
          {cargando ? "Actualizando..." : "Actualizar"}
        </button>
      </div>

      <div className="table-responsive tabla-scroll bg-white border rounded">
        <table className="table table-sm table-hover align-middle mb-0">
          <thead className="table-light">
            <tr>
              <th>#</th>
              <th>Titulo</th>
              <th>Categoria</th>
              <th>Prioridad</th>
              <th>Estado</th>
              <th>Atencion</th>
              <th>Seguimiento</th>
              {puedeCambiar && <th>Cambiar estado</th>}
            </tr>
          </thead>
          <tbody>
            {lista.map((s) => (
              <tr key={s.id}>
                <td>{s.id}</td>
                <td>
                  <div>{s.titulo}</div>
                  <small className="text-muted">{s.descripcion}</small>
                </td>
                <td>{s.categoria?.nombre || `#${s.categoria?.id}`}</td>
                <td>{s.prioridad?.nombre} <small className="text-muted">(nivel {s.prioridad?.nivel})</small></td>
                <td><InsigniaEstado valor={s.estado} /></td>
                <td><InsigniaAtencion valor={s.atencion} /></td>
                <td><InsigniaSeguimiento valor={s.seguimiento} /></td>
                {puedeCambiar && (
                  <td style={{ minWidth: 200 }}>
                    {(SIGUIENTES[s.estado] || []).length > 0 ? (
                      <div className="input-group input-group-sm">
                        <select
                          className="form-select"
                          value={nuevoEstado[s.id] || ""}
                          onChange={(e) => setNuevoEstado((p) => ({ ...p, [s.id]: e.target.value }))}
                        >
                          <option value="">Seleccione...</option>
                          {SIGUIENTES[s.estado].map((e) => (
                            <option key={e} value={e}>{e}</option>
                          ))}
                        </select>
                        <button className="btn btn-primary" onClick={() => cambiar(s.id)} disabled={!nuevoEstado[s.id]}>
                          Aplicar
                        </button>
                      </div>
                    ) : (
                      <span className="text-muted">Sin cambios posibles</span>
                    )}
                  </td>
                )}
              </tr>
            ))}
            {lista.length === 0 && (
              <tr><td colSpan={puedeCambiar ? 8 : 7} className="text-center text-muted py-4">Sin solicitudes</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
