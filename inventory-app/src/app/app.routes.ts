import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    path: 'dashboard',
    loadComponent: () =>
      import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },
  {
    path: 'products',
    loadComponent: () =>
      import('./features/product-list/product-list.component').then(m => m.ProductListComponent)
  },
  {
    path: 'alerts',
    loadComponent: () =>
      import('./features/alert-panel/alert-panel.component').then(m => m.AlertPanelComponent)
  },
  {
    path: 'movements/register',
    loadComponent: () =>
      import('./features/movement-form/movement-form.component').then(m => m.MovementFormComponent)
  },
  {
    path: '**',
    redirectTo: 'dashboard'
  }
];
