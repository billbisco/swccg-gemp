package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_213_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "213_27");
                    put("greedo", "2_89");
                    put("smuggler", "1_190");
                    put("margo", "213_9");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void FirstLightReceptionAreaStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("First Light: Reception Area", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario Table(boolean light, String... keys) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        for (String key : keys) scn.MoveCardsToLocation(scn.GetDSCard("card"), light ? scn.GetLSCard(key) : scn.GetDSCard(key));
        return scn;
    }

    private float DarkForceGeneration(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("card"), scn.DS);
    }

    private float LightForceDrain(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS);
    }

    @Test
    public void FirstLightReceptionAreaAddsOneForceGenerationForYourUniqueAlienAndTwoForMargo() {
        assertEquals(2, DarkForceGeneration(Table(false)), 0.01);
        assertEquals(2, DarkForceGeneration(Table(true, "han")), 0.01);
        assertEquals(3, DarkForceGeneration(Table(false, "greedo")), 0.01);
        assertEquals(4, DarkForceGeneration(Table(false, "margo")), 0.01);
    }

    @Test
    public void FirstLightReceptionAreaMakesLightSideForceDrainMinusOneOrPlusOneWithYourSmugglerHere() {
        assertEquals(1, LightForceDrain(Table(true, "luke")), 0.01);
        assertEquals(3, LightForceDrain(Table(true, "han")), 0.01);
    }

    @Test
    public void FirstLightReceptionAreaIgnoresOpponentsSmugglerForLightSideForceDrain() {
        assertEquals(1, LightForceDrain(Table(false, "smuggler")), 0.01);
    }

}
