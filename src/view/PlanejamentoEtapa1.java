package view;

import model.Terreno;
import model.zonas.ZonaHorta;
import model.zonas.ZonaPiqueteAnimal;
import model.zonas.ZonaSAF;

/**
 * Guarda o planejamento da Etapa 1 enquanto o produtor passa de uma janela para a outra.
 * Cada janela preenche a sua zona e repassa este objeto para a próxima.
 */
public class PlanejamentoEtapa1 {
    private final Terreno terreno;
    private ZonaHorta horta;
    private ZonaSAF saf;
    private ZonaPiqueteAnimal piquete;

    public PlanejamentoEtapa1(Terreno terreno) {
        this.terreno = terreno;
    }

    public Terreno getTerreno() { return terreno; }

    public ZonaHorta getHorta() { return horta; }
    public void setHorta(ZonaHorta horta) { this.horta = horta; }

    public ZonaSAF getSaf() { return saf; }
    public void setSaf(ZonaSAF saf) { this.saf = saf; }

    public ZonaPiqueteAnimal getPiquete() { return piquete; }
    public void setPiquete(ZonaPiqueteAnimal piquete) { this.piquete = piquete; }
}