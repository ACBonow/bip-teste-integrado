import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'beneficios', pathMatch: 'full' },
  {
    path: 'beneficios',
    loadComponent: () =>
      import('./features/beneficios/beneficio-list/beneficio-list').then(m => m.BeneficioList)
  },
  {
    path: 'beneficios/novo',
    loadComponent: () =>
      import('./features/beneficios/beneficio-form/beneficio-form').then(m => m.BeneficioForm)
  },
  {
    path: 'beneficios/editar/:id',
    loadComponent: () =>
      import('./features/beneficios/beneficio-form/beneficio-form').then(m => m.BeneficioForm)
  },
  {
    path: 'beneficios/transferencia',
    loadComponent: () =>
      import('./features/beneficios/beneficio-transfer/beneficio-transfer').then(m => m.BeneficioTransfer)
  }
];
