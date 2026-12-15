import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, mensajeError } from '../services/api';

@Component({
  selector: 'app-crear-articulo',
  imports: [FormsModule],
  template: `
    <section class="card">
      <h2>Crear artículo</h2>
      <form (ngSubmit)="guardar()">
        <label for="desc">Descripción</label>
        <input id="desc" name="desc" [(ngModel)]="descripcion" maxlength="100" required />
        <label for="precio">Precio</label>
        <input id="precio" name="precio" type="number" min="0" step="0.01" [(ngModel)]="precio" required />
        <div style="margin-top:18px">
          <button type="submit" [disabled]="!descripcion().trim() || precio() === null || guardando()">Guardar</button>
        </div>
      </form>
      @if (ok()) { <div class="msg-ok">{{ ok() }}</div> }
      @if (error()) { <div class="msg-err">{{ error() }}</div> }
    </section>
  `,
})
export class CrearArticuloComponent {
  private api = inject(ApiService);
  descripcion = signal('');
  precio = signal<number | null>(null);
  guardando = signal(false);
  ok = signal('');
  error = signal('');

  guardar() {
    this.ok.set(''); this.error.set(''); this.guardando.set(true);
    this.api.crearArticulo(this.descripcion().trim(), this.precio()!).subscribe({
      next: (a) => {
        this.ok.set(`Artículo creado con ID ${a.idArticulo}: ${a.descripcion} (${a.precio})`);
        this.descripcion.set(''); this.precio.set(null); this.guardando.set(false);
      },
      error: (e) => { this.error.set(mensajeError(e)); this.guardando.set(false); },
    });
  }
}
