import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="top">
      <h1>Gestión de Ordenes de venta</h1>
      <nav>
        <a routerLink="/crear-cliente" routerLinkActive="on">Crear cliente</a>
        <a routerLink="/crear-articulo" routerLinkActive="on">Crear artículo</a>
        <a routerLink="/crear-orden" routerLinkActive="on">Crear orden</a>
        <a routerLink="/ordenes" routerLinkActive="on">Consulta de órdenes</a>
        <a routerLink="/ordenes-canceladas" routerLinkActive="on">Órdenes canceladas</a>
      </nav>
    </header>
    <main><router-outlet /></main>
  `,
  styles: `
    .top { background: #1e3a8a; color: #fff; padding: 16px 32px 0; }
    h1 { margin: 0 0 12px; font-size: 24px; }
    nav { display: flex; gap: 4px; flex-wrap: wrap; }
    nav a { color: #bfdbfe; text-decoration: none; padding: 10px 16px; border-radius: 8px 8px 0 0; }
    nav a.on { background: #f1f4f9; color: #1e3a8a; font-weight: 600; }
    main { padding: 28px 16px; }
  `,
})
export class App {}
