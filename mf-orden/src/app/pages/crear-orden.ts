import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, mensajeError } from '../services/api';

interface Linea {
  idArticulo: number;
  descripcion: string;
  cantidad: number;
  precio: number;
}

@Component({
  selector: 'app-crear-orden',
  imports: [FormsModule],
  template: `
    <section class="card">
      <h2>Crear orden de venta</h2>

      <h3>Cliente</h3>
      <div class="row">
        <div>
          <label for="idc">ID cliente</label>
          <input id="idc" type="number" min="1" [(ngModel)]="idCliente" (keyup.enter)="buscarCliente()" />
        </div>
        <button type="button" class="sec" (click)="buscarCliente()" [disabled]="!idCliente()">Buscar</button>
        <div>
          <label for="nc">Nombre</label>
          <input id="nc" [value]="nombreCliente()" readonly />
        </div>
      </div>

      <h3>Agregar artículo</h3>
      <div class="row">
        <div>
          <label for="ida">Código artículo</label>
          <input id="ida" type="number" min="1" [(ngModel)]="idArticulo" (keyup.enter)="buscarArticulo()" />
        </div>
        <button type="button" class="sec" (click)="buscarArticulo()" [disabled]="!idArticulo()">Buscar</button>
        <div>
          <label for="da">Descripción</label>
          <input id="da" [value]="artDescripcion()" readonly />
        </div>
      </div>
      <div class="row">
        <div>
          <label for="pa">Precio (editable)</label>
          <input id="pa" type="number" min="0" step="0.01" [(ngModel)]="artPrecio" [disabled]="!artDescripcion()" />
        </div>
        <div>
          <label for="ca">Cantidad</label>
          <input id="ca" type="number" min="0.01" step="0.01" [(ngModel)]="artCantidad" [disabled]="!artDescripcion()" />
        </div>
        <button type="button" (click)="agregar()" [disabled]="!puedeAgregar()">Agregar</button>
      </div>

      @if (lineas().length) {
        <table>
          <thead>
            <tr><th>Código</th><th>Descripción</th><th class="num">Cantidad</th><th class="num">Precio</th><th class="num">Total</th><th></th></tr>
          </thead>
          <tbody>
            @for (l of lineas(); track $index) {
              <tr>
                <td>{{ l.idArticulo }}</td>
                <td>{{ l.descripcion }}</td>
                <td class="num">{{ l.cantidad }}</td>
                <td class="num">{{ l.precio.toFixed(2) }}</td>
                <td class="num">{{ (l.cantidad * l.precio).toFixed(2) }}</td>
                <td><button type="button" class="danger" (click)="quitar($index)">Quitar</button></td>
              </tr>
            }
          </tbody>
          <tfoot>
            <tr><th colspan="4" class="num">Subtotal (sin IVA)</th><th class="num">{{ subtotal().toFixed(2) }}</th><th></th></tr>
          </tfoot>
        </table>
      }

      <div style="margin-top:20px">
        <button type="button" (click)="guardar()" [disabled]="!nombreCliente() || !lineas().length || guardando()">Guardar orden</button>
      </div>

      @if (ok()) { <div class="msg-ok">{{ ok() }}</div> }
      @if (error()) { <div class="msg-err">{{ error() }}</div> }
    </section>
  `,
})
export class CrearOrdenComponent {
  private api = inject(ApiService);

  idCliente = signal<number | null>(null);
  nombreCliente = signal('');

  idArticulo = signal<number | null>(null);
  artDescripcion = signal('');
  artPrecio = signal<number | null>(null);
  artCantidad = signal<number | null>(1);

  lineas = signal<Linea[]>([]);
  subtotal = computed(() => this.lineas().reduce((s, l) => s + l.cantidad * l.precio, 0));
  guardando = signal(false);
  ok = signal('');
  error = signal('');

  puedeAgregar = computed(() =>
    !!this.artDescripcion() && (this.artPrecio() ?? -1) >= 0 && (this.artCantidad() ?? 0) > 0);

  buscarCliente() {
    this.limpiarMensajes();
    this.nombreCliente.set('');
    const id = this.idCliente();
    if (!id) return;
    this.api.obtenerCliente(id).subscribe({
      next: (c) => this.nombreCliente.set(c.nombreCliente),
      error: (e) => this.error.set(mensajeError(e)),
    });
  }

  buscarArticulo() {
    this.limpiarMensajes();
    this.artDescripcion.set('');
    this.artPrecio.set(null);
    const id = this.idArticulo();
    if (!id) return;
    this.api.obtenerArticulo(id).subscribe({
      next: (a) => { this.artDescripcion.set(a.descripcion); this.artPrecio.set(a.precio); },
      error: (e) => this.error.set(mensajeError(e)),
    });
  }

  agregar() {
    this.lineas.update((ls) => [...ls, {
      idArticulo: this.idArticulo()!,
      descripcion: this.artDescripcion(),
      cantidad: this.artCantidad()!,
      precio: this.artPrecio()!,
    }]);
    this.idArticulo.set(null); this.artDescripcion.set(''); this.artPrecio.set(null); this.artCantidad.set(1);
  }

  quitar(i: number) {
    this.lineas.update((ls) => ls.filter((_, idx) => idx !== i));
  }

  guardar() {
    this.limpiarMensajes();
    this.guardando.set(true);
    this.api.crearOrden({
      idCliente: this.idCliente()!,
      items: this.lineas().map((l) => ({ idArticulo: l.idArticulo, cantidad: l.cantidad, precio: l.precio })),
    }).subscribe({
      next: (o) => {
        this.ok.set(`Orden ${o.idOrdenVenta} creada. Subtotal ${o.subTotal.toFixed(2)}, IVA ${o.iva.toFixed(2)}, Total ${o.total.toFixed(2)}`);
        this.idCliente.set(null); this.nombreCliente.set(''); this.lineas.set([]);
        this.guardando.set(false);
      },
      error: (e) => { this.error.set(mensajeError(e)); this.guardando.set(false); },
    });
  }

  private limpiarMensajes() { this.ok.set(''); this.error.set(''); }
}
