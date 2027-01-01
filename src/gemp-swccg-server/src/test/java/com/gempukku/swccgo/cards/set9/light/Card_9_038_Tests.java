package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Menace Fades */
public class Card_9_038_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_38"); // Menace Fades
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("xwing", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                    put("senate", "12_75"); // Coruscant: Galactic Senate
                    put("council", "12_76"); // Coruscant: Jedi Council Chamber
                    put("coruscantbay", "12_74"); // Coruscant: Docking Bay
                    put("mos", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MenaceFadesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Menace Fades", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetDrain(String... controlled) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        int i = 0;
        for (String location : controlled) {
            scn.MoveLocationToTable(scn.GetLSCard(location));
            scn.MoveCardsToLocation(scn.GetLSCard(location), scn.GetLSCard(location.equals("tatooine") ? "xwing" : i++ == 0 ? "luke" : i == 2 ? "leia" : "obiwan"));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void MenaceFadesLetsForceDrainBonusesStandWithoutTheNeededLocations() {
        assertEquals(2, GetDrain());
        assertEquals(2, GetDrain("tatooine"));
        assertEquals(2, GetDrain("senate", "council"));
    }

    @Test
    public void MenaceFadesCancelsOpponentsForceDrainBonusesWithBattlegroundSiteAndBattlegroundSystem() {
        assertEquals(1, GetDrain("mos", "tatooine"));
    }

    @Test
    public void MenaceFadesCancelsOpponentsForceDrainBonusesWithThreeCoruscantOrDeathStarLocations() {
        assertEquals(1, GetDrain("senate", "council", "coruscantbay"));
    }
}
