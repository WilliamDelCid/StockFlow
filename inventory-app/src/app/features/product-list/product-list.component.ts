import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InventoryStoreService } from '../../services/inventory-store.service';
import { MovementHistoryComponent } from '../../components/movement-history/movement-history.component';
import { Product } from '../../models/product.model';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [CommonModule, FormsModule, MovementHistoryComponent],
  templateUrl: './product-list.component.html',
  styleUrl: './product-list.component.scss'
})
export class ProductListComponent implements OnInit {
  store = inject(InventoryStoreService);
  categoryFilter = '';

  ngOnInit(): void {
    const savedFilters = this.store.filters();
    this.categoryFilter = savedFilters.category;
    this.store.loadProducts();
  }

  applyFilter(): void {
    this.store.setFilter(this.categoryFilter, 0);
  }

  selectProduct(product: Product): void {
    this.store.selectProduct(product);
  }

  getStockStatus(product: Product): 'ok' | 'low' | 'critical' {
    if (product.currentStock === 0) return 'critical';
    if (product.currentStock <= product.minStock) return 'low';
    return 'ok';
  }

  getStockLabel(product: Product): string {
    const status = this.getStockStatus(product);
    if (status === 'critical') return 'CRITICO';
    if (status === 'low') return 'BAJO';
    return 'OK';
  }

  prevPage(): void {
    const current = this.store.filters().page;
    if (current > 0) {
      this.store.setPage(current - 1);
    }
  }

  nextPage(): void {
    const current = this.store.filters().page;
    if (current < this.store.totalPages() - 1) {
      this.store.setPage(current + 1);
    }
  }

  get currentPage(): number {
    return this.store.filters().page;
  }

  get totalPages(): number {
    return this.store.totalPages();
  }
}
