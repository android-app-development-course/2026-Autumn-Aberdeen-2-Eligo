# Eligo H5 Client

The H5 client is built with Vue 3, Vite, and uni-app. It contains 18 pages for the Eligo activity and social experience and can also produce a WeChat Mini Program build.

## Requirements

- Node.js compatible with the versions in `package.json` and `package-lock.json`.
- WeChat Developer Tools to preview or run the Mini Program build.

## Install and run

Install the locked dependencies:

```bash
npm ci
```

Start the WeChat Mini Program development build:

```bash
npm run dev:mp-weixin
```

Import `dist/dev/mp-weixin` in WeChat Developer Tools.

To run the H5 browser development server:

```bash
npm run dev:h5
```

Vite listens on port 3003 and proxies `/api` requests to `http://127.0.0.1:8080`. Start the backend first for API-backed features.

## Production builds

Build the WeChat Mini Program:

```bash
npm run build:mp-weixin
```

Import `dist/build/mp-weixin` in WeChat Developer Tools.

Build the H5 site:

```bash
npm run build:h5
```

The generated site is written under `dist/build/h5`. The root `backend/docker-compose.yml` builds this project and serves it behind Nginx.

## API configuration

`VITE_API_BASE_URL` can be set for a configured API host. The default development setup uses Vite's `/api` proxy to the local backend. For a physical device or a deployed Mini Program, configure an approved HTTPS API domain as required by the target platform. Do not commit local `.env` files.

The account and profile flows use the real API by default. To create a visual-only build that explicitly uses mock profile data, set `VITE_PROFILE_DATA_MODE=mock` before building. Mock mode is for visual demonstration only and must not be reported as a successful API integration test. The rest of the mock fixtures are in `src/mock/`.

## Source layout

- `src/pages/` contains the application pages.
- `src/api/` contains API modules and request handling.
- `src/components/` contains shared Vue components.
- `src/mock/` contains explicit demonstration fixtures.
- `src/static/` contains illustrations and icons.
- `src/pages.json` and `src/manifest.json` contain page and platform configuration.

Generated `node_modules/` and `dist/` directories are excluded from version control.
