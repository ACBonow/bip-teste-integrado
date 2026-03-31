import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { BeneficioService } from '../../../core/services/beneficio.service';

@Component({
  selector: 'app-beneficio-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './beneficio-form.html',
  styleUrl: './beneficio-form.scss'
})
export class BeneficioForm implements OnInit {
  form: FormGroup;
  editando = false;
  erro = '';
  private beneficioId: number | null = null;

  constructor(
    private fb: FormBuilder,
    private service: BeneficioService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.form = this.fb.group({
      nome: ['', [Validators.required, Validators.maxLength(100)]],
      descricao: ['', Validators.maxLength(255)],
      valor: [null, [Validators.required, Validators.min(0)]],
      ativo: [true]
    });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.beneficioId = +id;
      this.editando = true;
      this.service.getById(this.beneficioId).subscribe({
        next: b => this.form.patchValue(b),
        error: () => this.erro = 'Benefício não encontrado.'
      });
    }
  }

  salvar(): void {
    this.erro = '';
    if (this.editando && this.beneficioId) {
      this.service.update(this.beneficioId, this.form.value).subscribe({
        next: () => this.router.navigate(['/beneficios']),
        error: (e) => this.erro = e.message || 'Erro ao atualizar.'
      });
    } else {
      this.service.create(this.form.value).subscribe({
        next: () => this.router.navigate(['/beneficios']),
        error: (e) => this.erro = e.message || 'Erro ao criar.'
      });
    }
  }
}
