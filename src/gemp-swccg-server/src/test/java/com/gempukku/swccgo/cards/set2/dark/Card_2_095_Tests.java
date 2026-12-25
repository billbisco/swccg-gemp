package com.gempukku.swccgo.cards.set2.dark;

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

/** Lt. Pol Treidum */
public class Card_2_095_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spy", "3_11");
                }},
                new HashMap<>() {{
                    put("card", "2_95");
                    put("control", "101_4");
                    put("bay", "1_285");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LtPolTreidumStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lt. Pol Treidum", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.A_NEW_HOPE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Lt. Pol Treidum is in the docking control room with an Undercover spy of ability 2 and draws this destiny. */
    private VirtualTableScenario GetDraw(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("control"));
        scn.MoveCardsToLocation(scn.GetDSCard("control"), scn.GetDSCard("card"), scn.GetLSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("spy").isUndercover());
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "cover");
        scn.DSChooseCard(scn.GetLSCard("spy"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void LtPolTreidumBreaksCoverWhenDestinyEqualsSpysAbilityOncePerControlPhase() {
        //test1: destiny 2 = ability 2 breaks the spy's cover
        //test2: only once in the control phase
        var scn = GetDraw(2);
        assertFalse(scn.GetLSCard("spy").isUndercover()); //test1
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test2
    }

    @Test
    public void LtPolTreidumDoesNotBreakCoverOnHigherOrLowerDestiny() {
        assertTrue(GetDraw(3).GetLSCard("spy").isUndercover());
        assertTrue(GetDraw(1).GetLSCard("spy").isUndercover());
    }

    @Test
    public void LtPolTreidumNeedsUndercoverSpyAtSameSiteInYourControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("control"));
        scn.MoveCardsToLocation(scn.GetDSCard("control"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSCard("control"), scn.GetLSCard("spy"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** Dark Side's battle total at Docking Bay 327 with a lone stormtrooper there. */
    private int GetPowerAtBay(boolean atControlRoom) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("control"));
        scn.MoveCardsToLocation(atControlRoom ? scn.GetDSCard("control") : scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("trooper"), scn.GetLSFiller(1));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("bay"));
        return scn.GetDSTotalPower();
    }

    @Test
    public void LtPolTreidumAddsTwoToTotalPowerAtDockingBayOnlyWhileInControlRoom() {
        assertEquals(1 + 2, GetPowerAtBay(true));
        assertEquals(1, GetPowerAtBay(false));
    }
}
