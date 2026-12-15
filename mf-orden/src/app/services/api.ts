import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export const API_URL = 'http://localhost:8080/api';

export interface Cliente { idCliente: number; nombreCliente: string; }
export interface Articulo { idArticulo: number; descripcion: string; precio: number; }

export interface OrdenDetalle {
  idOrdenVentaDetalle: number;
  idOrdenVenta: number;
  idArticulo: number;
  cantidad: number;
  precio: number;
  totalArticulo: number;
}

export interface OrdenCabecera {
  idOrdenVenta: number;
  fechaCreacion: string;
  fechaCancelacion: string | null;
  estado: number; // 1 activo, 2 cancelado
  idCliente: number;
  nombreDelCliente: string;
  subTotal: number;
  iva: number;
  total: number;
  detalles: OrdenDetalle[];
}

export interface OrdenItemRequest { idArticulo: number; cantidad: number; precio: number; }
export interface OrdenRequest { idCliente: number; items: OrdenItemRequest[]; }

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  crearCliente(nombreCliente: string): Observable<Cliente> {
    return this.http.post<Cliente>(`${API_URL}/clientes`, { nombreCliente });
  }
  obtenerCliente(id: number): Observable<Cliente> {
    return this.http.get<Cliente>(`${API_URL}/clientes/${id}`);
  }
  crearArticulo(descripcion: string, precio: number): Observable<Articulo> {
    return this.http.post<Articulo>(`${API_URL}/articulos`, { descripcion, precio });
  }
  obtenerArticulo(id: number): Observable<Articulo> {
    return this.http.get<Articulo>(`${API_URL}/articulos/${id}`);
  }
  crearOrden(req: OrdenRequest): Observable<OrdenCabecera> {
    return this.http.post<OrdenCabecera>(`${API_URL}/ordenes`, req);
  }
  cancelarOrden(id: number): Observable<OrdenCabecera> {
    return this.http.put<OrdenCabecera>(`${API_URL}/ordenes/${id}/cancelar`, {});
  }
  ordenesPorFechaCreacion(desde: string, hasta: string): Observable<OrdenCabecera[]> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<OrdenCabecera[]>(`${API_URL}/ordenes/fecha-creacion`, { params });
  }
  ordenesPorFechaCancelacion(desde: string, hasta: string, estado = 2): Observable<OrdenCabecera[]> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta).set('estado', estado);
    return this.http.get<OrdenCabecera[]>(`${API_URL}/ordenes/fecha-cancelacion`, { params });
  }
}

/** Extrae el mensaje de error devuelto por el backend. */
export function mensajeError(e: any): string {
  if (e?.status === 0) return 'No se pudo conectar con el backend (http://localhost:8080).';
  return e?.error?.error ?? 'Error inesperado.';
}
