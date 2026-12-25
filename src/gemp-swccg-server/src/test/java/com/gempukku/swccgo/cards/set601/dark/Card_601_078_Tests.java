package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_078_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lsEndor", "8_68");
                }},
                new HashMap<>() {{
                    put("shield", "601_78");
                    put("endor", "8_157");
                    put("ozzel", "3_82");
                    put("piett", "9_98");
                    put("veers", "3_87");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("strikeTeam", "8_78");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                },
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EndorShieldStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Endor Shield", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        assertTrue(card.isLegacy());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EndorShieldCancelsOpponentsForceGenerationAtEndorUnlessRebelStrikeTeamOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        var endor = scn.GetDSCard("endor");
        var strikeTeam = scn.GetLSCard("strikeTeam");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.LS), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(shield);
        assertEquals(0, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.LS), scn.epsilon);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.DS), scn.epsilon);
        scn.MoveCardsToLSSideOfTable(strikeTeam);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.LS), scn.epsilon);
    }

    @Test
    public void EndorShieldTakesAnAdmiralExceptPiettOrAGeneralIntoHandTwicePerGame() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        var ozzel = scn.GetDSCard("ozzel");
        var piett = scn.GetDSCard("piett");
        var veers = scn.GetDSCard("veers");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(piett, trooper, ozzel, veers);
        int choices = 2;
        for (var card : new PhysicalCardImpl[]{ozzel, veers}) {
            scn.DSUseCardAction(shield, "Take admiral or general");
            scn.PassAllResponses();
            assertEquals(choices--, scn.DSGetSelectableCount());
            scn.DSChooseCard(card);
            scn.PassAllResponses();
            assertInHand(card);
            scn.LSPass();
        }
        assertFalse(scn.DSCardActionAvailable(shield));
    }

    @Test
    public void EndorShieldRaisesYourConvertedEndorSystemToTheTop() {
        var scn = GetScenario();
        var lsEndor = scn.GetLSCard("lsEndor");
        var shield = scn.GetDSCard("shield");
        var endor = scn.GetDSCard("endor");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.MoveLocationToTable(endor);
        scn.MoveCardsToLSHand(lsEndor);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(lsEndor);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, endor.getZone());
        assertEquals(Zone.CONVERTED_LOCATIONS, lsEndor.getZone());
    }
}
