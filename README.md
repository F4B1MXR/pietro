# Inventario Pietro Santino

## Desplegar en Render

La aplicacion requiere Java 21 y una base de datos **MySQL accesible desde internet**.
Render no crea una base MySQL con este servicio: aprovisione una en un proveedor MySQL
externo y tenga a mano el host, puerto, nombre de la base, usuario y contrasena.
Una instancia PostgreSQL de Render no es compatible con el controlador incluido.

1. Suba este repositorio a GitHub.
2. En Render, cree un **Blueprint** y seleccione el repositorio. Render leera
   [`render.yaml`](./render.yaml) y construira la imagen definida en [`Dockerfile`](./Dockerfile).
3. Cuando Render lo solicite, configure `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.
   Para Filess, use el host, puerto, nombre de base, usuario y contrasena que
   aparecen en el panel. `DB_URL` debe tener este formato JDBC:
   `jdbc:mysql://HOST:PUERTO/NOMBRE_BASE?sslMode=REQUIRED`.
4. Espere a que termine el despliegue. Render genera `APP_ADMIN_CONTRASENA`;
   consulte su valor en **Environment** en el panel de Render. El correo inicial
   de administrador es `admin@gmail.com`. Cambie la contrasena al iniciar sesion.

El servicio escucha el puerto `PORT` que Render asigna. La conexion MySQL, sus
credenciales y la contrasena inicial se configuran como variables de entorno, no
se guardan en el repositorio. Mantenga el plan de base de datos con persistencia
habilitada para no perder la informacion de inventario. El pool de conexiones se
limita a cuatro para respetar el limite de cinco conexiones del plan gratuito de
Filess y dejar una disponible para administracion.
