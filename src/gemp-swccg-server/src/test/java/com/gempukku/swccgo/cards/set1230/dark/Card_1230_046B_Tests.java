package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Battle;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_046B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("outflank", "1230_46");
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("outflank").getBlueprint();
        assertEquals("Outflank", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CardStaysInHandUntilPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("outflank");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, card.getZone());
        assertEquals(6, scn.GetDestiny(card), scn.epsilon);
    }

    /** Luke (3) starts a battle at Marketplace; Vader is at the related Cantina, Tarkin at Chasm Walkway. */
    private VirtualTableScenario Battle(String initiator, String defender, int yourForce, int theirForce) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard(defender));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetDSCard(defender.equals("vader") ? "stormtrooper" : "vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tarkin"));
        scn.MoveCardsToDSHand(scn.GetDSCard("outflank"));
        scn.SkipToTurn(initiator, 1);
        scn.SkipToPhase(Phase.BATTLE);
        boolean light = initiator.equals(scn.LS);
        scn.EnsureLSForcePile(theirForce + 1);
        scn.EnsureDSForcePile(yourForce + 1);
        scn.DrainLSForcePileTo(theirForce + (light ? 1 : 0));
        scn.DrainDSForcePileTo(yourForce + (light ? 0 : 1));
        scn.InitiateBattle(initiator, site);
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")
                && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("outflank"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private void RelocateVader(VirtualTableScenario scn, String text) {
        scn.DSPlayCard(scn.GetDSCard("outflank"), text);
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("tarkin")));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("outflank"));
    }

    @Test
    public void OutflankRelocatesYourCharacterFromRelatedLocationToTheBattleForOneForce() {
        var scn = Battle(VirtualTableScenario.LS, "stormtrooper", 1, 1);
        RelocateVader(scn, "Use 1 Force");
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void OutflankMayMakeOpponentUseTheForce() {
        var scn = Battle(VirtualTableScenario.LS, "stormtrooper", 1, 1);
        RelocateVader(scn, "Make opponent use 1 Force");
        assertEquals(1, scn.GetDSForcePileCount());
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void OutflankNeedsAPlayerWhoCanUseForce() {
        var scn = Battle(VirtualTableScenario.LS, "stormtrooper", 0, 0);
        assertFalse(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("outflank")));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void OutflankNeedsOpponentToHaveMorePower() {
        var scn = Battle(VirtualTableScenario.LS, "vader", 1, 1);
        assertFalse(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("outflank")));
    }

    @Test
    public void OutflankIsNotPlayableWhenYouInitiateBattle() {
        var scn = Battle(VirtualTableScenario.DS, "stormtrooper", 1, 1);
        assertFalse(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("outflank")));
    }
}
