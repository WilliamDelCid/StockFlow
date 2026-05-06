import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController
} from '@angular/common/http/testing';
import { InventoryApiService } from './inventory-api.service';
import { Product, PageResponse } from '../models/product.model';
import { Movement, MovementRequest } from '../models/movement.model';

const BASE_URL = 'http://localhost:8080/api/v1';

describe('InventoryApiService', () => {
  let service: InventoryApiService;
  let httpMock: HttpTestingController;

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

  const mockMovement: Movement = {
    id: 1,
    productId: 1,
    type: 'IN',
    quantity: 20,
    reason: 'Restock',
    timestamp: '2026-05-06T10:00:00Z'
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [InventoryApiService]
    });
    service = TestBed.inject(InventoryApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getProducts', () => {
    it('should fetch products with pagination params', () => {
      service.getProducts(0, 10).subscribe(response => {
        expect(response.content.length).toBe(1);
        expect(response.content[0].name).toBe('Test Product');
      });

      const req = httpMock.expectOne(`${BASE_URL}/products?page=0&size=10`);
      expect(req.request.method).toBe('GET');
      req.flush(mockPageResponse);
    });
  });

  describe('registerMovement', () => {
    it('should post a movement request', () => {
      const request: MovementRequest = {
        productId: 1,
        type: 'IN',
        quantity: 20,
        reason: 'Restock'
      };

      service.registerMovement(request).subscribe(movement => {
        expect(movement.id).toBe(1);
        expect(movement.type).toBe('IN');
      });

      const req = httpMock.expectOne(`${BASE_URL}/movements`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(request);
      req.flush(mockMovement);
    });
  });
});
