package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ewok Spear */
public class Card_8_089_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_89"); // Ewok Spear
                    put("spearman", "8_12"); // Ewok Spearman
                    put("wicket", "8_32"); // Wicket
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("rockWart", "7_213"); // Rock Wart
                    put("trooper", "1_194"); // Stormtrooper
                    put("atst", "8_173"); // Tempest Scout 2
                    put("marquand", "8_106"); // Major Marquand
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("8_164"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EwokSpearStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ewok Spear", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.EWOK_WEAPON);
        }});
    }

    /** The Force used to deploy Ewok Spear on this Ewok. */
    private int GetForceUsed(String ewok) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("spearman"), scn.GetLSCard("wicket"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard(ewok));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(ewok), scn.GetLSCard("card")));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EwokSpearDeploysForTwoForceOnYourEwokOrFreeOnEwokSpearman() {
        assertEquals(2, GetForceUsed("wicket"));
        assertEquals(0, GetForceUsed("spearman"));
    }

    @Test
    public void EwokSpearAddsOneToPower() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wicket"));
        int power = scn.GetPower(scn.GetLSCard("wicket"));
        scn.AttachCardsTo(scn.GetLSCard("wicket"), scn.GetLSCard("card"));
        assertEquals(power + 1, scn.GetPower(scn.GetLSCard("wicket")));
    }

    /** Wicket (power 1 + 1 + 1 at Forest Clearing) with Ewok Spear battles a stormtrooper and Tempest Scout 2. */
    private VirtualTableScenario GetBattleScenario() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("wicket"), scn.GetDSCard("trooper"), scn.GetDSCard("atst"));
        scn.BoardAsPilot(scn.GetDSCard("atst"), scn.GetDSCard("marquand"));
        scn.AttachCardsTo(scn.GetLSCard("wicket"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(3, scn.GetPower(scn.GetLSCard("wicket")));
        return scn;
    }

    private void FireAt(VirtualTableScenario scn, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("atst")));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(1, force - scn.GetLSForcePileCount());
    }

    @Test
    public void EwokSpearMakesTargetPowerZeroWhenYourDestinyPlusEwoksPowerIsGreater() {
        var scn = GetBattleScenario();
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(5); // 3 + 3 > 5
        FireAt(scn, scn.GetDSCard("trooper"));
        assertEquals(0, scn.GetPower(scn.GetDSCard("trooper")));
        assertFalse(scn.GetDSCard("trooper").isHit());
    }

    @Test
    public void EwokSpearFailsWhenYourDestinyPlusEwoksPowerIsEqual() {
        var scn = GetBattleScenario();
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(6); // 3 + 3 = 6
        FireAt(scn, scn.GetDSCard("trooper"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
    }

    @Test
    public void EwokSpearLastsForRemainderOfTurn() {
        var scn = GetBattleScenario();
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(1);
        FireAt(scn, scn.GetDSCard("trooper"));
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(0, scn.GetPower(scn.GetDSCard("trooper")));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
    }

    @Test
    public void EwokSpearFailsWhenYourDestinyDrawFails() {
        var scn = GetBattleScenario();
        scn.PrepareDSDestiny(1);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        FireAt(scn, scn.GetDSCard("trooper"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
    }

    @Test
    public void EwokSpearSucceedsWhenOpponentsDestinyDrawFails() {
        var scn = GetBattleScenario();
        scn.PrepareLSDestiny(1);
        scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        FireAt(scn, scn.GetDSCard("trooper"));
        assertEquals(0, scn.GetPower(scn.GetDSCard("trooper")));
    }

    private float GetFerocity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getFerocity(scn.gameState(), scn.GetDSCard("rockWart"), null);
    }

    @Test
    public void EwokSpearMakesCreaturesFerocityZero() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("wicket"));
        scn.AttachCardsTo(scn.GetLSCard("wicket"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rockWart"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate attack on creature");
        scn.PassAllResponses();
        assertTrue(GetFerocity(scn) > 0);
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("rockWart"));
        scn.PassAllResponses();
        assertEquals(0, GetFerocity(scn), VirtualTableScenario.epsilon);
    }
}
