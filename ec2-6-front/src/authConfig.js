// Configuracion de Microsoft Entra ID (MSAL).
// Los valores REACT_APP_* se fijan al compilar (docker compose build) desde el archivo .env.

const tenantId = process.env.REACT_APP_TENANT_ID;
const clientId = process.env.REACT_APP_CLIENT_ID;
const apiClientId = process.env.REACT_APP_API_CLIENT_ID || clientId;

export const configCompleta = Boolean(
  tenantId && clientId && process.env.REACT_APP_API_URL
);

// La URL de redireccion es la del sitio desde el que se abre la app:
//   local  -> http://localhost:3000/
//   AWS    -> https://xxxx.cloudfront.net/
// Ambas deben estar registradas como "Aplicacion de pagina unica" en Entra ID.
const origen = window.location.origin + "/";

export const msalConfig = {
  auth: {
    clientId,
    authority: `https://login.microsoftonline.com/${tenantId}`,
    redirectUri: origen,
    postLogoutRedirectUri: origen,
  },
  cache: {
    cacheLocation: "sessionStorage",
  },
};

export const apiScopes = [
  `api://${apiClientId}/solicitudes.read`,
  `api://${apiClientId}/solicitudes.write`,
  `api://${apiClientId}/catalogo.admin`,
];

export const loginRequest = { scopes: apiScopes };
