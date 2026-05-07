import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ProductListComponent } from './product-list.component';
import { InventoryStoreService } from '../../services/inventory-store.service';
import { signal } from '@angular/core';
import { Product } from '../../models/product.model';

const mockProducts: Product[] = [
  { id: 1, sku: 'SKU-001', name: 'Product A', category: 'Electronics', currentStock: 50, minStock: 10, unitPrice: 99.99 },
  { id: 2, sku: 'SKU-002', name: 'Product B', category: 'Clothing', currentStock: 5, minStock: 10, unitPrice: 29.99 },
  { id: 3, sku: 'SKU-003', name: 'Product C', category: 'Electronics', currentStock: 0, minStock: 5, unitPrice: 149.99 }
];

describe('ProductListComponent', () => {
  let component: ProductListComponent;
  let fixture: ComponentFixture<ProductListComponent>;
  let storeSpy: jasmine.SpyObj<InventoryStoreService>;

  beforeEach(async () => {
    storeSpy = jasmine.createSpyObj('InventoryStoreService', [
      'loadProducts', 'selectProduct', 'setFilter', 'setPage'
    ], {
      loading: signal(false),
      error: signal(null),
      products: signal(mockProducts),
      selectedProduct: signal(null),
      alerts: signal([]),
      filters: signal({ category: '', page: 0 }),
      totalPages: signal(3),
      totalElements: signal(3)
    });

    await TestBed.configureTestingModule({
      imports: [ProductListComponent, HttpClientTestingModule],
      providers: [
        { provide: InventoryStoreService, useValue: storeSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProductListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should call loadProducts on init', () => {
    expect(storeSpy.loadProducts).toHaveBeenCalled();
  });

  it('should show OK badge for product with currentStock > minStock', () => {
    expect(component.getStockStatus(mockProducts[0])).toBe('ok');
    expect(component.getStockLabel(mockProducts[0])).toBe('OK');
  });

  it('should show BAJO badge for product with 0 < currentStock <= minStock', () => {
    expect(component.getStockStatus(mockProducts[1])).toBe('low');
    expect(component.getStockLabel(mockProducts[1])).toBe('BAJO');
  });
});
