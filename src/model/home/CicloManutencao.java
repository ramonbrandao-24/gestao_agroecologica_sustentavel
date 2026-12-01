package model.home;

import java.util.ArrayList;
import model.home.Alertavel;
import model.Terreno;
import model.animais.LoteAnimal;
import model.zonas.ZonaHorta;
import model.zonas.ZonaPiqueteAnimal;
import model.zonas.ZonaSAF;

/**
 * Representa um ciclo de manutenção periódica ou sugestão de reaproveitamento circular
 * da propriedade (solo, poda, rotação de culturas, equipamentos de irrigação e
 * integração entre criação animal e lavouras).
 */
public class CicloManutencao implements Alertavel {
    private String categoria;       // Ex: "Manejo de Solo", "Integração Circular", "Rotação e Poda"
    private String descricao;
    private String periodicidade;   // Ex: "Semanal", "Quinzenal", "A cada colheita"
    private boolean urgente;

    public CicloManutencao(String categoria, String descricao, String periodicidade, boolean urgente) {
        this.categoria = categoria;
        this.descricao = descricao;
        this.periodicidade = periodicidade;
        this.urgente = urgente;
    }

    /**
     * Analisa o Terreno, a Horta, o SAF e os Piquetes para gerar automaticamente
     * os ciclos de manutenção e as sugestões de reaproveitamento circular.
     */
    public static ArrayList<CicloManutencao> gerarCiclosDaPropriedade(
            Terreno terreno, ZonaHorta horta, ZonaSAF saf, ZonaPiqueteAnimal piquete) {

        ArrayList<CicloManutencao> ciclos = new ArrayList<>();
        if (terreno == null) return ciclos;

        // 1. REPOSIÇÃO DE NUTRIENTES E MANEJO DE SOLO (Ajustado ao tipo de solo)
        String solo = terreno.getTipoSolo();
        if (Terreno.ARENOSO.equals(solo)) {
            ciclos.add(new CicloManutencao(
                "Reposição de Nutrientes e Solo",
                "Solo Arenoso: repor cobertura morta (palhada/mulching) nos canteiros e parcelar a adubação orgânica curtida para evitar perda rápida de nutrientes.",
                "Quinzenal",
                true
            ));
        } else if (Terreno.ARGILOSO.equals(solo)) {
            ciclos.add(new CicloManutencao(
                "Reposição de Nutrientes e Solo",
                "Solo Argiloso: verificar drenagem dos canteiros e evitar pisoteio após chuvas ou irrigação intensa para prevenir compactação.",
                "Semanal",
                false
            ));
        } else if (Terreno.PEDREGOSO.equals(solo)) {
            ciclos.add(new CicloManutencao(
                "Reposição de Nutrientes e Solo",
                "Solo Pedregoso: manter canteiros elevados enriquecidos com composto orgânico estabilizado.",
                "Mensal",
                false
            ));
        } else {
            ciclos.add(new CicloManutencao(
                "Reposição de Nutrientes e Solo",
                "Solo Humífero: manter cobertura vegetal viva ou morta para preservar a matéria orgânica e a microbiota.",
                "Mensal",
                false
            ));
        }

        // 2. ROTAÇÃO DE CULTURAS NA HORTA
        if (horta != null && horta.getTamanhoZonaPercentual() > 0 && !horta.getSubZonasHorta().isEmpty()) {
            ciclos.add(new CicloManutencao(
                "Rotação de Culturas (Horta)",
                "Alternar famílias botânicas a cada novo ciclo de plantio nos canteiros (ex.: não plantar tomate após tomate/batata) para reduzir pragas e doenças de solo.",
                "A cada colheita",
                false
            ));
        }

        // 3. PODA DE CONDUÇÃO E BIOMASSA NO SAF
        if (saf != null && saf.getTamanhoZonaPercentual() > 0 && !saf.getSubZonasSAF().isEmpty()) {
            ciclos.add(new CicloManutencao(
                "Poda e Biomassa (SAF)",
                "Realizar poda seletiva de abertura de copa e picar galhos/folhas para cobrir as linhas de plantio (ciclagem direta de matéria orgânica).",
                "Mensal / Sazonal",
                false
            ));
        }

        // 4. LIMPEZA DE EQUIPAMENTOS DE IRRIGAÇÃO
        ciclos.add(new CicloManutencao(
            "Manutenção de Irrigação",
            "Limpar filtros de tela/disco e verificar se há gotejadores ou microaspersores entupidos nas linhas laterais.",
            "Semanal",
            true
        ));

        // 5. INTEGRAÇÃO CIRCULAR (PEIXES E GALINHAS / ANIMAIS)
        if (piquete != null && piquete.getTamanhoZonaPercentual() > 0) {
            for (LoteAnimal lote : piquete.getTamanhoSubLotesFinais()) {
                if (lote.getSubPercentualZona() > 0) {
                    String nomeEsp = lote.getEspecie().getNomeEspecie();

                    if (nomeEsp.equalsIgnoreCase("Peixe")) {
                        ciclos.add(new CicloManutencao(
                            "Integração Circular (Piscicultura)",
                            "Reaproveitar a água das trocas parciais dos tanques (rica em nitrogênio e fósforo) para fertirrigar o SAF ou raízes, observando segurança sanitária em folhosas cruas.",
                            "A cada troca parcial",
                            true
                        ));
                    } else if (nomeEsp.toLowerCase().contains("galinha")) {
                        ciclos.add(new CicloManutencao(
                            "Integração Circular (Avicultura)",
                            "Coletar o esterco das galinhas caipiras e direcionar para a leira de compostagem (aguardar curtimento antes de aplicar como adubo na Horta/SAF).",
                            "Semanal",
                            true
                        ));
                    } else {
                        ciclos.add(new CicloManutencao(
                            "Integração Circular (" + nomeEsp + ")",
                            "Direcionar esterco e restos de cama de " + nomeEsp + " para a Zona de Ciclagem de Nutrientes para produção de composto orgânico.",
                            "Quinzenal",
                            false
                        ));
                    }
                }
            }
        }

        return ciclos;
    }

    // -------------------  IMPLEMENTAÇÃO DA INTERFACE ALERTAVEL  -------------------

    @Override
    public boolean temAlertaAtivo() {
        return this.urgente;
    }

    @Override
    public String getMensagemAlerta() {
        return "[" + categoria + " | " + periodicidade + "] " + descricao;
    }

    // -------------------  GETTERS  -------------------
    public String getCategoria() { return categoria; }
    public String getDescricao() { return descricao; }
    public String getPeriodicidade() { return periodicidade; }
    public boolean isUrgente() { return urgente; }

    @Override
    public String toString() {
        return String.format("• [%s] (%s): %s", categoria, periodicidade, descricao);
    }
}

