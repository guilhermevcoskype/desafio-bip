import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { Beneficio } from '../../models/beneficio.model';
import { BeneficioService } from '../../services/beneficio.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-beneficio-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './beneficio-list.component.html',
  styleUrl: './beneficio-list.component.scss'
})
export class BeneficioListComponent implements OnInit {
  beneficios: Beneficio[] = [];
  beneficioOrigem?: Beneficio;
  beneficioDestinoId?: number;
  nomeDestinoEncontrado: string = '';
  valorTransferencia: number = 0;

  constructor(
    private beneficioService: BeneficioService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.carregarBeneficios();
  }

  carregarBeneficios(): void {
    // Chama o findByAtivoTrue() do seu EJB
    this.beneficioService.findAll().subscribe({
      next: (dados) => this.beneficios = dados,
      error: (err) => console.error('Erro ao carregar benefícios', err)
    });
  }

  irParaNovo(): void {
    this.router.navigate(['/beneficios/novo']);
  }

  editar(id: number): void {
    this.router.navigate(['/beneficios/editar', id]);
  }

  excluir(id: number): void {
    if (confirm('Deseja realmente excluir este benefício?')) {
      // Chama o deleteById(id) do seu EJB
      this.beneficioService.delete(id).subscribe({
        next: () => {
          alert('Benefício excluído com sucesso!');
          this.carregarBeneficios(); // Atualiza a lista
        },
        error: (err) => alert('Erro ao excluir benefício.')
      });
    }
  }

  formatarMoeda(valor: number): string {
    return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(valor);
  }

  // Abre o modal e limpa estados anteriores
  prepararTransferencia(beneficio: Beneficio) {
    this.beneficioOrigem = beneficio;
    this.beneficioDestinoId = undefined;
    this.nomeDestinoEncontrado = '';
    this.valorTransferencia = 0;
  }

  // Busca o nome do destino para dar segurança ao usuário
  validarDestino() {
    if (this.beneficioDestinoId) {
      this.beneficioService.findById(this.beneficioDestinoId).subscribe({
        next: (b) => this.nomeDestinoEncontrado = b.nome,
        error: () => {
          this.nomeDestinoEncontrado = '';
          alert('Atenção: ID de destino não encontrado ou inativo.');
        }
      });
    }
  }

  confirmarTransferencia() {
    if (!this.beneficioOrigem?.id || !this.beneficioDestinoId) return;

    this.beneficioService.transferir(
      this.beneficioOrigem.id, 
      this.beneficioDestinoId, 
      this.valorTransferencia
    ).subscribe({
      next: () => {
        alert('Transferência realizada com sucesso!');
        this.carregarBeneficios(); // Atualiza os saldos na tabela
        // Aqui você usaria o JS para fechar o modal: bootstrap.Modal.getInstance(...).hide();
      },
      error: (err) => console.error(err) // O alert amigável já vem do Service
    });
  }

  // Formata o valor de transferência como moeda enquanto digita
  onValorTransferenciaInput(event: any): void {
    let valor = event.target.value;
    
    // Remove tudo que não é número
    let apenasNumeros = valor.replace(/\D/g, '');
    
    // Se vazio, define como 0
    if (!apenasNumeros) {
      this.valorTransferencia = 0;
      event.target.value = '0,00';
      return;
    }
    
    // Converte para número (ex: "123" = 1.23)
    const numeroReal = parseInt(apenasNumeros) / 100;
    
    // Formata como moeda brasileira
    const formatado = new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(numeroReal);
    
    // Atualiza a propriedade com o número real
    this.valorTransferencia = numeroReal;
    
    // Atualiza o input com o formato visual (sem R$)
    event.target.value = formatado.replace('R$ ', '');
  }
}