import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { DashboardComponent } from './dashboard.component';
import { InventoryStoreService } from '../../services/inventory-store.service';
import { signal } from '@angular/core';

describe('DashboardComponent', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;
  let storeSpy: jasmine.SpyObj<InventoryStoreService>;

  beforeEach(async () => {
    storeSpy = jasmine.createSpyObj('InventoryStoreService', ['loadProducts', 'loadAlerts'], {
      loading: signal(false),
      error: signal(null),
      totalProducts: signal(5),
      totalAlertsCount: signal(3),
      criticalAlertsCount: signal(1),
      totalInventoryValue: signal(1000.00),
      products: signal([]),
      alerts: signal([]),
      selectedProduct: signal(null),
      filters: signal({ category: '', page: 0 })
    });

    await TestBed.configureTestingModule({
      imports: [DashboardComponent, HttpClientTestingModule],
      providers: [
        { provide: InventoryStoreService, useValue: storeSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display the page title', () => {
    const el: HTMLElement = fixture.nativeElement;
    const h1 = el.querySelector('h1');
    expect(h1?.textContent?.trim()).toContain('Dashboard');
  });

  it('should show KPI labels when not loading', () => {
    const el: HTMLElement = fixture.nativeElement;
    expect(el.textContent).toContain('Total Productos');
    expect(el.textContent).toContain('Alertas Activas');
    expect(el.textContent).toContain('Valor Total Inventario');
  });
});
