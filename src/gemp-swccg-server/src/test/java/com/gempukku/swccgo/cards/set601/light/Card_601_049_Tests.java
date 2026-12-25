package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lucky", "601_49");
                    put("lando", "201_1");
                    put("rebel", "1_28");
                    put("scoundrel", "1281_26");
                    put("yavin", "1_135");
                    put("bespin", "5_76");
                }},
                new HashMap<>(),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LadyLuckStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lucky").getBlueprint();

        assertEquals("Lady Luck", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
            add(Icon.NAV_COMPUTER);
            add(Icon.LEGACY_BLOCK_8);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BAUDO_CLASS_STAR_YACHT);
        }});
    }

    @Test
    public void LadyLuckScoundrelsDeployMinusOneAboard() {
        var scn = GetScenario();
        var lucky = scn.GetLSCard("lucky");
        var rebel = scn.GetLSCard("rebel");
        var scoundrel = scn.GetLSCard("scoundrel");
        var yavin = scn.GetLSCard("yavin");

        //test1: scoundrel; test2: another character
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, lucky);
        scn.MoveCardsToLSHand(scoundrel, rebel);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scoundrel);
        scn.LSChooseCard(lucky);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertEquals(force - (4 - 1), scn.GetLSForcePileCount()); //test1
        scn.DSPass();
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(lucky);
        scn.PassAllResponses();
        assertEquals(force - 3 - 1, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void LadyLuckRevealedFromHandDeploysWithCloudCityLandoFromReserveDeck() {
        var scn = GetScenario();
        var lucky = scn.GetLSCard("lucky");
        var lando = scn.GetLSCard("lando");
        var rebel = scn.GetLSCard("rebel");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLSHand(lucky);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(lando, rebel);
        scn.LSUseCardAction(lucky, "Reveal");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(lando);
        scn.PassAllResponses();
        assertAtLocation(yavin, lucky);
        assertTrue(scn.IsAboardAsPilot(lucky, lando));
    }

    @Test
    public void LadyLuckImmuneToAttritionWhileLandoPiloting() {
        var scn = GetScenario();
        var lucky = scn.GetLSCard("lucky");
        var lando = scn.GetLSCard("lando");
        var yavin = scn.GetLSCard("yavin");
        var bespin = scn.GetLSCard("bespin");

        //test1: without Lando; test2: less than 5; test3: less than 6 at Bespin
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(yavin, lucky);
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(0, modifiers.getImmunityToAttritionLessThan(scn.gameState(), lucky), scn.epsilon); //test1
        scn.BoardAsPilot(lucky, lando);
        assertEquals(5, modifiers.getImmunityToAttritionLessThan(scn.gameState(), lucky), scn.epsilon); //test2
        scn.MoveCardsToLocation(bespin, lucky);
        assertEquals(6, modifiers.getImmunityToAttritionLessThan(scn.gameState(), lucky), scn.epsilon); //test3
    }
}
