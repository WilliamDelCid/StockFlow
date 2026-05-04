import { Injectable, signal, computed, effect, inject } from '@angular/core';
import { Product } from '../models/product.model';
import { StockAlert } from '../models/alert.model';
import { MovementRequest } from '../models/movement.model';
import { InventoryApiService } from './inventory-api.service';
import { ToastService } from './toast.service';

@Injectable({
  providedIn: 'root'
})
export class InventoryStoreService {
  private api = inject(InventoryApiService);
  private toastService = inject(ToastService);

  // Signals
  products = signal<Product[]>([]);
  alerts = signal<StockAlert[]>([]);
  selectedProduct = signal<Product | null>(null);
  loading = signal<boolean>(false);
  error = signal<string | null>(null);
  filters = signal<{ category: string; page: number }>({ category: '', page: 0 });

  // Pagination metadata
  totalElements = signal<number>(0);
  totalPages = signal<number>(0);
  pageSize = signal<number>(10);

  // Computed signals
  totalProducts = computed(() => this.totalElements());
  criticalAlertsCount = computed(() => this.alerts().filter(a => a.severity === 'CRITICAL').length);
  totalAlertsCount = computed(() => this.alerts().length);
  totalInventoryValue = computed(() =>
    this.products().reduce((sum, p) => sum + p.currentStock * p.unitPrice, 0)
  );

  constructor() {
    // Persist filters in localStorage
    const savedFilters = localStorage.getItem('inventory-filters');
    if (savedFilters) {
      try {
        this.filters.set(JSON.parse(savedFilters));
      } catch {
        // ignore parse errors
      }
    }

    effect(() => {
      const currentFilters = this.filters();
      localStorage.setItem('inventory-filters', JSON.stringify(currentFilters));
    });

    // Show toast when alerts change
    effect(() => {
      const currentAlerts = this.alerts();
      if (currentAlerts.length > 0) {
        const critical = currentAlerts.filter(a => a.severity === 'CRITICAL').length;
        if (critical > 0) {
          this.toastService.show(
            `Hay ${critical} producto(s) con stock CRITICO`,
            'error'
          );
        }
      }
    }, { allowSignalWrites: true });
  }

  loadProducts(): void {
    const { category, page } = this.filters();
    this.loading.set(true);
    this.error.set(null);

    this.api.getProducts(page, this.pageSize(), category || undefined).subscribe({
      next: (response) => {
        this.products.set(response.content);
        this.totalElements.set(response.totalElements);
        this.totalPages.set(response.totalPages);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message ?? 'Error al cargar productos');
        this.loading.set(false);
      }
    });
  }

  loadAlerts(): void {
    this.api.getAlerts().subscribe({
      next: (alerts) => {
        this.alerts.set(alerts);
      },
      error: (err) => {
        this.error.set(err.message ?? 'Error al cargar alertas');
      }
    });
  }

  selectProduct(product: Product | null): void {
    this.selectedProduct.set(product);
  }

  registerMovement(req: MovementRequest): void {
    this.loading.set(true);
    this.api.registerMovement(req).subscribe({
      next: () => {
        this.loading.set(false);
        this.toastService.show('Movimiento registrado exitosamente', 'success');
        this.loadProducts();
        this.loadAlerts();
      },
      error: (err) => {
        this.error.set(err.message ?? 'Error al registrar movimiento');
        this.loading.set(false);
      }
    });
  }

  setFilter(category: string, page: number = 0): void {
    this.filters.set({ category, page });
    this.loadProducts();
  }

  setPage(page: number): void {
    this.filters.update(f => ({ ...f, page }));
    this.loadProducts();
  }
}
