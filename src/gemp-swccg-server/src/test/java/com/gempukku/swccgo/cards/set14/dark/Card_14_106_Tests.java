package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_14_106_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spy", "6_43");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("away", "14_106");
                    put("droid", "14_80");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void TakeThemAwayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("away").getBlueprint();

        assertEquals("Take Them Away", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TakeThemAwaySubtractsOneFromBattleDestinyAsUsedInterrupt() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var away = scn.GetDSCard("away");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(away);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        scn.PassAllResponses();
        scn.LSChooseYes();
        assertTrue(Offered(scn, VirtualTableScenario.DS, away));
        scn.DSPlayCard(away, "Subtract 1");
        scn.PassAllResponsesUntil("battle destiny?");
        assertEquals(4, scn.GetLSTotalDestiny());
        assertInZone(Zone.TOP_OF_USED_PILE, away);
    }

    /** Light Side's control phase with an undercover spy (deploy cost 3) at the site. */
    private VirtualTableScenario GetSpyScenario(String companion, int force) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("spy"), scn.GetDSCard(companion));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.MoveCardsToDSHand(scn.GetDSCard("away"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        return scn;
    }

    @Test
    public void TakeThemAwayBreaksCoverOfSpyForForceEqualToDeployCost() {
        var scn = GetSpyScenario("droid", 3);
        var away = scn.GetDSCard("away");
        assertTrue(scn.GetLSCard("spy").isUndercover());
        scn.DSPlayCard(away, "cover");
        scn.DSChooseCard(scn.GetLSCard("spy"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("spy").isUndercover());
        assertEquals(0, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, away);
    }

    @Test
    public void TakeThemAwayNeedsBattleDroidOrNeimoidianAndEnoughForce() {
        assertFalse(PlayAvailable(GetSpyScenario("stormtrooper", 3)));
        assertFalse(PlayAvailable(GetSpyScenario("droid", 2)));
    }

    private boolean PlayAvailable(VirtualTableScenario scn) {
        return scn.DSCardPlayAvailable(scn.GetDSCard("away"));
    }

    @Test
    public void TakeThemAwayMayNotBreakCoverInYourOwnControlPhase() {
        var scn = GetSpyScenario("droid", 3);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(PlayAvailable(scn));
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
