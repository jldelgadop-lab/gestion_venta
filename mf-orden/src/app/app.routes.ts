import { Routes } from '@angular/router';
import { CrearClienteComponent } from './pages/crear-cliente';
import { CrearArticuloComponent } from './pages/crear-articulo';
import { CrearOrdenComponent } from './pages/crear-orden';
import { ConsultaOrdenesComponent } from './pages/consulta-ordenes';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'crear-cliente' },
  { path: 'crear-cliente', component: CrearClienteComponent },
  { path: 'crear-articulo', component: CrearArticuloComponent },
  { path: 'crear-orden', component: CrearOrdenComponent },
  { path: 'ordenes', component: ConsultaOrdenesComponent, data: { modo: 'creacion' } },
  { path: 'ordenes-canceladas', component: ConsultaOrdenesComponent, data: { modo: 'cancelacion' } },
  { path: '**', redirectTo: 'crear-cliente' },
];
