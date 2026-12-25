package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_093_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fault", "7_93");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("lando", "5_5");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void ItsNotMyFaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fault").getBlueprint();

        assertEquals("It's Not My Fault!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    /** Dark Side battles Han, Luke and a Rebel Trooper; returns the Force used to make the character immune. */
    private int ForceUsedFor(VirtualTableScenario scn, String name) {
        var fault = scn.GetLSCard("fault");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        var character = scn.GetLSCard(name);
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        scn.MoveCardsToLSHand(fault);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.DSUseCardAction(site, "Initiate battle");
        assertTrue(Offered(scn, VirtualTableScenario.LS, fault));
        scn.LSPlayCard(fault);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("lando"))); //not present
        scn.LSChooseCard(character);
        scn.PassAllResponses();
        assertTrue(scn.IsImmuneToAttrition(character));
        assertInZone(Zone.USED_PILE, fault);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ItsNotMyFaultMayNotBePlayedWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var fault = scn.GetLSCard("fault");
        var han = scn.GetLSCard("han");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, han);
        scn.MoveCardsToLSHand(fault);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        assertFalse(Offered(scn, VirtualTableScenario.LS, fault));
    }

    @Test
    public void ItsNotMyFaultMakesCharacterImmuneToAttritionForForceEqualToItsAbilityOrFreeIfHan() {
        var scn = GetScenario();
        //test1: Luke: 4
        //test2: Rebel Trooper: 1
        //test3: Han: free
        //test4: only for the remainder of the battle
        assertEquals(4, ForceUsedFor(GetScenario(), "luke")); //test1
        assertEquals(1, ForceUsedFor(GetScenario(), "rebel")); //test2
        assertEquals(0, ForceUsedFor(scn, "han")); //test3
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("han"))); //test4
    }
}
