import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BeneficioService } from './services/beneficio.service';
import { Beneficio, TransferenciaDTO } from './models/beneficio.model';

/**
 * Componente principal da aplicação
 * Gerencia a listagem, criação, edição e transferência de benefícios
 */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  title = 'Sistema de Benefícios';
  beneficios: Beneficio[] = [];
  beneficioSelecionado: Beneficio | null = null;
  novoBeneficio: Beneficio = { nome: '', descricao: '', valor: 0, ativo: true };
  
  // Para transferência
  transferencia: TransferenciaDTO = { origemId: 0, destinoId: 0, valor: 0 };
  mensagem: string = '';
  erro: string = '';

  constructor(private beneficioService: BeneficioService) {}

  ngOnInit(): void {
    this.carregarBeneficios();
  }

  /**
   * Carrega lista de benefícios
   */
  carregarBeneficios(): void {
    this.beneficioService.listarTodos().subscribe({
      next: (data) => {
        this.beneficios = data;
        this.limparMensagens();
      },
      error: (err) => {      
        this.erro = 'Erro ao carregar benefícios: ' + err.error;
      }
    });
  }

  /**
   * Cria novo benefício
   */
  criarBeneficio(): void {
    this.beneficioService.criar(this.novoBeneficio).subscribe({
      next: () => {
        this.mensagem = 'Benefício criado com sucesso!';
        this.novoBeneficio = { nome: '', descricao: '', valor: 0, ativo: true };
        this.carregarBeneficios();
      },
      error: (err) => {
        console.log(err)
        this.erro = 'Erro ao criar benefício: ' + err.error;
      }
    });
  }

  /**
   * Seleciona benefício para edição
   */
  selecionarBeneficio(beneficio: Beneficio): void {
    this.beneficioSelecionado = { ...beneficio };
  }

  /**
   * Atualiza benefício
   */
  atualizarBeneficio(): void {
    if (this.beneficioSelecionado && this.beneficioSelecionado.id) {
      this.beneficioService.atualizar(this.beneficioSelecionado.id, this.beneficioSelecionado).subscribe({
        next: () => {
          this.mensagem = 'Benefício atualizado com sucesso!';
          this.beneficioSelecionado = null;
          this.carregarBeneficios();
        },
        error: (err) => {
          this.erro = 'Erro ao atualizar benefício: ' + err.error;
        }
      });
    }
  }

  /**
   * Deleta benefício
   */
  deletarBeneficio(id: number | undefined): void {
    if (id && confirm('Deseja realmente excluir este benefício?')) {
      this.beneficioService.deletar(id).subscribe({
        next: () => {
          this.mensagem = 'Benefício excluído com sucesso!';
          this.carregarBeneficios();
        },
        error: (err) => {
          this.erro = 'Erro ao excluir benefício: ' + err.message;
        }
      });
    }
  }

  /**
   * Realiza transferência
   */
  realizarTransferencia(): void {
    this.beneficioService.transferir(this.transferencia).subscribe({
      next: (resposta) => {
        this.mensagem = resposta;
        this.transferencia = { origemId: 0, destinoId: 0, valor: 0 };
        this.carregarBeneficios();
      },
      error: (err) => {
        this.erro = 'Erro na transferência: ' + (err.error || err.message);
      }
    });
  }

  /**
   * Cancela edição
   */
  cancelarEdicao(): void {
    this.beneficioSelecionado = null;
  }

  /**
   * Limpa mensagens
   */
  limparMensagens(): void {
    this.mensagem = '';
    this.erro = '';
  }
}
