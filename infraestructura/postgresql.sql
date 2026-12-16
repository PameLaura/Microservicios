SELECT 'CREATE DATABASE db_catalogo' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'db_catalogo')\gexec
SELECT 'CREATE DATABASE db_inventario' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'db_inventario')\gexec
SELECT 'CREATE DATABASE db_caja' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'db_caja')\gexec
SELECT 'CREATE DATABASE db_proveedores' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'db_proveedores')\gexec
