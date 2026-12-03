import React, { useEffect, useState } from "react";
import { useApi, mensajeError } from "../api";
import Alerta from "./Alerta";

export default function NuevaSolicitud({ onCreada }) {
  const api = useApi();
  const [categorias, setCategorias] = useState([]);
  const [prioridades, setPrioridades] = useState([]);
  const [form, setForm] = useState({ titulo: "", descripcion: "", categoriaId: "", prioridadId: "" });
  const [alerta, setAlerta] = useState(null);
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    (async () => {
      try {
        // solo categorias que ya llegaron a Solicitudes por RabbitMQ
        setCategorias((await api("get", "/v1/solicitudes/categorias-disponibles")) || []);
        setPrioridades((await api("get", "/v1/prioridades")) || []);
      } catch (e) {
        setAlerta(mensajeError(e));
      }
    })();
  }, [api]);

  const cambiar = (campo) => (e) => setForm((f) => ({ ...f, [campo]: e.target.value }));

  const enviar = async (e) => {
    e.preventDefault();
    setEnviando(true);
    try {
      await api("post", "/v2/solicitudes", {
        titulo: form.titulo,
        descripcion: form.descripcion,
        categoriaId: Number(form.categoriaId),
        prioridadId: Number(form.prioridadId),
      });
      onCreada();
    } catch (err) {
      const m = mensajeError(err);
      setAlerta(m);
      // 502: la solicitud si se guardo, solo falto confirmar el evento
      if (err?.response?.status === 502) onCreada();
    } finally {
      setEnviando(false);
    }
  };

  return (
    <form className="bg-white border rounded p-3" onSubmit={enviar} style={{ maxWidth: 640 }}>
      <Alerta alerta={alerta} onCerrar={() => setAlerta(null)} />

      <div className="mb-3">
        <label className="form-label">Titulo</label>
        <input className="form-control" maxLength={150} required value={form.titulo} onChange={cambiar("titulo")} />
      </div>
      <div className="mb-3">
        <label className="form-label">Descripcion</label>
        <textarea className="form-control" rows={3} maxLength={2000} required value={form.descripcion} onChange={cambiar("descripcion")} />
      </div>
      <div className="row">
        <div className="col-md-6 mb-3">
          <label className="form-label">Categoria</label>
          <select className="form-select" required value={form.categoriaId} onChange={cambiar("categoriaId")}>
            <option value="">Seleccione...</option>
            {categorias.map((c) => (
              <option key={c.id} value={c.id}>{c.nombre}</option>
            ))}
          </select>
          {categorias.length === 0 && (
            <div className="form-text text-warning">Aun no hay categorias sincronizadas por RabbitMQ.</div>
          )}
        </div>
        <div className="col-md-6 mb-3">
          <label className="form-label">Prioridad</label>
          <select className="form-select" required value={form.prioridadId} onChange={cambiar("prioridadId")}>
            <option value="">Seleccione...</option>
            {prioridades.map((p) => (
              <option key={p.id} value={p.id}>{p.nombre} (nivel {p.nivel})</option>
            ))}
          </select>
        </div>
      </div>
      <button className="btn btn-primary" disabled={enviando}>
        {enviando ? "Enviando..." : "Crear solicitud"}
      </button>
    </form>
  );
}
