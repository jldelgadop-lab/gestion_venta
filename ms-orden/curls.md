# cURL de ms-orden (para importar en Postman: Import > Raw text)

Base URL: `http://localhost:8080`

## 1. Crear cliente
```bash
curl --location 'http://localhost:8080/api/clientes' \
--header 'Content-Type: application/json' \
--data '{
    "nombreCliente": "Juan Pérez"
}'
```

## 2. Crear artículo
```bash
curl --location 'http://localhost:8080/api/articulos' \
--header 'Content-Type: application/json' \
--data '{
    "descripcion": "Teclado mecánico",
    "precio": 45.50
}'
```

## 3. Crear orden (un detalle por artículo)
```bash
curl --location 'http://localhost:8080/api/ordenes' \
--header 'Content-Type: application/json' \
--data '{
    "idCliente": 1,
    "items": [
        { "idArticulo": 1, "cantidad": 2 },
        { "idArticulo": 2, "cantidad": 1.5 }
    ]
}'
```

## 4. Cancelar orden
```bash
curl --location --request PUT 'http://localhost:8080/api/ordenes/1/cancelar'
```

## 5. Obtener orden por ID (con detalles)
```bash
curl --location 'http://localhost:8080/api/ordenes/1'
```

## 6. Órdenes por rango de fecha de creación
```bash
curl --location 'http://localhost:8080/api/ordenes/fecha-creacion?desde=2026-01-01&hasta=2026-12-31'
```

## 7. Órdenes por rango de fecha de cancelación (estado 1 = activo, 2 = cancelado)
```bash
curl --location 'http://localhost:8080/api/ordenes/fecha-cancelacion?desde=2026-01-01&hasta=2026-12-31&estado=2'
```

## 8. Obtener cliente por ID
```bash
curl --location 'http://localhost:8080/api/clientes/1'
```

## 9. Obtener artículo por ID
```bash
curl --location 'http://localhost:8080/api/articulos/1'
```
