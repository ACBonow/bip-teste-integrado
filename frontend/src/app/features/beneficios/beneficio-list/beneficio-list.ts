import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { BeneficioService } from '../../../core/services/beneficio.service';
import { Beneficio } from '../../../core/models/beneficio.model';

@Component({
  selector: 'app-beneficio-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './beneficio-list.html',
  styleUrl: './beneficio-list.scss'
})
export class BeneficioList implements OnInit {
  beneficios: Beneficio[] = [];
  erro = '';

  constructor(private service: BeneficioService) {}

  ngOnInit(): void {
    this.carregar();
  }

  carregar(): void {
    this.service.getAll().subscribe({
      next: data => this.beneficios = data,
      error: () => this.erro = 'Erro ao carregar benefícios.'
    });
  }

  excluir(id: number): void {
    if (!confirm('Confirmar exclusão?')) return;
    this.service.delete(id).subscribe({
      next: () => this.carregar(),
      error: (e) => this.erro = e.message || 'Erro ao excluir.'
    });
  }
}
