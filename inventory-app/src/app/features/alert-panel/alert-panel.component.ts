import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { InventoryStoreService } from '../../services/inventory-store.service';

@Component({
  selector: 'app-alert-panel',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './alert-panel.component.html',
  styleUrl: './alert-panel.component.scss'
})
export class AlertPanelComponent implements OnInit {
  store = inject(InventoryStoreService);

  ngOnInit(): void {
    this.store.loadAlerts();
  }

  get maxBarValue(): number {
    const alerts = this.store.alerts();
    if (alerts.length === 0) return 1;
    return Math.max(...alerts.map(a => Math.max(a.currentStock, a.minStock)));
  }

  barWidth(value: number): number {
    const max = this.maxBarValue;
    return max > 0 ? (value / max) * 100 : 0;
  }
}
