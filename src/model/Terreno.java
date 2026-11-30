package model;

import java.util.ArrayList;
import model.zonas.ZonaAgroecologica;

/**
 * Representa a propriedade rural ou urbana cadastrada no sistema.
 * Centraliza as características edafoclimáticas (tamanho, clima e solo),
 * classifica automaticamente o porte agroecológico da área e gerencia a
 * distribuição percentual entre as 5 zonas funcionais (mantendo de 1 a 5 ativas).
 */
public class Terreno {
    private Produtor produtor;
    private String municipio;
    private double tamanhoTerreno;
    private String climaRegiao;

    // Constantes de classe para padronização dos climas brasileiros (alinhadas ao documento)
    public static final String EQUATORIAL = "Equatorial";
    public static final String SEMIARIDO = "Semiárido";
    public static final String TROPICAL = "Tropical";
    public static final String TROPICAL_ALTITUDE = "Tropical de Altitude";
    public static final String TROPICAL_LITORANEO = "Tropical Litorâneo";
    public static final String SUBTROPICAL = "Subtropical";

    private String tipoSolo;

    // Constantes de classe para padronização dos tipos de solo
    public static final String ARENOSO = "Arenoso";
    public static final String ARGILOSO = "Argiloso";
    public static final String PEDREGOSO = "Pedregoso";
    public static final String HUMIFERO = "Humífero";

    private ArrayList<String> informacoesPorteTerreno = new ArrayList<>();
    private ArrayList<Double> percentualZonas = new ArrayList<>();

    // -------------------  CONSTRUTORES (SOBRECARGA)  -------------------
    /** Construtor completo do terreno, validando área, clima e solo desde a criação. */
    public Terreno(Produtor produtor, String municipio, double tamanhoTerreno, String climaRegiao, String tipoSolo) {
        this.produtor = produtor;
        setMunicipio(municipio);
        setTamanhoTerreno(tamanhoTerreno);
        setClimaRegiao(climaRegiao);
        setTipoSolo(tipoSolo);
    }

    /** Sobrecarga de construtor para cadastros onde o município (opcional) não foi informado. */
    public Terreno(Produtor produtor, double tamanhoTerreno, String climaRegiao, String tipoSolo) {
        this(produtor, " ", tamanhoTerreno, climaRegiao, tipoSolo);
    }

    // -------------------  CLASSIFICAÇÃO E ZONEAMENTO BASE  -------------------
    /**
     * Classifica o porte da propriedade com base na área total (m²) e define a pré-divisão
     * ideal das 5 zonas agroecológicas (bloqueando SAF e animais em espaços muito reduzidos).*/
    public void definirPorteTerreno() {
        if (tamanhoTerreno <= 20) {
            adicionandoInformacoesPorteTerreno(
                "Jardim / Canteiro",
                "Microcultivo doméstico",
                "Ideal para cultivo vertical, vasos e canteiros biointensivos. Permite consorciar temperos, ervas medicinais, hortaliças de ciclo rápido (alface, cebolinha) e flores atrativas de polinizadores, aplicando compostagem doméstica."
            );
            adicionandoPercentualZonas(
                80,         // 1. Horta Biointensiva e Medicinal (80%)
                0,              // 2. Sistema Agroflorestal (0%)
                0,   // 3. Piquetes e Integração Animal (0%)
                15,        // 4. Ciclagem de Nutrientes (15%)
                5  // 5. Preservação e Biodiversidade (5%)
            );
        } else if (tamanhoTerreno <= 500) {
            adicionandoInformacoesPorteTerreno(
                "Quintal",
                "Subsistência doméstica",
                "Espaço excelente para aplicar estratificação agroflorestal em pequena escala: horta diversificada na sombra de frutíferas de pequeno/médio porte (acerola, limão, mamão, banana), além de composteira e criação restrita de pequenas aves (galinhas/codornas) em sistema de piquete."
            );
            adicionandoPercentualZonas(
                35,         // 1. Horta Biointensiva e Medicinal (35%)
                40,             // 2. Sistema Agroflorestal (40%)
                10,  // 3. Piquetes e Integração Animal (10%)
                10,        // 4. Ciclagem de Nutrientes (10%)
                5  // 5. Preservação e Biodiversidade (5%)
            );
        } else if (tamanhoTerreno <= 1000) {
            adicionandoInformacoesPorteTerreno(
                "Quintal Amplo / Minichácara",
                "Cultivo intensivo de pequena escala",
                "Área de transição ideal para Sistemas Agroflorestais (SAFs) completos, unindo hortaliças, roça de ciclo curto (mandioca, milho, feijão), pomar multiestrato e manejo integrado de pequenos animais (aves ou suínos em pequena escala) para ciclagem de nutrientes."
            );
            adicionandoPercentualZonas(
                25,          // 1. Horta Biointensiva e Medicinal (25%)
                45,              // 2. Sistema Agroflorestal (45%)
                15,   // 3. Piquetes e Integração Animal (15%)
                10,         // 4. Ciclagem de Nutrientes (10%)
                5   // 5. Preservação e Biodiversidade (5%)
            );
        } else if (tamanhoTerreno <= 20000) {
            adicionandoInformacoesPorteTerreno(
                "Chácara",
                "Pequena produção / Familiar",
                "Comporta agroflorestas comerciais de múltiplos estratos, horta comercial, meliponicultura (abelhas sem ferrão) e criação rotacionada de aves, suínos ou ovinos/caprinos, garantindo autossuficiência e excedente para feiras agroecológicas."
            );
            adicionandoPercentualZonas(
                15,          // 1. Horta Biointensiva e Medicinal (15%)
                45,              // 2. Sistema Agroflorestal (45%)
                20,   // 3. Piquetes e Integração Animal (20%)
                5,          // 4. Ciclagem de Nutrientes (5%)
                15  // 5. Preservação e Biodiversidade (15%)
            );
        } else if (tamanhoTerreno <= 200000) {
            adicionandoInformacoesPorteTerreno(
                "Sítio",
                "Pequeno porte / Agricultura familiar",
                "Voltado para consórcios agroflorestais de médio porte, roçados sustentáveis com adubação verde, fruticultura diversificada e sistemas silvipastoris (criação de animais integrada a árvores de sombra e forrageiras)."
            );
            adicionandoPercentualZonas(
                10,          // 1. Horta Biointensiva e Medicinal (10%)
                45,              // 2. Sistema Agroflorestal (45%)
                20,   // 3. Piquetes e Integração Animal (20%)
                5,          // 4. Ciclagem de Nutrientes (5%)
                20  // 5. Preservação e Biodiversidade (20%)
            );
        } else if (tamanhoTerreno <= 500000) {
            adicionandoInformacoesPorteTerreno(
                "Fazenda",
                "Médio a grande porte",
                "Área estratégica para Sistemas Agroflorestais mecanizáveis (renques de árvores intercalados com grãos ou pastagens), manejo holístico de rebanhos (pastoreio rotativo) e reserva legal produtiva."
            );
            adicionandoPercentualZonas(
                5,           // 1. Horta Biointensiva e Medicinal (5%)
                45,              // 2. Sistema Agroflorestal (45%)
                25,   // 3. Piquetes e Integração Animal (25%)
                5,          // 4. Ciclagem de Nutrientes (5%)
                20  // 5. Preservação e Biodiversidade (20%)
            );
        } else {
            adicionandoInformacoesPorteTerreno(
                "Latifúndio / Agroindústria",
                "Grande produção / Agronegócio",
                "Extensas áreas geridas sob sistemas de Integração Lavoura-Pecuária-Floresta (ILPF), corredores ecológicos, restauração florestal produtiva e produção sustentável em larga escala com foco em regeneração do solo."
            );
            adicionandoPercentualZonas(
                2,           // 1. Horta Biointensiva e Medicinal (2%)
                48,              // 2. Sistema Agroflorestal (48%)
                25,   // 3. Piquetes e Integração Animal (25%)
                5,          // 4. Ciclagem de Nutrientes (5%)
                20  // 5. Preservação e Biodiversidade (20%)
            );
        }
    }
    
    // -------------------  GETTERS E SETTERS VALIDADOS  -------------------

    // -------------------  PRODUTOR  -------------------
    /** Retorna o produtor proprietário do terreno. */
    public Produtor getProdutor() {
        return this.produtor;
    }

    // -------------------  MUNICIPIO  -------------------
    /** Retorna o município cadastrado. */
    public String getMunicipio(){
        return this.municipio;
    }
    
    /** Define o município; caso venha nulo ou em branco, atribui valor padrão. */
    public void setMunicipio(String municipio){
        if (municipio != null && !municipio.isBlank()){
            this.municipio = municipio.trim();
        } else {
            this.municipio = "Não informado";
        }
    }
    
    // -------------------  TAMANHO DO TERRENO  -------------------
    /** Retorna a área total do terreno em metros quadrados (m²). */
    public double getTamanhoTerreno(){
        return this.tamanhoTerreno;
    }
    
    /** Define o tamanho do terreno (> 0) e dispara automaticamente a classificação de porte. */
    public void setTamanhoTerreno(double tamanhoTerreno){
        if (tamanhoTerreno <= 0) {
            throw new IllegalArgumentException("O tamanho do terreno deve ser maior que zero (m²).");
        }
        this.tamanhoTerreno = tamanhoTerreno;
        definirPorteTerreno();
    }
    
    // -------------------  CLIMA DA REGIÃO  -------------------
    /** Retorna o clima da região. */
    public String getClimaRegiao(){
        return this.climaRegiao;
    }

    /** Valida e atribui o clima aceitando apenas as constantes oficiais da classe. */
    public void setClimaRegiao(String climaRegiao){
        if(climaRegiao != null && !climaRegiao.isBlank()){
            if (EQUATORIAL.equals(climaRegiao) || SEMIARIDO.equals(climaRegiao) || TROPICAL.equals(climaRegiao) ||
            TROPICAL_ALTITUDE.equals(climaRegiao) || TROPICAL_LITORANEO.equals(climaRegiao) || SUBTROPICAL.equals(climaRegiao)){
                this.climaRegiao = climaRegiao;
            }else {
                throw new IllegalArgumentException("Clima inválido selecionado: " + climaRegiao);
            }
        }
    }

    // -------------------  TIPO DE SOLO  -------------------
    /** Retorna o tipo de solo predominante. */
    public String getTipoSolo(){
        return this.tipoSolo;
    }

    /** Valida e atribui o tipo de solo aceitando apenas as constantes oficiais da classe. */
    public void setTipoSolo(String tipoSolo){
        if(tipoSolo != null && !tipoSolo.isBlank()){
            if (ARENOSO.equals(tipoSolo) || ARGILOSO.equals(tipoSolo) || PEDREGOSO.equals(tipoSolo) || HUMIFERO.equals(tipoSolo)){
                this.tipoSolo = tipoSolo;
            } else {
                throw new IllegalArgumentException("Tipo de solo inválido selecionado: " + tipoSolo);
            }
        }
    }
    
    // -------------------  INFORMAÇÕES DO PORTE DO TERRENO  -------------------
    /** Formata e exibe a denominação, o porte e a descrição agroecológica do terreno. */
    public String getInformacoesPorteTerreno(){
        if (informacoesPorteTerreno == null || informacoesPorteTerreno.isEmpty()){
            return "Nenhuma informação cadastrada.";
        }

        return  "Denominação: " + informacoesPorteTerreno.get(0) + "\n" +
                "Porte: " + informacoesPorteTerreno.get(1) + "\n" +
                "Descrição: " + informacoesPorteTerreno.get(2);
    }

    /** Limpa e preenche os dados descritivos do porte do terreno. */
    public void adicionandoInformacoesPorteTerreno( String denominacaoTerreno, String porteTerreno, String descricaoPorteTerreno){
        informacoesPorteTerreno.clear();
        informacoesPorteTerreno.add(denominacaoTerreno);
        informacoesPorteTerreno.add(porteTerreno);
        informacoesPorteTerreno.add(descricaoPorteTerreno);
    }
    
    // -------------------  PERCENTUAL DA ZONA  -------------------
    /** Retorna a lista numérica com os percentuais das 5 zonas para uso nos cálculos internos de área e redistribuição. */
    public ArrayList<Double> getListaPercentualZonas() {
        return this.percentualZonas;
    }

    /** Formata e exibe os percentuais e a área real (m²) de cada uma das 5 zonas. */
    public String getPercentualZonas(){
        if (percentualZonas  == null || percentualZonas.isEmpty()){
            return "Nenhuma informação cadastrada.";
        }

        return String.format(
            "1. Horta Biointensiva e Medicinal: %.1f%% (%.2f m²)\n" +
            "2. Sistema Agroflorestal: %.1f%% (%.2f m²)\n" +
            "3. Piquetes e Integração Animal: %.1f%% (%.2f m²)\n" +
            "4. Ciclagem de Nutrientes: %.1f%% (%.2f m²)\n" +
            "5. Preservação e Biodiversidade: %.1f%% (%.2f m²)",
            percentualZonas.get(0), ZonaAgroecologica.calcularAreaEmM2(percentualZonas.get(0), tamanhoTerreno),
            percentualZonas.get(1), ZonaAgroecologica.calcularAreaEmM2(percentualZonas.get(1), tamanhoTerreno),
            percentualZonas.get(2), ZonaAgroecologica.calcularAreaEmM2(percentualZonas.get(2), tamanhoTerreno),
            percentualZonas.get(3), ZonaAgroecologica.calcularAreaEmM2(percentualZonas.get(3), tamanhoTerreno),
            percentualZonas.get(4), ZonaAgroecologica.calcularAreaEmM2(percentualZonas.get(4), tamanhoTerreno)
        );
    }

    /**
     * Limpa a lista atual e registra os 5 percentuais base definidos pelo porte do terreno,
     * mantendo a ordem fixa: [0] Horta, [1] SAF, [2] Animais, [3] Ciclagem e [4] Preservação. */
    public void adicionandoPercentualZonas( double hortaBiointensiva, double agroflorestal, double piquetesIntegraçãoAnimal, double ciclagemNutrientes, double preservacao_Biodiversidade){
        percentualZonas.clear();
        percentualZonas.add(hortaBiointensiva);
        percentualZonas.add(agroflorestal);
        percentualZonas.add(piquetesIntegraçãoAnimal);
        percentualZonas.add(ciclagemNutrientes);
        percentualZonas.add(preservacao_Biodiversidade);
    }

    /** Conta quantas zonas possuem percentual maior que 0%. */
    public int contarZonasAtivas() {
        int ativas = 0;
        for (double p : percentualZonas) {
            if (p > 0.0) ativas++;
        }
        return ativas;
    }

    /**
     * Recalcula proporcionalmente os percentuais das zonas ativas (> 0%) via regra de três
     * simples sempre que o produtor desmarca alguma zona, garantindo que a soma feche em 100%. */
    public void redistribuirZonas(){
        double percentualInicial = percentualTotalAceito();
        if (percentualInicial <= 0) return;

        double somaArredondada = 0.0;
        int ultimoIndiceAtivo = -1;
        for (int i = 0; i < percentualZonas.size(); i++){
            if (percentualZonas.get(i) > 0.0){
                double novoPercentual = (percentualZonas.get(i) / percentualInicial) * 100.0;
                novoPercentual = Math.round(novoPercentual * 10.0) / 10.0;
                percentualZonas.set(i, novoPercentual);
                somaArredondada += novoPercentual;
                ultimoIndiceAtivo = i;
            }
        }

        // Corrige eventuais diferenças de arredondamento (ex: 99.9% ou 100.1%) para fechar 100.0%
        if (ultimoIndiceAtivo != -1 && somaArredondada != 100.0) {
            double diferenca = Math.round((100.0 - somaArredondada) * 10.0) / 10.0;
            double ajustado = Math.round((percentualZonas.get(ultimoIndiceAtivo) + diferenca) * 10.0) / 10.0;
            percentualZonas.set(ultimoIndiceAtivo, ajustado);
        }
    }

    /**
     * Soma os percentuais atualmente alocados nas 5 zonas para validar se o limite
     * de 100% do terreno foi respeitado ou se há área livre disponível. */
    public double percentualTotalAceito(){
        double percentualTotal = 0;
        for (int i = 0; i < percentualZonas.size(); i++){
            percentualTotal += percentualZonas.get(i);
        }
        return Math.round(percentualTotal * 10.0) / 10.0;
    }

    private int obterIndiceZona(String nomeZona) {
        switch (nomeZona) {
            case "Horta Biointensiva e Medicinal": return 0;
            case "Sistema Agroflorestal": return 1;
            case "Piquetes e Integração Animal": return 2;
            case "Ciclagem de Nutrientes": return 3;
            case "Preservação e Biodiversidade": return 4;
            default: return -1;
        }
    }

    /**
     * Desativa uma zona escolhida pelo produtor (zerando seu percentual) para posterior
     * redistribuição. Trata IndexOutOfBoundsException caso o porte ainda não tenha sido definido. */
    public void editarZona(String nomeZona){
        if (nomeZona == null) return;
        int indice = obterIndiceZona(nomeZona);
        if (indice == -1) return;

        try {
            if (percentualZonas.get(indice) > 0.0 && contarZonasAtivas() <= 1) {
                throw new IllegalStateException("Pelo menos 1 zona agroecológica deve permanecer ativa na propriedade.");
            }
            percentualZonas.set(indice, 0.0);
        } catch (IndexOutOfBoundsException iobe) {
            System.out.println("Erro: Os percentuais da zona ainda não foram definidos.");
        }
    }

    /**
     * Sobrecarga: permite ao produtor ajustar manualmente o percentual de uma zona específica,
     * bloqueando valores negativos para manter a integridade do zoneamento. */
    public void editarZona(String nomeZona, double novoPercentual){
        if (nomeZona == null || novoPercentual < 0 || novoPercentual > 100) return;
        int indice = obterIndiceZona(nomeZona);

        if (indice != -1) {
            percentualZonas.set(indice, novoPercentual);
        }
    }
}