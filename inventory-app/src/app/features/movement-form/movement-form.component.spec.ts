import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { MovementFormComponent } from './movement-form.component';
import { InventoryStoreService } from '../../services/inventory-store.service';
import { InventoryApiService } from '../../services/inventory-api.service';
import { ToastService } from '../../services/toast.service';
import { signal } from '@angular/core';
import { Product, PageResponse } from '../../models/product.model';
import { of } from 'rxjs';

const mockProducts: Product[] = [
  { id: 1, sku: 'SKU-001', name: 'Product A', category: 'Electronics', currentStock: 50, minStock: 10, unitPrice: 99.99 }
];

describe('MovementFormComponent', () => {
  let component: MovementFormComponent;
  let fixture: ComponentFixture<MovementFormComponent>;
  let storeSpy: jasmine.SpyObj<InventoryStoreService>;
  let apiSpy: jasmine.SpyObj<InventoryApiService>;
  let toastSpy: jasmine.SpyObj<ToastService>;

  beforeEach(async () => {
    storeSpy = jasmine.createSpyObj('InventoryStoreService', ['loadProducts', 'loadAlerts', 'registerMovement'], {
      loading: signal(false),
      error: signal(null),
      products: signal(mockProducts),
      selectedProduct: signal(null),
      alerts: signal([]),
      filters: signal({ category: '', page: 0 }),
      totalPages: signal(1),
      totalElements: signal(1)
    });

    apiSpy = jasmine.createSpyObj('InventoryApiService', [
      'getProducts', 'registerMovement', 'getAlerts', 'getMovementHistory'
    ]);
    apiSpy.getProducts.and.returnValue(of({
      content: mockProducts,
      totalElements: 1,
      totalPages: 1,
      size: 10,
      number: 0
    } as PageResponse<Product>));

    toastSpy = jasmine.createSpyObj('ToastService', ['show', 'remove']);
    (toastSpy as any).toasts = signal([]);

    await TestBed.configureTestingModule({
      imports: [MovementFormComponent, ReactiveFormsModule, HttpClientTestingModule],
      providers: [
        { provide: InventoryStoreService, useValue: storeSpy },
        { provide: InventoryApiService, useValue: apiSpy },
        { provide: ToastService, useValue: toastSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(MovementFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize form with default values', () => {
    expect(component.form).toBeTruthy();
    expect(component.typeCtrl.value).toBe('IN');
    expect(component.productIdCtrl.value).toBeNull();
    expect(component.quantityCtrl.value).toBeNull();
    expect(component.reasonCtrl.value).toBe('');
  });

  it('should be invalid when form is empty', () => {
    expect(component.form.invalid).toBeTrue();
  });

  it('should require quantity > 0', () => {
    component.quantityCtrl.setValue(0);
    component.quantityCtrl.markAsTouched();
    expect(component.quantityCtrl.errors?.['min']).toBeTruthy();
  });

  it('should be valid with all required fields filled correctly', () => {
    component.productIdCtrl.setValue(1);
    component.typeCtrl.setValue('IN');
    component.quantityCtrl.setValue(10);
    component.reasonCtrl.setValue('Restock from supplier');
    expect(component.form.valid).toBeTrue();
  });

  it('should not call registerMovement when form is invalid', () => {
    component.onSubmit();
    expect(apiSpy.registerMovement).not.toHaveBeenCalled();
  });
});
