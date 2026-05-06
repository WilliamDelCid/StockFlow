import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';
import { InventoryStoreService } from './inventory-store.service';
import { InventoryApiService } from './inventory-api.service';
import { ToastService } from './toast.service';
import { Product, PageResponse } from '../models/product.model';
import { StockAlert } from '../models/alert.model';

const mockProduct: Product = {
  id: 1,
  sku: 'SKU-001',
  name: 'Test Product',
  category: 'Electronics',
  currentStock: 50,
  minStock: 10,
  unitPrice: 99.99
};

const mockPageResponse: PageResponse<Product> = {
  content: [mockProduct],
  totalElements: 1,
  totalPages: 1,
  size: 10,
  number: 0
};

describe('InventoryStoreService', () => {
  let service: InventoryStoreService;
  let apiSpy: jasmine.SpyObj<InventoryApiService>;
  let toastSpy: jasmine.SpyObj<ToastService>;

  beforeEach(() => {
    apiSpy = jasmine.createSpyObj('InventoryApiService', [
      'getProducts',
      'getAlerts',
      'registerMovement',
      'getMovementHistory'
    ]);
    toastSpy = jasmine.createSpyObj('ToastService', ['show', 'remove']);
    (toastSpy as any).toasts = { set: () => {}, update: () => {} };

    apiSpy.getProducts.and.returnValue(of(mockPageResponse));
    apiSpy.getAlerts.and.returnValue(of([]));

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        InventoryStoreService,
        { provide: InventoryApiService, useValue: apiSpy },
        { provide: ToastService, useValue: toastSpy }
      ]
    });

    service = TestBed.inject(InventoryStoreService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should load products and update signal', () => {
    service.loadProducts();
    expect(apiSpy.getProducts).toHaveBeenCalled();
    expect(service.products().length).toBe(1);
    expect(service.products()[0].name).toBe('Test Product');
    expect(service.loading()).toBeFalse();
  });

  it('should handle error on loadProducts', () => {
    apiSpy.getProducts.and.returnValue(throwError(() => new Error('API Error')));
    service.loadProducts();
    expect(service.error()).toBe('API Error');
    expect(service.loading()).toBeFalse();
  });

  it('should register movement and call loadProducts + loadAlerts', () => {
    const movementReq = { productId: 1, type: 'IN' as const, quantity: 10, reason: 'Test' };
    const mockMovement = { id: 1, ...movementReq, timestamp: '' };
    apiSpy.registerMovement.and.returnValue(of(mockMovement));

    service.registerMovement(movementReq);

    expect(apiSpy.registerMovement).toHaveBeenCalledWith(movementReq);
    expect(toastSpy.show).toHaveBeenCalledWith('Movimiento registrado exitosamente', 'success');
    expect(apiSpy.getProducts).toHaveBeenCalled();
    expect(apiSpy.getAlerts).toHaveBeenCalled();
  });
});
