import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Beneficio } from '../../models/beneficio.model';
import { BeneficioService } from '../../services/beneficio.service';

@Component({
  selector: 'app-beneficio-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './beneficio-list.component.html',
  styleUrl: './beneficio-list.component.scss'
})
export class BeneficioListComponent implements OnInit {
  // Usando Signals - Abordagem moderna do Angular 20
  beneficios = signal<Beneficio[]>([]);
  beneficioOrigem = signal<Beneficio | undefined>(undefined);
  beneficioDestinoId = signal<number | undefined>(undefined);
  nomeDestinoEncontrado = signal<string>('');
  valorTransferencia = signal<number>(0);
  inputValorDisplay = signal<string>('0,00');

  constructor(
    private beneficioService: BeneficioService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.carregarBeneficios();
  }

  carregarBeneficios(): void {
    this.beneficioService.findAll().subscribe({
      next: (dados) => this.beneficios.set(dados),
      error: (resp) => {
        console.error('Erro ao carregar benefício', resp.error);
        alert(resp.error.mensagem);
      }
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
        error: (resp) => {
        console.error('Erro ao excluir benefício', resp.error);
        alert(resp.error.mensagem) // O alert amigável já vem do Service
      }
      });
    }
  }

  formatarMoeda(valor: number): string {
    return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(valor);
  }

  // Abre o modal e limpa estados anteriores
  prepararTransferencia(beneficio: Beneficio) {
    this.beneficioOrigem.set(beneficio);
    this.beneficioDestinoId.set(undefined);
    this.nomeDestinoEncontrado.set('');
    this.valorTransferencia.set(0);
    this.inputValorDisplay.set('0,00');
  }

  // Busca o nome do destino para dar segurança ao usuário
  validarDestino() {
    if (this.beneficioDestinoId()) {
      this.beneficioService.findById(this.beneficioDestinoId()!).subscribe({
        next: (b) => this.nomeDestinoEncontrado.set(b.nome),
        error: (resp) => {
          this.nomeDestinoEncontrado.set('');
          console.error('Erro ao validar destino', resp.error);
          alert(resp.error.mensagem);
          this.resetarFormularioTransferencia();
        }
      });
    }
  }

  confirmarTransferencia() {
    const origem = this.beneficioOrigem();
    const destino = this.beneficioDestinoId();
    const valor = this.valorTransferencia();

    if (!origem?.id || !destino) {
      alert('Dados incompletos para realizar a transferência.');
      return;
    }

    this.beneficioService.transferir(origem.id, destino, valor).subscribe({
      next: () => {
        alert('Transferência realizada com sucesso!');
        this.carregarBeneficios();
        this.resetarFormularioTransferencia();
      },
      error: (resp) => {
        console.error('Erro ao transferir benefício', resp.error);
        alert(resp.error.mensagem);
        this.resetarFormularioTransferencia();
      }
    });
  }

  // Reseta os campos do formulário de transferência
  resetarFormularioTransferencia() {
    this.beneficioDestinoId.set(undefined);
    this.nomeDestinoEncontrado.set('');
    this.valorTransferencia.set(0);
    this.inputValorDisplay.set('0,00');
  }

  // Formata o valor de transferência como moeda enquanto digita
  onValorTransferenciaInput(event: Event): void {
    const target = event.target as HTMLInputElement;
    let valor = target.value;
    
    // Remove tudo que não é número
    const apenasNumeros = valor.replace(/\D/g, '');
    
    // Se vazio, define como 0
    if (!apenasNumeros) {
      this.valorTransferencia.set(0);
      this.inputValorDisplay.set('0,00');
      target.value = '0,00';
      return;
    }
    
    // Converte para número (ex: "123" = 1.23)
    const numeroReal = parseInt(apenasNumeros, 10) / 100;
    
    // Formata como moeda brasileira
    const formatado = new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(numeroReal);
    
    // Atualiza os signals com o número real
    this.valorTransferencia.set(numeroReal);
    this.inputValorDisplay.set(formatado.replace('R$ ', ''));
    
    // Atualiza o input com o formato visual (sem R$)
    target.value = formatado.replace('R$ ', '');
  }
}