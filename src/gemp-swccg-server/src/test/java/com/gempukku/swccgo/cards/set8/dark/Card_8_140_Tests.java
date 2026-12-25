package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_140_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("card", "8_140");
                    put("tk1", "1_194");
                    put("tk2", "1_194");
                    put("gun1", "1_317");
                    put("gun2", "1_317");
                    put("atat", "3_156");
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
    public void DontMoveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Don't Move!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side initiates a battle against Luke with two Stormtroopers, one or both armed. */
    private VirtualTableScenario StartBattle(boolean bothArmed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("tk1"), scn.GetDSCard("tk2"));
        scn.AttachCardsTo(scn.GetDSCard("tk1"), scn.GetDSCard("gun1"));
        if (bothArmed)
            scn.AttachCardsTo(scn.GetDSCard("tk2"), scn.GetDSCard("gun2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        return scn;
    }

    private VirtualTableScenario Play(int destiny) {
        var scn = StartBattle(true);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")))
            scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DontMoveHasNoEffectOnDestinyTwo() {
        var scn = Play(2);
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void DontMoveResetsPowerToZeroForRestOfTurnOnDestinyThreeOrFour() {
        for (int destiny : new int[]{3, 4}) {
            var scn = Play(destiny);
            assertEquals(0, scn.GetPower(scn.GetLSCard("luke")));
            assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            scn.PassAllResponses();
        }
    }

    @Test
    public void DontMoveCapturesTargetOnDestinyFive() {
        var scn = Play(5);
        scn.DSChooseSeizeCaptive();
        scn.DSChooseCard(scn.GetDSCard("tk1"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isCaptive());
    }

    @Test
    public void DontMoveRequiresTwoArmedTroopers() {
        var scn = StartBattle(false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void DontMoveRequiresBothArmedTroopersToBePresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("tk1"), scn.GetDSCard("atat"));
        scn.BoardAsPassenger(scn.GetDSCard("atat"), scn.GetDSCard("tk2"));
        scn.AttachCardsTo(scn.GetDSCard("tk1"), scn.GetDSCard("gun1"));
        scn.AttachCardsTo(scn.GetDSCard("tk2"), scn.GetDSCard("gun2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
