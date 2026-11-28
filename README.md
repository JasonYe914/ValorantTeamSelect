This website is based on the team selection feature in Fifa. It gets valorant players from the database and allows the user to make their "perfect" Valorant team




## Project structure

- `frontend/` - React + Vite client. From `frontend/`: `npm install`, then `npm run dev` (http://localhost:5173), `npm run build`, `npm run lint`.
- `backend/` - Spring Boot API (Java 24, Maven wrapper). From `backend/`: copy `src/main/resources/application-example.properties` to `src/main/resources/application.properties` and set your Postgres credentials, then run `./mvnw spring-boot:run` (Windows cmd: `mvnw.cmd spring-boot:run`). API: http://localhost:7070/api/v1/vl. Tests: `./mvnw test`.

# React + Vite

This template provides a minimal setup to get React working in Vite with HMR and some ESLint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Babel](https://babeljs.io/) for Fast Refresh
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/) for Fast Refresh

## Expanding the ESLint configuration

If you are developing a production application, we recommend using TypeScript with type-aware lint rules enabled. Check out the [TS template](https://github.com/vitejs/vite/tree/main/packages/create-vite/template-react-ts) for information on how to integrate TypeScript and [`typescript-eslint`](https://typescript-eslint.io) in your project.
