import React, { useState } from "react";
import { useMsal } from "@azure/msal-react";
import { claimsRoles } from "../api";
import Solicitudes from "./Solicitudes";
import NuevaSolicitud from "./NuevaSolicitud";
import Catalogo from "./Catalogo";
import Seguimiento from "./Seguimiento";
import Revisiones from "./Revisiones";
import Versionamiento from "./Versionamiento";

const TODAS = [
  { id: "solicitudes", roles: ["Cliente", "Operador", "Administrador"] },
  { id: "nueva", titulo: "Nueva solicitud", roles: ["Cliente", "Administrador"] },
  { id: "catalogo", titulo: "Catalogo", roles: ["Cliente", "Operador", "Administrador"] },
  { id: "seguimiento", titulo: "Seguimiento Kafka", roles: ["Operador", "Administrador"] },
  { id: "revisiones", titulo: "Revisiones de prioridad", roles: ["Administrador"] },
  { id: "versiones", titulo: "Versionamiento v1/v2", roles: ["Operador", "Administrador"] },
];

export default function Panel() {
  const { instance, accounts } = useMsal();
  const cuenta = instance.getActiveAccount() || accounts[0];
  const roles = claimsRoles(cuenta);
  const [activa, setActiva] = useState("solicitudes");
  const [version, setVersion] = useState(0); // fuerza recarga al crear una solicitud

  const veTodas = roles.includes("Operador") || roles.includes("Administrador");
  const tabs = TODAS.filter((t) => t.roles.some((r) => roles.includes(r))).map((t) => ({
    ...t,
    titulo: t.id === "solicitudes" ? (veTodas ? "Todas las solicitudes" : "Mis solicitudes") : t.titulo,
  }));

  const salir = () => instance.logoutRedirect({ account: cuenta });

  return (
    <>
      <nav className="navbar navbar-dark bg-primary mb-3">
        <div className="container">
          <span className="navbar-brand mb-0 h1">
            MesaTech Cloud <small>mesa de soporte</small>
          </span>
          <div className="d-flex align-items-center gap-3 text-white">
            <span>
              {cuenta?.name}{" "}
              {roles.map((r) => (
                <span key={r} className="badge text-bg-light ms-1">{r}</span>
              ))}
            </span>
            <button className="btn btn-outline-light btn-sm" onClick={salir}>Salir</button>
          </div>
        </div>
      </nav>

      <div className="container pb-5">
        {tabs.length === 0 && (
          <div className="alert alert-warning">
            Su usuario no tiene un rol asignado en la aplicacion (Cliente, Operador o Administrador).
            Pida al administrador que se lo asigne en Entra ID.
          </div>
        )}

        <ul className="nav nav-tabs mb-3">
          {tabs.map((t) => (
            <li className="nav-item" key={t.id}>
              <button
                className={`nav-link ${activa === t.id ? "active" : ""}`}
                onClick={() => setActiva(t.id)}
              >
                {t.titulo}
              </button>
            </li>
          ))}
        </ul>

        {activa === "solicitudes" && <Solicitudes roles={roles} refrescar={version} />}
        {activa === "nueva" && (
          <NuevaSolicitud
            onCreada={() => {
              setVersion((v) => v + 1);
              setActiva("solicitudes");
            }}
          />
        )}
        {activa === "catalogo" && <Catalogo roles={roles} />}
        {activa === "seguimiento" && <Seguimiento />}
        {activa === "revisiones" && <Revisiones />}
        {activa === "versiones" && <Versionamiento />}
      </div>
    </>
  );
}
