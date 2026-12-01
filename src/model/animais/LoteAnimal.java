package model.animais;

import model.home.Alertavel;

public class LoteAnimal implements Alertavel {
    private EspecieAnimal especie;
    private double subPercentualZona;
    private double areaDestinadaM2;
    private int capacidadeMaxima;
    private int quantidadeAtual;

    // -------------------  CONSTRUTORES  -------------------
    public LoteAnimal(EspecieAnimal especie, double subPercentualZona, double areaZonaTotalM2){
        this.especie = especie;
        setAtualizarPercentual(subPercentualZona, areaZonaTotalM2);
    }

    // -------------------  MÉTODOS DE LOTE  -------------------
    // Adiciona ou remove animais respeitando o mínimo de 0 e a trava ética de capacidade máxima
    public void alterarQuantidade(int quantidade){
        int novaQtd = this.quantidadeAtual + quantidade;
        if (novaQtd < 0){
            this.quantidadeAtual = 0;
        } else{
            if (novaQtd > getCapacidadeMaxima()){
                System.out.println("Ação Proibida: Capacidade Máxima Excedida! Máximo permitido: " + this.capacidadeMaxima);
            } else {
                this.quantidadeAtual = novaQtd;
            }
        }
    }

    // Valida se a área destinada a este lote atinge o espaço mínimo exigido pela espécie
    public boolean isEspacoSuficiente() {
        return this.areaDestinadaM2 >= this.especie.getAreaMinimaM2();
    }

    // Valida previamente se um percentual atingirá o espaço mínimo antes de criar o lote definitivo
    public static boolean isEspacoSuficiente(EspecieAnimal especie, double subPercentualZona, double areaZonaTotalM2) {
        return (areaZonaTotalM2 * (subPercentualZona / 100.0)) >= especie.getAreaMinimaM2();
    }

    // -------------------  ESPÉCIE ANIMAL  -------------------
    // Retorna o objeto da espécie vinculada a este lote
    public EspecieAnimal getEspecie() {
        return this.especie;
    }
    
    // -------------------  SUB-PERCENTUAL DA ZONA  -------------------
    // Retorna o percentual da Zona de Piquetes destinado a esta espécie
    public double getSubPercentualZona(){
        return this.subPercentualZona;
    }

    public void setAtualizarPercentual(double novoSubPercentual, double areaZonaTotalM2){
        if (novoSubPercentual >= 0 && novoSubPercentual <= 100 && areaZonaTotalM2 > 0) {
            this.subPercentualZona = novoSubPercentual;
            this.areaDestinadaM2 = areaZonaTotalM2 * (novoSubPercentual / 100.0);
            this.capacidadeMaxima = this.especie.calcularCapacidadeMaxima(this.areaDestinadaM2);
            if (this.quantidadeAtual > this.capacidadeMaxima) {
                this.quantidadeAtual = this.capacidadeMaxima;
            }
        }
    }

    // -------------------  ÁREA DESTINADA EM M²  -------------------
    // Retorna a área real em metros quadrados calculada para este lote
    public double getAreaDestinadaM2(){
        return this.areaDestinadaM2;
    }

    // -------------------  CAPACIDADE MÁXIMA DE ANIMAIS  -------------------
    // Retorna a lotação máxima de animais suportada na área deste lote
    public int getCapacidadeMaxima(){
        return this.capacidadeMaxima;
    }

    // -------------------  QUANTIDADE ATUAL DE ANIMAIS  -------------------
    // Retorna a quantidade atual de animais cadastrados neste lote
    public int getQuantidadeAtual(){
        return this.quantidadeAtual;
    }

    @Override
    public boolean temAlertaAtivo() {
        return subPercentualZona > 0 && especie != null && especie.isExigeTanque();
    }

    @Override
    public String getMensagemAlerta() {
        if (!temAlertaAtivo()) return "";
        return "[Piscicultura - " + especie.getNomeEspecie() + "] Verificar oxigenação e qualidade da água do tanque.";
    }
}
