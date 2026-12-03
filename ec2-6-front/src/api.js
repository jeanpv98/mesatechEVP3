import { useCallback } from "react";
import axios from "axios";
import { useMsal } from "@azure/msal-react";
import { InteractionRequiredAuthError } from "@azure/msal-browser";
import { apiScopes } from "./authConfig";

export const API_URL = (process.env.REACT_APP_API_URL || "").replace(/\/+$/, "");

/**
 * Hook que devuelve api(metodo, ruta, cuerpo): obtiene el access token de Entra ID
 * y llama a API Gateway -> BFF con Authorization: Bearer.
 */
export function useApi() {
  const { instance, accounts } = useMsal();

  return useCallback(
    async (metodo, ruta, cuerpo) => {
      const cuenta = instance.getActiveAccount() || accounts[0];
      let token;
      try {
        const r = await instance.acquireTokenSilent({ scopes: apiScopes, account: cuenta });
        token = r.accessToken;
      } catch (e) {
        if (e instanceof InteractionRequiredAuthError) {
          await instance.acquireTokenRedirect({ scopes: apiScopes, account: cuenta });
          return undefined;
        }
        throw e;
      }
      const respuesta = await axios({
        method: metodo,
        url: API_URL + ruta,
        data: cuerpo,
        headers: { Authorization: `Bearer ${token}` },
      });
      return respuesta.data;
    },
    [instance, accounts]
  );
}

/** Traduce un error de axios a { nivel, texto } para mostrarlo en una alerta. */
export function mensajeError(error) {
  const estado = error?.response?.status;
  const datos = error?.response?.data;
  const detalle =
    (datos && (datos.error || datos.message)) ||
    (typeof datos === "string" ? datos : null);

  if (estado === 502) {
    // El dato se guardo pero el broker (Kafka o RabbitMQ) no confirmo el evento
    return {
      nivel: "warning",
      texto:
        (detalle || "El dato se guardo, pero el evento no fue confirmado por el broker.") +
        (datos?.eventId ? ` (eventId: ${datos.eventId})` : ""),
    };
  }
  if (estado === 400 && datos?.campos) {
    return {
      nivel: "danger",
      texto: Object.entries(datos.campos).map(([c, m]) => `${c}: ${m}`).join(" | "),
    };
  }
  if (estado === 401) return { nivel: "danger", texto: "Sesion no valida o expirada (401)." };
  if (estado === 403) return { nivel: "danger", texto: "No tiene permiso para esta operacion (403)." };
  if (estado === 503) return { nivel: "danger", texto: detalle || "Servicio no disponible (503)." };
  if (!error?.response) return { nivel: "danger", texto: "No se pudo contactar a la API (red o CORS)." };
  return { nivel: "danger", texto: detalle || `Error ${estado}` };
}

export function claimsRoles(cuenta) {
  const roles = cuenta?.idTokenClaims?.roles;
  return Array.isArray(roles) ? roles : [];
}
