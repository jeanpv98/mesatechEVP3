import React, { useCallback, useEffect, useState } from "react";
import { useApi, mensajeError } from "../api";
import Alerta from "./Alerta";

export default function Catalogo({ roles }) {
  const api = useApi();
  const esAdmin = roles.includes("Administrador");
  const [categorias, setCategorias] = useState([]);
  const [prioridades, setPrioridades] = useState([]);
  const [alerta, setAlerta] = useState(null);
  const [nombre, setNombre] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [renombrando, setRenombrando] = useState({});

  const cargar = useCallback(async () => {
    try {
      setCategorias((await api("get", "/v2/categorias")) || []);
      setPrioridades((await api("get", "/v1/prioridades")) || []);
    } catch (e) {
      setAlerta(mensajeError(e));
    }
  }, [api]);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const crearCategoria = async (e) => {
    e.preventDefault();
    try {
      await api("post", "/v1/categorias", { nombre, descripcion: descripcion || null });
      setAlerta({ nivel: "success", texto: `Categoria "${nombre}" creada y publicada en RabbitMQ.` });
      setNombre("");
      setDescripcion("");
    } catch (err) {
      setAlerta(mensajeError(err)); // 502 = guardada pero RabbitMQ no confirmo
    }
    await cargar();
    setTimeout(cargar, 2000);
  };

  const reenviar = async (id) => {
    try {
      await api("post", `/v1/categorias/${id}/reenviar`);
      setAlerta({ nivel: "success", texto: `Evento de la categoria ${id} reenviado.` });
    } catch (err) {
      setAlerta(mensajeError(err));
    }
    setTimeout(cargar, 1500);
  };

  const renombrar = async (id) => {
    const nuevo = renombrando[id];
    if (nuevo === undefined || nuevo === "") return;
    try {
      const r = await api("patch", `/v1/prioridades/${id}`, { nombre: nuevo });
      setAlerta({
        nivel: "success",
        texto: `Prioridad ${id} renombrada. Evento Kafka ${r?.eventId} confirmado; la decision aparece en "Revisiones de prioridad".`,
      });
      setRenombrando((p) => ({ ...p, [id]: undefined }));
    } catch (err) {
      setAlerta(mensajeError(err));
    }
    cargar();
  };

  return (
    <div className="row g-4">
      <div className="col-12">
        <Alerta alerta={alerta} onCerrar={() => setAlerta(null)} />
      </div>

      <div className="col-lg-7">
        <h5>Categorias</h5>
        <div className="table-responsive bg-white border rounded">
          <table className="table table-sm align-middle mb-0">
            <thead className="table-light">
              <tr><th>#</th><th>Nombre</th><th>Estado de sincronizacion</th>{esAdmin && <th />}</tr>
            </thead>
            <tbody>
              {categorias.map((c) => (
                <tr key={c.id}>
                  <td>{c.id}</td>
                  <td>{c.nombre}</td>
                  <td>
                    {c.sincronizada
                      ? <span className="badge text-bg-success">Disponible en Solicitudes</span>
                      : <span className="badge text-bg-warning">Pendiente</span>}
                  </td>
                  {esAdmin && (
                    <td className="text-end">
                      {!c.sincronizada && (
                        <button className="btn btn-outline-secondary btn-sm" onClick={() => reenviar(c.id)}>
                          Reenviar
                        </button>
                      )}
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        {esAdmin && (
          <form className="bg-white border rounded p-3 mt-3" onSubmit={crearCategoria}>
            <h6>Nueva categoria</h6>
            <div className="row g-2">
              <div className="col-md-4">
                <input className="form-control" placeholder="Nombre" required maxLength={80}
                       value={nombre} onChange={(e) => setNombre(e.target.value)} />
              </div>
              <div className="col-md-5">
                <input className="form-control" placeholder="Descripcion (opcional)" maxLength={255}
                       value={descripcion} onChange={(e) => setDescripcion(e.target.value)} />
              </div>
              <div className="col-md-3">
                <button className="btn btn-primary w-100">Crear</button>
              </div>
            </div>
          </form>
        )}
      </div>

      <div className="col-lg-5">
        <h5>Prioridades</h5>
        <div className="table-responsive bg-white border rounded">
          <table className="table table-sm align-middle mb-0">
            <thead className="table-light">
              <tr><th>#</th><th>Nombre</th><th>Nivel</th>{esAdmin && <th>Renombrar</th>}</tr>
            </thead>
            <tbody>
              {prioridades.map((p) => (
                <tr key={p.id}>
                  <td>{p.id}</td>
                  <td>{p.nombre}</td>
                  <td>{p.nivel}</td>
                  {esAdmin && (
                    <td style={{ minWidth: 210 }}>
                      <div className="input-group input-group-sm">
                        <input className="form-control" maxLength={80} placeholder="Nuevo nombre"
                               value={renombrando[p.id] ?? ""}
                               onChange={(e) => setRenombrando((r) => ({ ...r, [p.id]: e.target.value }))} />
                        <button className="btn btn-outline-primary" onClick={() => renombrar(p.id)}>Guardar</button>
                      </div>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {esAdmin && (
          <div className="form-text">
            Cambiar solo mayusculas o espacios se registra como correccion de formato; cualquier otro
            cambio requiere revision.
          </div>
        )}
      </div>
    </div>
  );
}
