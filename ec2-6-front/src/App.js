import React from "react";
import { AuthenticatedTemplate, UnauthenticatedTemplate, useMsal } from "@azure/msal-react";
import { loginRequest, configCompleta } from "./authConfig";
import Panel from "./components/Panel";

export default function App() {
  const { instance } = useMsal();

  if (!configCompleta) {
    return (
      <div className="container py-5">
        <div className="alert alert-danger">
          Falta configuracion: REACT_APP_API_URL, REACT_APP_TENANT_ID y REACT_APP_CLIENT_ID.
          Revise el archivo <code>.env</code> y vuelva a construir la imagen.
        </div>
      </div>
    );
  }

  return (
    <>
      <UnauthenticatedTemplate>
        <div className="container py-5 text-center">
          <h1 className="mb-1">MesaTech Cloud</h1>
          <p className="text-muted mb-4">Mesa de soporte</p>
          <button className="btn btn-primary btn-lg" onClick={() => instance.loginRedirect(loginRequest)}>
            Iniciar sesion con Microsoft
          </button>
        </div>
      </UnauthenticatedTemplate>

      <AuthenticatedTemplate>
        <Panel />
      </AuthenticatedTemplate>
    </>
  );
}
