# =====================================================================
#  Image du FRONTEND Angular (CSR) — build multi-étapes
#  Étape 1 : compile l'application Angular avec Node
#  Étape 2 : sert les fichiers statiques avec nginx, qui relaie /api vers le backend
# =====================================================================

# ---------- Étape 1 : compilation ----------
FROM node:22-alpine AS build
WORKDIR /app

# Dépendances d'abord (cache Docker tant que package-lock.json ne change pas)
COPY package.json package-lock.json ./
# Connexion lente : plus de tentatives et des délais plus longs ; le cache npm (--mount=type=cache)
# est conservé entre deux builds, donc un build interrompu reprend sans tout retélécharger.
RUN --mount=type=cache,target=/root/.npm \
    npm config set fetch-retries 6 \
 && npm config set fetch-retry-mintimeout 20000 \
 && npm config set fetch-retry-maxtimeout 180000 \
 && npm config set fetch-timeout 900000 \
 && npm ci --no-audit --no-fund --prefer-offline

COPY . .
RUN npx ng build --configuration production

# ---------- Étape 2 : service web ----------
FROM nginx:stable-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
