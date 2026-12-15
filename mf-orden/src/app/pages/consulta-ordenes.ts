import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService, OrdenCabecera, mensajeError } from '../services/api';

/** Reutilizado para consulta por fecha de creación y por fecha de cancelación (data.modo). */
@Component({
  selector: 'app-consulta-ordenes',
  imports: [FormsModule],
  template: `
    <section class="card" style="max-width:1100px">
      <h2>{{ esCancelacion ? 'Órdenes canceladas (por fecha de cancelación)' : 'Consulta de órdenes (por fecha de creación)' }}</h2>
      <div class="row">
        <div>
          <label for="d">Desde</label>
          <input id="d" type="date" [(ngModel)]="desde" />
        </div>
        <div>
          <label for="h">Hasta</label>
          <input id="h" type="date" [(ngModel)]="hasta" />
        </div>
        <button type="button" (click)="buscar()" [disabled]="!desde() || !hasta()">Consultar</button>
      </div>

      @if (ok()) { <div class="msg-ok">{{ ok() }}</div> }
      @if (error()) { <div class="msg-err">{{ error() }}</div> }

      @if (buscado() && !ordenes().length && !error()) {
        <p>No se encontraron órdenes en el rango indicado.</p>
      }

      @if (ordenes().length) {
        <table>
          <thead>
            <tr>
              <th>ID</th><th>Creación</th><th>Cancelación</th><th>Estado</th><th>Cliente</th>
              <th class="num">Subtotal</th><th class="num">IVA</th><th class="num">Total</th><th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            @for (o of ordenes(); track o.idOrdenVenta) {
              <tr>
                <td>{{ o.idOrdenVenta }}</td>
                <td>{{ o.fechaCreacion }}</td>
                <td>{{ o.fechaCancelacion ?? '-' }}</td>
                <td>
                  <span class="badge" [class.b-activo]="o.estado === 1" [class.b-cancel]="o.estado === 2">
                    {{ o.estado === 1 ? 'Activo' : 'Cancelado' }}
                  </span>
                </td>
                <td>{{ o.idCliente }} - {{ o.nombreDelCliente }}</td>
                <td class="num">{{ o.subTotal.toFixed(2) }}</td>
                <td class="num">{{ o.iva.toFixed(2) }}</td>
                <td class="num">{{ o.total.toFixed(2) }}</td>
                <td>
                  <button type="button" class="icon" title="Ver detalle" (click)="toggle(o.idOrdenVenta)">✏️</button>
                  <button type="button" class="danger" title="Cancelar orden"
                          [disabled]="o.estado === 2" (click)="cancelar(o)">Cancelar</button>
                </td>
              </tr>
              @if (abiertas().has(o.idOrdenVenta)) {
                <tr class="detalle">
                  <td colspan="9">
                    <table>
                      <thead>
                        <tr><th>ID detalle</th><th>Artículo</th><th class="num">Cantidad</th><th class="num">Precio</th><th class="num">Total</th></tr>
                      </thead>
                      <tbody>
                        @for (d of o.detalles; track d.idOrdenVentaDetalle) {
                          <tr>
                            <td>{{ d.idOrdenVentaDetalle }}</td>
                            <td>{{ d.idArticulo }}</td>
                            <td class="num">{{ d.cantidad.toFixed(2) }}</td>
                            <td class="num">{{ d.precio.toFixed(2) }}</td>
                            <td class="num">{{ d.totalArticulo.toFixed(2) }}</td>
                          </tr>
                        }
                      </tbody>
                    </table>
                  </td>
                </tr>
              }
            }
          </tbody>
        </table>
      }
    </section>
  `,
})
export class ConsultaOrdenesComponent {
  private api = inject(ApiService);
  esCancelacion = inject(ActivatedRoute).snapshot.data['modo'] === 'cancelacion';

  desde = signal('');
  hasta = signal('');
  ordenes = signal<OrdenCabecera[]>([]);
  abiertas = signal<Set<number>>(new Set());
  buscado = signal(false);
  ok = signal('');
  error = signal('');

  buscar() {
    this.ok.set(''); this.error.set('');
    const obs = this.esCancelacion
      ? this.api.ordenesPorFechaCancelacion(this.desde(), this.hasta(), 2)
      : this.api.ordenesPorFechaCreacion(this.desde(), this.hasta());
    obs.subscribe({
      next: (r) => { this.ordenes.set(r); this.abiertas.set(new Set()); this.buscado.set(true); },
      error: (e) => this.error.set(mensajeError(e)),
    });
  }

  toggle(id: number) {
    this.abiertas.update((s) => {
      const n = new Set(s);
      n.has(id) ? n.delete(id) : n.add(id);
      return n;
    });
  }

  cancelar(o: OrdenCabecera) {
    if (!confirm(`¿Cancelar la orden ${o.idOrdenVenta}?`)) return;
    this.ok.set(''); this.error.set('');
    this.api.cancelarOrden(o.idOrdenVenta).subscribe({
      next: (r) => {
        this.ok.set(`Orden ${r.idOrdenVenta} cancelada.`);
        this.ordenes.update((ls) => ls.map((x) => (x.idOrdenVenta === r.idOrdenVenta ? r : x)));
      },
      error: (e) => this.error.set(mensajeError(e)),
    });
  }
}
