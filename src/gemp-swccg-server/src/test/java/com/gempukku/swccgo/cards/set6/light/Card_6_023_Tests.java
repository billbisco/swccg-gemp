package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kitonak", "6_23");
                    put("max", "6_28");
                    put("figrin", "1_9");
                    put("rebel", "1_28");
                    put("desert", "6_85");
                    put("dunesea", "1_130");
                }},
                new HashMap<>() {{
                    put("storm", "1_247");
                    put("whirl", "6_148");
                    put("generic", "7_281");
                    put("system", "2_146");
                }},
                20, 20,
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
    public void KitonakStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kitonak").getBlueprint();

        assertEquals("Kitonak", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.KITONAK, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
    }

    @Test
    public void KitonakIsPowerPlusOneAtTatooineSiteOrPlusTwoAtAnyDesert() {
        var scn = GetScenario();
        var kitonak = scn.GetLSCard("kitonak");
        var genericDesert = scn.GetDSCard("generic");
        var tatooineDesert = scn.GetLSCard("desert");
        scn.MoveCardsToDSHand(genericDesert);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveLocationToTable(tatooineDesert);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), kitonak);
        assertEquals(1, scn.GetPower(kitonak));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), kitonak);
        assertEquals(2, scn.GetPower(kitonak));
        //one or the other, not both
        scn.MoveCardsToLocation(tatooineDesert, kitonak);
        assertEquals(3, scn.GetPower(kitonak));

        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(genericDesert);
        scn.DSChooseCard(scn.GetDSCard("system"));
        scn.PassAllResponses();
        scn.MoveCardsToLocation(genericDesert, kitonak);
        assertEquals(3, scn.GetPower(kitonak));
    }

    @Test
    public void KitonakMayNotBeTargetedByGravelStorm() {
        var scn = GetScenario();
        var storm = scn.GetDSCard("storm");
        var duneSea = scn.GetLSCard("dunesea");
        scn.MoveCardsToDSHand(storm);
        scn.StartGame();
        scn.MoveLocationToTable(duneSea);
        scn.MoveCardsToLocation(duneSea, scn.GetLSCard("kitonak"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(storm));
        scn.MoveCardsToLocation(duneSea, scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(storm));
    }

    @Test
    public void KitonakIsNotMissingAtSandwhirl() {
        var scn = GetScenario();
        var kitonak = scn.GetLSCard("kitonak");
        var rebel = scn.GetLSCard("rebel");
        var whirl = scn.GetDSCard("whirl");
        var desert = scn.GetLSCard("desert");
        scn.MoveCardsToDSHand(whirl);
        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, kitonak, rebel);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(whirl);
        scn.DSChooseCard(desert);
        scn.PassAllResponses();
        scn.DSChooseAction("Choose starting direction");
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertTrue(rebel.isMissing());
        assertFalse(kitonak.isMissing());
    }

    @Test
    public void KitonakIgnoresDesertLandspeedRequirements() {
        var scn = GetScenario();
        var desert = scn.GetLSCard("desert");
        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, scn.GetLSCard("kitonak"), scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("kitonak")));
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("rebel")));
    }

    @Test
    public void KitonakIsImmuneToAttritionLessThanNumberOfYourMusiciansPresent() {
        var scn = GetScenario();
        var kitonak = scn.GetLSCard("kitonak");
        var querying = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), kitonak, scn.GetLSCard("rebel"));
        assertEquals(1, querying.getImmunityToAttritionLessThan(scn.gameState(), kitonak), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("max"));
        assertEquals(2, querying.getImmunityToAttritionLessThan(scn.gameState(), kitonak), scn.epsilon);
        //elsewhere is not present
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("figrin"));
        assertEquals(2, querying.getImmunityToAttritionLessThan(scn.gameState(), kitonak), scn.epsilon);
    }
}
