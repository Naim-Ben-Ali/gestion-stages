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
RUN npm ci --no-audit --no-fund

COPY . .
RUN npx ng build --configuration production

# ---------- Étape 2 : service web ----------
FROM nginx:stable-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
