package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_5_149_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("telepathy", "5_149");
                    put("vader", "1_168");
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
    public void ProjectiveTelepathyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("telepathy").getBlueprint();

        assertEquals("Projective Telepathy", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void playAgainstBattle(VirtualTableScenario scn) {
        var telepathy = scn.GetDSCard("telepathy");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, vader);
        scn.MoveCardsToDSHand(telepathy);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.DSPlayCard(telepathy, "cancel battle");
        scn.PassAllResponses();
    }

    @Test
    public void ProjectiveTelepathyMakesOpponentUseTwoForceToKeepBattle() {
        var scn = GetScenario();
        playAgainstBattle(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSChoose("Use 2 Force");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void ProjectiveTelepathyCancelsBattleIfOpponentChooses() {
        var scn = GetScenario();
        playAgainstBattle(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSChoose("Cancel battle");
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void ProjectiveTelepathyCancelsForceDrainWhenOpponentDoesNotHaveTwoForce() {
        var scn = GetScenario();
        var telepathy = scn.GetDSCard("telepathy");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToDSHand(telepathy);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.LSForceDrainAt(site);
        scn.DSPlayCard(telepathy, "cancel drain");
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertFalse(scn.IsActiveForceDrain());
    }
}
