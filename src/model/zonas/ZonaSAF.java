package model.zonas;

import java.util.ArrayList;

import model.Terreno;
import model.SubZonaPlantio;
import model.plantas.Cultura;

/**
 * Representa a Zona de Sistema Agroflorestal / Pomar Multiestrato (Índice 1).
 * Gerencia a pré-seleção rigorosa de árvores, frutíferas e lavouras (validando clima,
 * tipo de solo e porte mínimo do terreno) e divide a área em talhões (SubZonaPlantio).
 */
public class ZonaSAF extends ZonaAgroecologica{
    ArrayList<Cultura> culturasPermitidasEmSAF = new ArrayList<>(); // Plantas aprovadas na Etapa 1.
    ArrayList<Cultura> culturasSelecionadaEmSAF = new ArrayList<>(); // Espécies escolhidas pelo produtor
    ArrayList<SubZonaPlantio> subZonasSAF = new ArrayList<>(); // Talhões agroflorestais criados
    
    /** Construtor da Zona de SAF inicializando título, explicação educativa e índice 1 no Terreno. */
    public ZonaSAF(Terreno terreno){
        super(
            terreno,
            "Sistema Agroflorestal",
            "• O que é: Um sistema que imita uma floresta natural, consorciando árvores frutíferas, madeireiras e adubadeiras com lavouras de ciclo curto e médio (como banana, mandioca, milho e feijão) organizadas em diferentes andares de altura e luz.\n" +
            "• Para que serve: Gerar produção contínua e diversificada ao longo de todo o ano (colheitas no curto, médio e longo prazo) e produzir biomassa (folhas e galhos de poda).\n" +
            "• Importância para o equilíbrio da propriedade: É o coração sustentável do terreno; cobre o solo contra o sol forte, retém a umidade da chuva, evita a erosão e regenera a fertilidade natural da terra sem depender de insumos químicos.",
            1
        );
    }

    /**
     * Filtra o catálogo do SAF validando clima, tipo de solo original do terreno,
     * área mínima exigida e bloqueio de árvores grandes em terrenos muito pequenos (<= 20 m²). */
    public ArrayList<Cultura> filtrarPreSelecao(){
        culturasPermitidasEmSAF.clear();

        for (Cultura cultura : Cultura.getCatalogoSAF()){
            if (cultura.isPassaNaPreSelecao(terreno.getClimaRegiao(), terreno.getTipoSolo(), super.getTamanhoZonaM2())){
                culturasPermitidasEmSAF.add(cultura);
            }
        }
        return culturasPermitidasEmSAF;
    }

    /** Adiciona uma espécie da lista permitida na seleção pessoal do produtor, validando o índice e impedindo duplicidades. */
    public  ArrayList<Cultura> filtragemPorUsuario(int indiceCulturaSelecionada){
        if (indiceCulturaSelecionada < 0 || indiceCulturaSelecionada >= culturasPermitidasEmSAF.size()) {
            return culturasSelecionadaEmSAF; // Índice inválido, retorna a lista sem alterações
        }

        if (culturasPermitidasEmSAF.contains(culturasPermitidasEmSAF.get(indiceCulturaSelecionada))){
            if (!culturasSelecionadaEmSAF.contains(culturasPermitidasEmSAF.get(indiceCulturaSelecionada))){
                culturasSelecionadaEmSAF.add(culturasPermitidasEmSAF.get(indiceCulturaSelecionada));
            } else{
                // Essa cultura está permidita, porem já foi adicionada as culturas selecionadas
            }
        } else{
            // Essa cultura não está permidita
        }
        return culturasSelecionadaEmSAF;
    }

    /**
     * Cria um novo talhão agroflorestal (SubZonaPlantio) para uma cultura selecionada,
     * validando área mínima da espécie e a trava máxima de 100% do SAF. */
	public ArrayList<SubZonaPlantio> adicionarSubZonaEmSAF(int indiceCulturaSelecionada, double percentualSubZona){
        if (indiceCulturaSelecionada < 0 || indiceCulturaSelecionada >= culturasSelecionadaEmSAF.size()) {
            return subZonasSAF; // Índice inválido, retorna a lista sem alterações
        }

        Cultura cultura = culturasSelecionadaEmSAF.get(indiceCulturaSelecionada);
        if (cultura.getAreaMinimaExigidaPorPlantaM2() <= ((percentualSubZona / 100) * super.getTamanhoZonaM2())){
            if (getPercentualTotalAlocadoSAF() + percentualSubZona <= 100){
                subZonasSAF.add(
                    new SubZonaPlantio(
                        cultura,
                        percentualSubZona,
                        super.getTamanhoZonaM2()
                    )
                );
            }
        }
        return subZonasSAF;
    }

    /**
     * Atualiza o percentual de um talhão existente no SAF, recalculando área e capacidade
     * de plantas sem ultrapassar os 100% da zona. */
    public void editarSubZonaSAF(int indiceCulturaSelecionada, double novoPercentualSubZona){
        if (indiceCulturaSelecionada >= 0 && indiceCulturaSelecionada < subZonasSAF.size()){
            if (novoPercentualSubZona >= 0 && novoPercentualSubZona <= 100){
                SubZonaPlantio subZonaAlvo = subZonasSAF.get(indiceCulturaSelecionada);
                if (getPercentualTotalAlocadoSAF() + novoPercentualSubZona - subZonaAlvo.getSubPercentualZonaPlantasCanteiro() <= 100){
                    subZonaAlvo.setAtualizarPercentual(novoPercentualSubZona, super.getTamanhoZonaM2());
                }
            }
        } else {
            // indice invalido
        }
    }

    /** Remove um talhão do SAF pelo índice, liberando seu percentual novamente. */
    public void removerSubZonaSAF(int indiceCulturaSelecionada){
        if (indiceCulturaSelecionada >= 0 && indiceCulturaSelecionada < subZonasSAF.size()){
            subZonasSAF.remove(indiceCulturaSelecionada);
        } else {
            // indice invalido
        }
    }
	
    /** Soma os percentuais de todos os talhões já alocados no SAF. */
    public double getPercentualTotalAlocadoSAF(){
        double percentualTotalAlocado = 0;

        for (SubZonaPlantio subZonaAlvo : subZonasSAF){
            percentualTotalAlocado += subZonaAlvo.getSubPercentualZonaPlantasCanteiro();
        }
        return percentualTotalAlocado;
    }

    /** Calcula o percentual real da área do SAF efetivamente ocupada pelas culturas principais. */
    public double getPercentualTotalOcupadoSAF(){
        double percentualTotalOcupado = 0;
        
        for (SubZonaPlantio subZonaAlvo : subZonasSAF){
            Cultura tamanhoPorPlanta = subZonaAlvo.getCulturaPrincipalCanteiro();
            percentualTotalOcupado += (tamanhoPorPlanta.getAreaMinimaExigidaPorPlantaM2() * subZonaAlvo.getQuantidadeAtualPlantasCanteiro());
        }
        return (percentualTotalOcupado / super.getTamanhoZonaM2()) * 100;
    }
    
    /** Verifica se exatamente 100% da área do SAF já foi dividida em talhões. */
    public boolean isZonaTotalmentePreenchida(){
        if (Math.abs(getPercentualTotalAlocadoSAF() - 100.0) < 0.01){
            return true;
        }
        return false; // Pode ser falso por ser menor que 100 ou por ser maior
    }
    
    // -------------------  GETTERS  -------------------
    public ArrayList<Cultura> getCulturasPermitidasEmSAF() { return culturasPermitidasEmSAF; }
    public ArrayList<Cultura> getCulturasSelecionadaEmSAF() { return culturasSelecionadaEmSAF; }
    public ArrayList<SubZonaPlantio> getSubZonasSAF() { return subZonasSAF; }
}
