import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { InventoryApiService } from '../../services/inventory-api.service';
import { InventoryStoreService } from '../../services/inventory-store.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-movement-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './movement-form.component.html',
  styleUrl: './movement-form.component.scss'
})
export class MovementFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private api = inject(InventoryApiService);
  private toastService = inject(ToastService);
  store = inject(InventoryStoreService);

  form!: FormGroup;
  submitting = false;

  ngOnInit(): void {
    this.form = this.fb.group({
      productId: [null, [Validators.required]],
      type: ['IN', [Validators.required]],
      quantity: [null, [Validators.required, Validators.min(1)]],
      reason: ['', [Validators.required, Validators.minLength(3)]]
    });

    this.store.loadProducts();
  }

  get productIdCtrl() { return this.form.get('productId')!; }
  get typeCtrl() { return this.form.get('type')!; }
  get quantityCtrl() { return this.form.get('quantity')!; }
  get reasonCtrl() { return this.form.get('reason')!; }

  onSubmit(): void {
    if (this.form.invalid || this.store.loading() || this.submitting) return;

    this.submitting = true;
    const { productId, type, quantity, reason } = this.form.value;

    this.api.registerMovement({
      productId: Number(productId),
      type,
      quantity: Number(quantity),
      reason
    }).subscribe({
      next: () => {
        this.toastService.show('Movimiento registrado exitosamente', 'success');
        this.form.reset({ type: 'IN' });
        this.submitting = false;
        this.store.loadProducts();
        this.store.loadAlerts();
      },
      error: () => {
        // Error already handled by error interceptor
        this.submitting = false;
      }
    });
  }
}
