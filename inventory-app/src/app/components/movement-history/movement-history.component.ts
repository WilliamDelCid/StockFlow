import { Component, inject, signal, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { toObservable } from '@angular/core/rxjs-interop';
import { switchMap, of, Subscription } from 'rxjs';
import { InventoryStoreService } from '../../services/inventory-store.service';
import { InventoryApiService } from '../../services/inventory-api.service';
import { Movement } from '../../models/movement.model';

@Component({
  selector: 'app-movement-history',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './movement-history.component.html',
  styleUrl: './movement-history.component.scss'
})
export class MovementHistoryComponent implements OnDestroy {
  private store = inject(InventoryStoreService);
  private api = inject(InventoryApiService);

  movements = signal<Movement[]>([]);
  loading = signal<boolean>(false);
  error = signal<string | null>(null);

  selectedProduct = this.store.selectedProduct;

  // toObservable debe estar en el injection context (campo de clase o constructor)
  private sub: Subscription = toObservable(this.store.selectedProduct).pipe(
    switchMap(product => {
      if (!product) {
        this.movements.set([]);
        this.loading.set(false);
        return of([]);
      }
      this.loading.set(true);
      this.error.set(null);
      this.movements.set([]);
      return this.api.getMovementHistory(product.id);
    })
  ).subscribe({
    next: (data) => {
      this.movements.set(data);
      this.loading.set(false);
    },
    error: (err) => {
      this.error.set(err.message ?? 'Error al cargar historial');
      this.loading.set(false);
    }
  });

  ngOnDestroy(): void {
    this.sub.unsubscribe();
  }
}
