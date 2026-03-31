import { AbstractControl, FormBuilder, FormGroup, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { BeneficioService } from '../../../core/services/beneficio.service';
import { Beneficio } from '../../../core/models/beneficio.model';

function sameIdValidator(control: AbstractControl): ValidationErrors | null {
  const fromId = control.get('fromId')?.value;
  const toId = control.get('toId')?.value;
  return fromId && toId && fromId === toId ? { sameId: true } : null;
}

@Component({
  selector: 'app-beneficio-transfer',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './beneficio-transfer.html',
  styleUrl: './beneficio-transfer.scss'
})
export class BeneficioTransfer implements OnInit {
  beneficios: Beneficio[] = [];
  form: FormGroup;
  erro = '';
  sucesso = '';
  loadingBeneficios = false;
  transferindo = false;

  constructor(
    private fb: FormBuilder,
    private service: BeneficioService,
    private cdr: ChangeDetectorRef
  ) {
    this.form = this.fb.group({
      fromId: [null, Validators.required],
      toId: [null, Validators.required],
      amount: [null, [Validators.required, Validators.min(0.01)]]
    }, { validators: sameIdValidator });
  }

  ngOnInit(): void {
    this.carregarBeneficios();
  }

  carregarBeneficios(): void {
    this.loadingBeneficios = true;
    this.cdr.detectChanges();
    this.service.getAll().subscribe({
      next: data => {
        this.beneficios = data;
        this.loadingBeneficios = false;
        this.cdr.detectChanges();
      },
      error: (e) => {
        this.erro = e.message || 'Erro ao carregar benefícios.';
        this.loadingBeneficios = false;
        this.cdr.detectChanges();
      }
    });
  }

  transferir(): void {
    this.erro = '';
    this.sucesso = '';
    const { fromId, toId, amount } = this.form.value;
    this.transferindo = true;
    this.service.transfer(fromId, toId, amount).subscribe({
      next: () => {
        this.transferindo = false;
        this.sucesso = 'Transferência realizada com sucesso!';
        this.form.reset();
        this.cdr.detectChanges();
        this.carregarBeneficios();
        setTimeout(() => { this.sucesso = ''; this.cdr.detectChanges(); }, 4000);
      },
      error: (e) => {
        this.transferindo = false;
        this.erro = e.message || 'Erro na transferência.';
        this.cdr.detectChanges();
      }
    });
  }
}
