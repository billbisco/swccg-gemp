package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_84");
                    put("cracken", "9_8");
                    put("field", "4_81");
                    put("bespin", "5_76");
                    put("transport", "3_65");
                    put("biggs", "1_3");
                }},
                new HashMap<>() {{
                    put("coruscant", "7_275");
                    put("kessel", "1_288");
                }},
                60, 60,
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
    public void Tala1StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tala 1", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void Tala1PowerAndManeuverPlusTwoAtOpponentsNonBattlegroundSystemOrAnySector() {
        var scn = GetScenario();
        var coruscant = scn.GetDSCard("coruscant");
        var kessel = scn.GetDSCard("kessel");
        var bespin = scn.GetLSCard("bespin");
        var field = scn.GetLSCard("field");
        var card = scn.GetLSCard("card");
        var cracken = scn.GetLSCard("cracken");

        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(coruscant, card);
        scn.BoardAsPilot(card, cracken);
        int pilotAdds = scn.GetPower(card) - 4;
        assertEquals(6, scn.GetManeuver(card));
        scn.MoveCardsToLocation(kessel, card);
        assertEquals(2 + pilotAdds, scn.GetPower(card));
        assertEquals(4, scn.GetManeuver(card));
        scn.MoveCardsToLocation(bespin, card);
        assertEquals(4, scn.GetManeuver(card));
        scn.MoveCardsToLocation(field, card);
        assertEquals(4 + pilotAdds, scn.GetPower(card));
        assertEquals(6, scn.GetManeuver(card));
    }

    @Test
    public void Tala1ImmuneToAttritionLessThanFourOnlyWithColonelCrackenPiloting() {
        var scn = GetScenario();
        var kessel = scn.GetDSCard("kessel");
        var card = scn.GetLSCard("card");
        var biggs = scn.GetLSCard("biggs");
        var cracken = scn.GetLSCard("cracken");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, card);
        scn.BoardAsPilot(card, biggs);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
        scn.MoveCardsToLSHand(biggs);
        scn.BoardAsPilot(card, cracken);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
    }

    @Test
    public void Tala1MayBeCarriedLikeAVehicle() {
        var scn = GetScenario();
        var kessel = scn.GetDSCard("kessel");
        var transport = scn.GetLSCard("transport");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, transport);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(card, transport);
        assertTrue(scn.IsAttachedTo(transport, card));
    }
}
