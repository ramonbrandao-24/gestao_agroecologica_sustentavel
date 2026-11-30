package model;

/**
 * Representa o produtor rural/urbano responsável pela propriedade.
 * Centraliza os dados de identificação e o objetivo estratégico da produção,
 * que orienta a pré-divisão das zonas e as recomendações de culturas.
 */
public class Produtor {
    private String nomeCompleto;
    private String documentoProprietario;
    private String objetivoTerreno;

    // Constantes de classe para garantir padronização dos objetivos produtivos
    public static final String CONSUMO_FAMILIAR = "Consumo Familiar";
    public static final String VENDA_REGULAR = "Venda Regular";
    public static final String VENDA_ENTRESSAFRA = "Venda na Entressafra";

    // -------------------  CONSTRUTOR  -------------------
    /** Constrói um novo Produtor aplicando as validações dos setters desde a criação. */
    public Produtor(String nomeCompleto, String documentoProprietario, String objetivoTerreno){
        setNomeCompleto(nomeCompleto);
        setDocumentoProprietario(documentoProprietario);
        setObjetivoTerrenoValido(objetivoTerreno);
    }

    // -------------------  MÉTODOS DE ACESSO E VALIDAÇÃO  -------------------

    // -------------------  NOME DO PRODUTOR  -------------------
    /** Retorna o nome completo do produtor. */
    public String getNomeCompleto(){
        return this.nomeCompleto;
    }
    
    /** Define o nome completo, bloqueando textos nulos ou compostos apenas por espaços. */
    public void setNomeCompleto(String nomeCompleto){
        if (nomeCompleto != null && !nomeCompleto.isBlank()){
            this.nomeCompleto = nomeCompleto;
        }
    }
    
    // -------------------  DOCUMENTO  -------------------
    /** Retorna o CPF ou CNPJ do proprietário. */
    public String getDocumentoProprietario(){
        return this.documentoProprietario;
    }
    
    /** Define o documento de identificação, impedindo cadastro vazio. */
    public void setDocumentoProprietario(String documentoProprietario){
        if(documentoProprietario != null && !documentoProprietario.isBlank()){
            this.documentoProprietario = documentoProprietario;
        }
    }

    // -------------------  OBJETIVO DO PRODUTOR PARA O TERRENO  -------------------
    /** Retorna o objetivo principal definido para a propriedade. */
    public String getObjetivoTerreno(){
        return this.objetivoTerreno;
    }

    /**
     * Valida e atribui o objetivo da produção aceitando apenas as constantes predefinidas,
     * pois esse dado influencia o cálculo de distribuição das zonas e sugestões de manejo. */
    public void setObjetivoTerrenoValido(String objetivoTerreno){
        if(objetivoTerreno != null && !objetivoTerreno.isBlank()){
            if (CONSUMO_FAMILIAR.equals(objetivoTerreno) || VENDA_REGULAR.equals(objetivoTerreno) || VENDA_ENTRESSAFRA.equals(objetivoTerreno)){
                this.objetivoTerreno = objetivoTerreno;
            }
        }
    }
}

