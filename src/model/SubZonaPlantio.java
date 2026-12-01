package model;

import java.util.ArrayList;

import model.home.Alertavel;
import model.plantas.Cultura;

/**
 * Representa uma sub-zona produtiva (canteiro na Horta ou talhão no SAF).
 * Gerencia uma cultura principal e suas plantas companheiras nas entrelinhas,
 * aplicando regras de polinização, densidade de consórcio (LER) e proteção contra alelopatia.
 */
public class SubZonaPlantio implements Alertavel{
    private String nomeSubZonaPlantasCanteiro;
    private Cultura culturaPrincipalCanteiro;
    private double subPercentualZonaPlantasCanteiro;
    private double areaDestinadaZonaPlantasCanteiroM2;
    private int quantidadeMinimaPlantasCanteiro;
    private int quantidadeAtualPlantasCanteiro;
    private int quantidadeMaximaPlantasCanteiro;
    private double percentualReservaConsorcio = 50.0;

    // Listas de controle de consórcio nas entrelinhas
    ArrayList<Cultura> culturasPermitidasConsorcioCanteiro = new ArrayList<>();
    ArrayList<Cultura> culturasConsorciadasCanteiro = new ArrayList<>();
    ArrayList<Integer> quantidadesConsorciadas = new ArrayList<>();

    // -------------------  CONSTRUTOR  -------------------
    /**
     * Constrói uma nova sub-zona calculando primeiramente sua área real (m²) e,
     * em seguida, vinculando a cultura principal para que os limites mínimo e máximo
     * sejam calculados já sobre a área correta. */
    public SubZonaPlantio(Cultura culturaPrincipalCanteiro, double subPercentualZonaPlantasCanteiro, double tamanhoZonaPrincipalM2) {
        if (culturaPrincipalCanteiro == null) {
            throw new IllegalArgumentException("A cultura principal do canteiro não pode ser nula.");
        }
        this.subPercentualZonaPlantasCanteiro = subPercentualZonaPlantasCanteiro;
        this.areaDestinadaZonaPlantasCanteiroM2 = (subPercentualZonaPlantasCanteiro / 100.0) * tamanhoZonaPrincipalM2;
        setCulturaPrincipalCanteiro(culturaPrincipalCanteiro);
    }
    // Obs.: Vamos usar Numeric Stepper(JSpinner), então esse metodo vai ter sobrecarga

    // -------------------  CONSÓRCIO E ALELOPATIA  -------------------
    /**
     * Filtra e retorna as culturas companheiras compatíveis e com espaço disponível
     * nas entrelinhas, bloqueando plantas que tenham conflito (alelopatia) com a
     * cultura principal ou com qualquer companheira já adicionada anteriormente. */
    public ArrayList<Cultura> getOpcoesCompanheiras(ArrayList<Cultura> culturasPermitidasDaZona){
        culturasPermitidasConsorcioCanteiro.clear();

        /* FUNDAMENTAÇÃO CIENTÍFICA DO FATOR 0.50 (50% DE DENSIDADE NAS ENTRELINHAS):
        *  Baseado no índice LER (Land Equivalent Ratio / Índice de Uso Eficiente da Terra),
        *  formulado por R. W. Willey (1979) no estudo "Intercropping - Its Importance and Research Needs"
        *  (Field Crop Abstracts, v. 32, p. 1-10) e nas recomendações técnicas da EMBRAPA
        *  ("Consórcio milho-feijão" - Pereira Filho, Ramalho & Cruz).
        *
        *  Por que 50%? Em cultivos consorciados, as entrelinhas da cultura principal ocupam cerca de
        *  40% a 60% da área física. Utilizar até 50% da densidade de plantio das culturas companheiras
        *  nas entrelinhas evita competição severa por luz, água e nutrientes, mantendo a produtividade
        *  da cultura principal e elevando o rendimento total da área em 20% a 40% (LER > 1,2).
        */
        double areaTotalEntrelinhas = this.areaDestinadaZonaPlantasCanteiroM2 * 0.50;

        double areaOcupada = 0;
        for (int i = 0; i < culturasConsorciadasCanteiro.size(); i++) {
            areaOcupada += culturasConsorciadasCanteiro.get(i).getTamanhoMinimoPorPlantaM2() * quantidadesConsorciadas.get(i);
        }
        double areaLivre = areaTotalEntrelinhas - areaOcupada;

        for (int i = 0; i < culturaPrincipalCanteiro.getPlantasAmigas().size(); i++){
            String nomeAmiga = culturaPrincipalCanteiro.getPlantasAmigas().get(i);
            Cultura plantaAmiga = buscarCulturaPorNome(nomeAmiga, culturasPermitidasDaZona);

            if (plantaAmiga != null && !culturasConsorciadasCanteiro.contains(plantaAmiga)) {
                boolean conflitoComExistente = false;
                for (Cultura culturaSelecioda : culturasConsorciadasCanteiro) {
                    if (culturaSelecioda.temConflito(plantaAmiga)) {
                        conflitoComExistente = true;
                        break;
                    }
                }

                if (!conflitoComExistente && areaLivre >= plantaAmiga.getAreaMinimaExigidaPorPlantaM2()) {
                    culturasPermitidasConsorcioCanteiro.add(plantaAmiga);
                }
            }
        }
        return culturasPermitidasConsorcioCanteiro;
    }

    /**
     * Adiciona uma planta companheira escolhida pelo produtor na lista de consórcio
     * (iniciando com sua quantidade mínima) e atualiza em cascata as opções restantes. */
    public void adicionarConsorciadaCanteiro(int indiceConsociadaSelecionada, ArrayList<Cultura> culturasPermitidasDaZona){
        if (indiceConsociadaSelecionada < 0 || indiceConsociadaSelecionada >= culturasPermitidasConsorcioCanteiro.size()) {
            return;
        }
        Cultura selecionado = culturasPermitidasConsorcioCanteiro.get(indiceConsociadaSelecionada);
        int qtdMinima = selecionado.isAutofertil() ? 1 : 2;
        culturasConsorciadasCanteiro.add(selecionado);
        quantidadesConsorciadas.add(qtdMinima);

        // Atualiza a vitrine de opções recalculando a área livre e filtrando conflitos
        getOpcoesCompanheiras(culturasPermitidasDaZona);
    }

    /**
     * Busca um objeto Cultura pelo nome dentro de uma lista fornecida. */
    private Cultura buscarCulturaPorNome(String nome, ArrayList<Cultura> listaOndeEstaCultura) {
        for (Cultura cultura : listaOndeEstaCultura) {
            if (cultura.getNomePlanta().equalsIgnoreCase(nome)) {
                return cultura;
            }
        }
        return null;
    }
    
    /**
     * Remove uma planta consorciada e sua respectiva quantidade da entrelinha do canteiro. */
    public void removerConsorcio(int indice) {
        if (indice >= 0 && indice < culturasConsorciadasCanteiro.size()) {
            culturasConsorciadasCanteiro.remove(indice);
            quantidadesConsorciadas.remove(indice);
        }
    }

    // -------------------  GETTERS E SETTERS DE SUBZONAPLANTIO  -------------------

    // -------------------  NOME DA SUB-ZONA  -------------------
    /** Mostra o nome identificador do canteiro ou talhão. */
    public String getNomeSubZonaPlantasCanteiro() {
        return this.nomeSubZonaPlantasCanteiro;
    }

    public void setNomeSubZonaPlantasCanteiro(String nomeSubZonaPlantasCanteiro) {
        if (nomeSubZonaPlantasCanteiro != null && !nomeSubZonaPlantasCanteiro.isBlank()) {
            this.nomeSubZonaPlantasCanteiro = nomeSubZonaPlantasCanteiro.trim();
        }
    }

    // -------------------  CULTURA PRINCIPAL DO CANTEIRO  -------------------
    /** Mostra a cultura protagonista plantada nesta sub-zona. */
    public Cultura getCulturaPrincipalCanteiro() {
        return this.culturaPrincipalCanteiro;
    }

    /** Altera a cultura principal do canteiro e atualiza automaticamente o nome e os limites mínimos/máximos de plantas para a área atual. */
    public void setCulturaPrincipalCanteiro(Cultura novaCultura) {
        if (novaCultura != null) {
            this.culturaPrincipalCanteiro = novaCultura;
            this.nomeSubZonaPlantasCanteiro = "Canteiro de " + novaCultura.getNomePlanta();
            this.quantidadeMinimaPlantasCanteiro = this.culturaPrincipalCanteiro.isAutofertil() ? 1 : 2;
            setQuantidadeAtualPlantasCanteiro(this.quantidadeMinimaPlantasCanteiro);
            this.quantidadeMaximaPlantasCanteiro = culturaPrincipalCanteiro.calcularCapacidadeMaxima(this.areaDestinadaZonaPlantasCanteiroM2);
        }
    }
    
    
    // -------------------  PERCENTUAL ZONA PLANTAS  -------------------
    /** Mostra o percentual da zona mãe ocupado por este canteiro. */
    public double getSubPercentualZonaPlantasCanteiro() {
        return this.subPercentualZonaPlantasCanteiro;
    }
    
    /**
     * Recalcula a área real (m²) do canteiro e define os limites mínimo (1 se autofértil,
     * 2 se exigir polinização cruzada) e máximo de plantas da cultura principal. */
    public void setAtualizarPercentual(double novoPercentual, double tamanhoZonaPrincipalM2){
        this.subPercentualZonaPlantasCanteiro = novoPercentual;
        this.areaDestinadaZonaPlantasCanteiroM2 = (novoPercentual / 100.0) * tamanhoZonaPrincipalM2;
        this.quantidadeMinimaPlantasCanteiro = this.culturaPrincipalCanteiro.isAutofertil() ? 1 : 2;
        this.quantidadeMaximaPlantasCanteiro = culturaPrincipalCanteiro.calcularCapacidadeMaxima(this.areaDestinadaZonaPlantasCanteiroM2);
        this.quantidadeAtualPlantasCanteiro = this.quantidadeMinimaPlantasCanteiro;
    }
    
    // -------------------  ÁREA DESTINADA (M²)  -------------------
    /** Mostra a área real em metros quadrados (m²) destinada a este canteiro. */
    public double getAreaDestinadaZonaPlantasCanteiroM2() {
        return this.areaDestinadaZonaPlantasCanteiroM2;
    }
    
    // -------------------  QUANTIDADES MÍNIMA DE PLANTAS  -------------------
    /** Mostra a quantidade mínima de plantas exigida para polinização na sub-zona. */
    public int getQuantidadeMinimaPlantasCanteiro() {
        return this.quantidadeMinimaPlantasCanteiro;
    }
    
    // -------------------  QUANTIDADES ATUAL DE PLANTAS  -------------------
    /** Mostra a quantidade atual de mudas/pés da cultura principal no canteiro. */
    public int getQuantidadeAtualPlantasCanteiro() {
        return this.quantidadeAtualPlantasCanteiro;
    }
    
    /**
     * Atualiza a quantidade de mudas/pés da cultura principal, travando o valor
     * entre o mínimo biológico e a capacidade máxima suportada pela área. */
    public void setQuantidadeAtualPlantasCanteiro(int novaQuantidade){
        if (novaQuantidade < this.quantidadeMinimaPlantasCanteiro){
            this.quantidadeAtualPlantasCanteiro = quantidadeMinimaPlantasCanteiro;
        } else if(novaQuantidade > this.quantidadeMaximaPlantasCanteiro){
            this.quantidadeAtualPlantasCanteiro = quantidadeMaximaPlantasCanteiro;
        } else{
            this.quantidadeAtualPlantasCanteiro = novaQuantidade;
        }
    }
    
    // -------------------  QUANTIDADES MÁXIMA DE PLANTAS  -------------------
    /** Mostra a capacidade máxima de plantas principais suportada pela área do canteiro. */
    public int getQuantidadeMaximaPlantasCanteiro() {
        return this.quantidadeMaximaPlantasCanteiro;
    }

    public double getPercentualReservaConsorcio() { return percentualReservaConsorcio; }

    // -------------------  LISTAS DE CONSÓRCIO NAS ENTRELINHAS  -------------------
    /** Mostra a lista de culturas companheiras escolhidas para as entrelinhas. */
    public ArrayList<Cultura> getCulturasConsorciadasCanteiro() {
        return this.culturasConsorciadasCanteiro;
    }

    /** Mostra as quantidades respectivas de cada cultura consorciada nas entrelinhas. */
    public ArrayList<Integer> getQuantidadesConsorciadas() {
        return this.quantidadesConsorciadas;
    }

    @Override
    public boolean temAlertaAtivo() {
        return culturaPrincipalCanteiro != null
            && !culturaPrincipalCanteiro.getAvisoPrePlantio().isBlank();
    }

    @Override
    public String getMensagemAlerta() {
        if (!temAlertaAtivo()) return "";
        return "[" + nomeSubZonaPlantasCanteiro + "] " + culturaPrincipalCanteiro.getAvisoPrePlantio();
    }
}
