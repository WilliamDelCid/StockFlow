import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Product, PageResponse } from '../models/product.model';
import { Movement, MovementRequest } from '../models/movement.model';
import { StockAlert } from '../models/alert.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class InventoryApiService {
  private http = inject(HttpClient);
  private baseUrl = environment.apiUrl;

  getProducts(page: number, size: number, category?: string): Observable<PageResponse<Product>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    if (category) {
      params = params.set('category', category);
    }
    return this.http.get<PageResponse<Product>>(`${this.baseUrl}/products`, { params });
  }

  getProduct(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.baseUrl}/products/${id}`);
  }

  getAlerts(): Observable<StockAlert[]> {
    return this.http.get<StockAlert[]>(`${this.baseUrl}/alerts`);
  }

  registerMovement(req: MovementRequest): Observable<Movement> {
    return this.http.post<Movement>(`${this.baseUrl}/movements`, req);
  }

  getMovementHistory(productId: number): Observable<Movement[]> {
    return this.http.get<Movement[]>(`${this.baseUrl}/movements/${productId}/history`);
  }
}
