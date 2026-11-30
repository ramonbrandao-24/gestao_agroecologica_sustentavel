package model.zonas;

import java.util.ArrayList;
import model.Terreno;
import model.plantas.Cultura;
import model.SubZonaPlantio;

/**
 * Representa a Zona de Horta Biointensiva e Medicinal (Índice 0).
 * Gerencia a pré-seleção climática de hortaliças/temperos, as culturas escolhidas
 * pelo produtor e a divisão da área em canteiros (SubZonaPlantio) com trava de 100%.
 */
public class ZonaHorta extends ZonaAgroecologica{
    ArrayList<Cultura> culturasPermitidasEmHorta = new ArrayList<>(); // Plantas aprovadas na Etapa 1.
    ArrayList<Cultura> culturasSelecionadaEmHorta = new ArrayList<>(); // Plantas escolhidas pelo produtor
    ArrayList<SubZonaPlantio> subZonasHorta = new ArrayList<>(); // Canteiros criados na Horta

    /** Construtor da Zona de Horta inicializando título, explicação educativa e índice 0 no Terreno. */
    public ZonaHorta(Terreno terreno){
        super(
            terreno,
            "Horta Biointensiva e Medicinal",
            "• O que é: Uma área de cultivo intensivo e diversificado em canteiros próximos à residência, dedicada a plantas de ciclo curto como verduras, temperos, ervas medicinais e PANCs (Plantas Alimentícias Não Convencionais).\n" +
            "• Para que serve: Produzir alimentos frescos de colheita rápida e semanal para o consumo direto da família ou venda imediata em feiras locais.\n" +
            "• Importância para o equilíbrio da propriedade: Aproveita ao máximo pequenos espaços e recebe o adubo orgânico e a água fértil gerados nas outras zonas, fechando o ciclo de nutrientes perto de casa.",
            0
        );
    }
    
    /**
     * Filtra o catálogo da Horta com base no clima da região e na área total destinada à zona.
     * Ignora o tipo de solo original, pois canteiros de horta recebem adubação orgânica intensiva. */
	public ArrayList<Cultura> filtrarPreSelecao(){
        culturasPermitidasEmHorta.clear();

        for (Cultura cultura : Cultura.getCatalogoHorta()){
            if (cultura.isPassaNaPreSelecao(terreno.getClimaRegiao(), super.getTamanhoZonaM2())){
                culturasPermitidasEmHorta.add(cultura);
            }
        }
        return culturasPermitidasEmHorta;
    }

    /** Adiciona uma cultura da lista permitida na seleção pessoal do produtor, validando o índice e impedindo duplicidades. */
    public  ArrayList<Cultura> filtragemPorUsuario(int indiceCulturaSelecionada){
        if (indiceCulturaSelecionada < 0 || indiceCulturaSelecionada >= culturasPermitidasEmHorta.size()) {
            return culturasSelecionadaEmHorta; // Índice inválido, retorna a lista sem alterações
        }

        if (culturasPermitidasEmHorta.contains(culturasPermitidasEmHorta.get(indiceCulturaSelecionada))){
            if (!culturasSelecionadaEmHorta.contains(culturasPermitidasEmHorta.get(indiceCulturaSelecionada))){
                culturasSelecionadaEmHorta.add(culturasPermitidasEmHorta.get(indiceCulturaSelecionada));
            } else{
                // Essa cultura está permidita, porem já foi adicionada as culturas selecionadas
            }
        } else{
            // Essa cultura não está permidita
        }
        return culturasSelecionadaEmHorta;
    }

    /**
     * Cria um novo canteiro (SubZonaPlantio) para uma cultura selecionada, validando
     * se o percentual atinge a área mínima da planta e se a soma total não passa de 100%. */
	public ArrayList<SubZonaPlantio> adicionarSubZonaEmHorta(int indiceCulturaSelecionada, double percentualSubZona){
        if (indiceCulturaSelecionada < 0 || indiceCulturaSelecionada >= culturasSelecionadaEmHorta.size()) {
            return subZonasHorta; // Índice inválido, retorna a lista sem alterações
        }
        
        Cultura cultura = culturasSelecionadaEmHorta.get(indiceCulturaSelecionada);
        if (cultura.getAreaMinimaExigidaPorPlantaM2() <= ((percentualSubZona / 100) * super.getTamanhoZonaM2())){
            if (getPercentualTotalAlocadoHorta() + percentualSubZona <= 100){
                subZonasHorta.add(
                    new SubZonaPlantio(
                        cultura,
                        percentualSubZona,
                        super.getTamanhoZonaM2()
                    )
                );
            }
        }
        return subZonasHorta;
    }

    /**
     * Atualiza o percentual de um canteiro já criado, recalculando sua área (m²) e lotação
     * de plantas sem ultrapassar os 100% da Horta. */
    public void editarSubZonaHorta(int indiceCulturaSelecionada, double novoPercentualSubZona){
        if (indiceCulturaSelecionada >= 0 && indiceCulturaSelecionada < subZonasHorta.size()){
            if (novoPercentualSubZona >= 0 && novoPercentualSubZona <= 100){
                SubZonaPlantio subZonaAlvo = subZonasHorta.get(indiceCulturaSelecionada);
                if (getPercentualTotalAlocadoHorta() + novoPercentualSubZona - subZonaAlvo.getSubPercentualZonaPlantasCanteiro() <= 100){
                    subZonaAlvo.setAtualizarPercentual(novoPercentualSubZona, super.getTamanhoZonaM2());
                }
            }
        } else {
            // indice invalido
        }
    }

    /** Remove um canteiro da Horta pelo índice, liberando seu percentual novamente. */
    public void removerSubZonaHorta(int indiceCulturaSelecionada){
        if (indiceCulturaSelecionada >= 0 && indiceCulturaSelecionada < subZonasHorta.size()){
            subZonasHorta.remove(indiceCulturaSelecionada);
        } else {
            // indice invalido
        }
    }
	
    /** Soma os percentuais de todos os canteiros já alocados na Horta. */
    public double getPercentualTotalAlocadoHorta(){
        double percentualTotalAlocado = 0;

        for (SubZonaPlantio subZonaAlvo : subZonasHorta){
            percentualTotalAlocado += subZonaAlvo.getSubPercentualZonaPlantasCanteiro();
        }
        return percentualTotalAlocado;
    }

    /** Calcula o percentual real da área da Horta efetivamente ocupada pelas plantas principais. */
    public double getPercentualTotalOcupadoHorta(){
        double percentualTotalOcupado = 0;
        
        for (SubZonaPlantio subZonaAlvo : subZonasHorta){
            Cultura tamanhoPorPlanta = subZonaAlvo.getCulturaPrincipalCanteiro();
            percentualTotalOcupado += (tamanhoPorPlanta.getAreaMinimaExigidaPorPlantaM2() * subZonaAlvo.getQuantidadeAtualPlantasCanteiro());
        }
        return (percentualTotalOcupado / super.getTamanhoZonaM2()) * 100;
    }
    
    /** Verifica se exatamente 100% da área da Horta já foi dividida em canteiros. */
    public boolean isZonaTotalmentePreenchida(){
        if (Math.abs(getPercentualTotalAlocadoHorta() - 100.0) < 0.01){
            return true;
        }
        return false; // Pode ser falso por ser menor que 100 ou por ser maior
    }

    // -------------------  GETTERS  -------------------
    public ArrayList<Cultura> getCulturasPermitidasEmHorta() { return culturasPermitidasEmHorta; }
    public ArrayList<Cultura> getCulturasSelecionadaEmHorta() { return culturasSelecionadaEmHorta; }
    public ArrayList<SubZonaPlantio> getSubZonasHorta() { return subZonasHorta; }
}