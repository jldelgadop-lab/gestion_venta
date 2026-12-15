import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, mensajeError } from '../services/api';

@Component({
  selector: 'app-crear-cliente',
  imports: [FormsModule],
  template: `
    <section class="card">
      <h2>Crear cliente</h2>
      <form (ngSubmit)="guardar()">
        <label for="nombre">Nombre completo del cliente</label>
        <input id="nombre" name="nombre" [(ngModel)]="nombre" maxlength="100" required />
        <div style="margin-top:18px">
          <button type="submit" [disabled]="!nombre().trim() || guardando()">Guardar</button>
        </div>
      </form>
      @if (ok()) { <div class="msg-ok">{{ ok() }}</div> }
      @if (error()) { <div class="msg-err">{{ error() }}</div> }
    </section>
  `,
})
export class CrearClienteComponent {
  private api = inject(ApiService);
  nombre = signal('');
  guardando = signal(false);
  ok = signal('');
  error = signal('');

  guardar() {
    this.ok.set(''); this.error.set(''); this.guardando.set(true);
    this.api.crearCliente(this.nombre().trim()).subscribe({
      next: (c) => {
        this.ok.set(`Cliente creado con ID ${c.idCliente}: ${c.nombreCliente}`);
        this.nombre.set(''); this.guardando.set(false);
      },
      error: (e) => { this.error.set(mensajeError(e)); this.guardando.set(false); },
    });
  }
}
