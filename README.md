# Sistema de Gestão Agroecológica e Sustentável

Aplicação desktop em **Java (Swing)** que orienta o produtor rural ou urbano do primeiro planejamento da propriedade até a rotina diária de manejo sustentável. O sistema adapta recomendações ao objetivo produtivo, ao porte do terreno e às condições edafoclimáticas (clima e solo), gerencia consórcios agroflorestais, criações éticas e emite cartilhas técnicas personalizadas.


## Sobre o Projeto

Desenvolvido como Trabalho Final da disciplina de **Programação Orientada a Objetos (POO)** da **Universidade Federal do Ceará (UFC) – Campus Quixadá** (2026), este software aplica os pilares da Orientação a Objetos (herança, classes abstratas, interfaces, polimorfismo, encapsulamento, sobrecarga e sobrescrita), interface gráfica com **Java Swing**, tratamento de exceções e persistência local em arquivos `.csv`.

Desde o primeiro acesso, o sistema diagnostica a área cadastrada, propõe a divisão proporcional em **5 Zonas Agroecológicas** (Horta Biointensiva, Sistema Agroflorestal – SAF, Piquetes Animais, Ciclagem de Nutrientes e Preservação) e atua como um consultor inteligente na montagem de canteiros consorciados — validando polinização, teto de entrelinhas e incompatibilidades por alelopatia — e na criação ética de animais e peixes com travas de espaço mínimo e lotação máxima. Ao concluir o planejamento, exporta uma **Cartilha Agroecológica Personalizada** e carrega diretamente o **Painel Principal** para o acompanhamento diário da propriedade.

---

## Funcionalidades

### Etapa 1: Primeiro Acesso e Planejamento Agroecológico

#### 1.1. Cadastro do Produtor e Diagnóstico da Propriedade (`TelaCadastro`)
* **Perfil e Objetivo:** Registro de nome completo, documento (CPF/CNPJ) e objetivo estratégico (*Consumo Familiar*, *Venda Regular* ou *Venda na Entressafra*).
* **Caracterização Edafoclimática:** Município/microrregião, área total em m², clima (*Equatorial*, *Semiárido*, *Tropical*, *Tropical de Altitude*, *Tropical Litorâneo* ou *Subtropical*) e tipo de solo (*Arenoso*, *Argiloso*, *Pedregoso* ou *Humífero*).
* **Classificação Automática:** Enquadra a propriedade em **7 faixas de porte** (*Jardim/Canteiro*, *Quintal*, *Quintal Amplo/Mini Chácara*, *Chácara*, *Sítio*, *Fazenda* ou *Grande Propriedade*) e calcula a sugestão inicial de zoneamento.

#### 1.2. Zoneamento Funcional e Explicação Educativa (`PlanejamentoEtapa1`)
* **5 Zonas Agroecológicas:** Apresenta explicação educativa (*O que é? Para que serve? Qual sua importância?*), percentual e área convertida em m² para:
  1. **Horta Biointensiva e Medicinal**
  2. **Sistema Agroflorestal (SAF / Pomar Multiestrato)**
  3. **Piquetes e Integração Animal**
  4. **Ciclagem de Nutrientes (Compostagem e Bioinsumos)**
  5. **Preservação e Biodiversidade (Mata Nativa e Meliponicultura)**
* **Flexibilidade Proporcional:** Permite ativar ou desativar zonas (de 1 a 5 ativas) com recálculo proporcional automático via regra de três simples para fechar 100%, além de edição manual validada.

#### 1.3. Criação Animal Multi-Espécie e Bem-Estar (`JanelaPiqueteAnimal`)
* **Bloqueio Preventivo por Área Mínima:** Oculta espécies cujo espaço mínimo ético supera a área destinada à zona animal.
* **Subdivisão por Espécie e Lotação Máxima:** Permite dividir o percentual da zona animal entre múltiplas espécies, validando espaço mínimo e capacidade máxima:
  * **Aves Pequenas / Codornas:** Mínimo de 4 m² (máx. 0,5 m²/ave).
  * **Peixes (Piscicultura):** Mínimo de 6 m² de lâmina d'água (máx. 0,25 m²/peixe, exigindo tanque escavado ou elevado).
  * **Galinhas Caipiras:** Mínimo de 15 m² (máx. 3 m²/ave).
  * **Suínos:** Mínimo de 40 m² (máx. 20 m²/animal).
  * **Caprinos / Ovinos:** Mínimo de 150 m² (máx. 60 m²/animal).
  * **Bovinos:** Mínimo de 1.000 m² (máx. 500 m²/animal).

#### 1.4. Cultivos, Consórcios e Alelopatia (`TelaHortaBiointensiva` e `TelaSAF`)
* **Pré-Seleção Edafoclimática e Polinização:** Filtra culturas pelo clima, porte do terreno e solo (obrigatório no SAF), dobrando a área mínima de espécies dependentes de polinização cruzada.
* **Sub-Zonas (Canteiros e Talhões) e Entrelinhas:** Divide Horta e SAF em sub-zonas até 100%, reserva 50% da área para entrelinhas e bloqueia bidirecionalmente plantas incompatíveis (alelopatia e pragas compartilhadas).

#### 1.5. Conclusão, Persistência e Cartilha Personalizada
* **Persistência Local (`PersistenciaCSV`):** Grava os dados do produtor, terreno, zonas, lotes animais e sub-zonas em arquivos `.csv` (UTF-8) na pasta `dados/`.
* **Cartilha Agroecológica (`GeradorCartilhaService`):** Gera e disponibiliza para download o plano técnico personalizado com diagnóstico, espaçamentos, consórcios, alertas de manejo e referências técnicas.


### Etapa 2: Painel Principal — Uso no Dia a Dia (`TelaHome`)

* **Aba 1 – Zoneamento, Manejo Circular e Manutenção (`CicloManutencao` implements `Alertavel`):**
  * **Resumo e Mapa das Zonas:** Exibe porte, clima, solo, áreas reais em m², canteiros da Horta, talhões do SAF e lotes animais ativos.
  * **Ciclos de Manutenção Automáticos:** Gera lembretes periódicos de reposição de cobertura morta/nutrientes conforme o tipo de solo, rotação por famílias botânicas na Horta, podas de biomassa no SAF e limpeza preventiva de filtros e emissores de irrigação.
  * **Integração Circular (Lavoura ↔ Criação Animal):** Sugere o reaproveitamento da água das trocas parciais da piscicultura (com alerta sanitário para folhosas cruas) e o direcionamento do esterco de galinhas e demais criações para curtimento na **Zona de Ciclagem de Nutrientes**.

## Estrutura do Projeto

```text
gestaoAgroecologica/
├── src/
│   ├── app/
│   │   ├── Exec.java                      # Ponto de entrada em modo console
│   │   └── ExecGUI.java                   # Ponto de entrada da Interface Gráfica (Swing)
│   ├── model/
│   │   ├── Alertavel.java                 # Interface para emissão de alertas prioritários
│   │   ├── Produtor.java                  # Dados e objetivo estratégico do produtor
│   │   ├── SubZonaPlantio.java            # Canteiros/talhões, espaçamento e consórcio seguro
│   │   ├── Terreno.java                   # Diagnóstico de porte, clima, solo e zonas
│   │   ├── animais/
│   │   │   ├── EspecieAnimal.java         # Superclasse abstrata das espécies animais
│   │   │   ├── AvesPequenas.java          # Especialização de codornas/aves pequenas
│   │   │   ├── Bovino.java                # Especialização de bovinos
│   │   │   ├── Caprino.java               # Especialização de caprinos/ovinos
│   │   │   ├── Galinha.java               # Especialização de galinhas caipiras
│   │   │   ├── Peixe.java                 # Especialização de piscicultura (tanques)
│   │   │   ├── Suino.java                 # Especialização de suínos
│   │   │   └── LoteAnimal.java            # Alocação de lotes e capacidade máxima
│   │   ├── home/
│   │   │   └── CicloManutencao.java       # Ciclos de manutenção e integração circular
│   │   ├── plantas/
│   │   │   └── Cultura.java               # Catálogo vegetal, espaçamento e alelopatia
│   │   └── zonas/
│   │       ├── ZonaAgroecologica.java     # Classe abstrata base das 5 zonas funcionais
│   │       ├── ZonaCiclagem.java          # Zona de Compostagem e Ciclagem de Nutrientes
│   │       ├── ZonaHorta.java             # Zona da Horta Biointensiva e Medicinal
│   │       ├── ZonaPiqueteAnimal.java     # Zona de Piquetes e Integração Animal
│   │       ├── ZonaPreservacao.java       # Zona de Preservação e Biodiversidade
│   │       └── ZonaSAF.java               # Zona do Sistema Agroflorestal
│   ├── persistence/
│   │   ├── GeradorCartilhaService.java    # Geração e exportação do Plano Agroecológico
│   │   └── PersistenciaCSV.java           # Leitura e gravação em arquivos .csv
│   └── view/
│       ├── TelaCadastro.java              # Tela de cadastro inicial (Etapa 1.1)
│       ├── TelaInfos.java                 # Tela de diagnóstico e porte do terreno
│       ├── PlanejamentoEtapa1.java        # Tela de zoneamento proporcional (Etapa 1.2)
│       ├── JanelaPiqueteAnimal.java       # Tela de seleção e lotação animal (Etapa 1.3)
│       ├── TelaHortaBiointensiva.java     # Tela de canteiros e consórcios da Horta (Etapa 1.4)
│       ├── TelaSAF.java                   # Tela de talhões e consórcios do SAF (Etapa 1.4)
│       └── TelaHome.java                  # Painel Principal do dia a dia (Etapa 2)
└── README.md
```


## Como Executar

1. Certifique-se de ter o **Java JDK 17+** instalado.
2. Para iniciar a **Interface Gráfica**, execute a classe `app.ExecGUI` (ou `app.Exec` para a versão em terminal).
3. No primeiro acesso, conclua o planejamento guiado da propriedade para gravar os arquivos na pasta `dados/` e exportar sua cartilha. Nos acessos seguintes, o sistema abrirá diretamente na `TelaHome`.


## Equipe de Desenvolvimento
* **Ramon Brandão** – [@ramonbrandao-24](https://github.com/ramonbrandao-24)
* **Paulo Gabriel** – [@paulogabrielsg](https://github.com/paulogabrielsg)