import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { InventoryStoreService } from '../../services/inventory-store.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent {
  store = inject(InventoryStoreService);
}
