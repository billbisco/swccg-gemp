package com.gempukku.swccgo.cards.set221.light;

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

public class Card_221_065_Tests {
    /** Hunt For The Droid General outside the deck, so that the game does not start with it. */
    private static final StartingSetup OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "221_67"); // Hunt For The Droid General, your [Clone Army] objective
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grievous", "221_65"); // Grievous Will Run And Hide
                    put("anakin", "216_21"); // Anakin Skywalker, Jedi Knight, [Clone Army]
                    put("mace", "12_13"); // Mace Windu, not [Clone Army]
                    put("swamp", "12_80"); // Naboo: Swamp, an [Episode I] battleground
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("fett", "15_157"); // Boba Fett
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                    put("bunker", "8_160"); // Endor: Bunker, no battleground
                    put("courtyard", "12_172"); // Naboo: Theed Palace Courtyard, an [Episode I] battleground
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                OUTSIDE_DECK, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GrievousWillRunAndHideStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("grievous").getBlueprint();
        assertEquals("Grievous Will Run And Hide", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void GrievousWillRunAndHideDeploysOnBattlegroundOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveCardsToLSHand(scn.GetLSCard("grievous"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("grievous"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("bunker")));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("grievous")));
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl location) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), null, card, location, false, null, false, 0, null, false);
    }

    @Test
    public void GrievousWillRunAndHideMakesOnlyCloneArmyJediCheaperHere() {
        var scn = GetScenario();
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(market, scn.GetLSCard("grievous"));
        scn.MoveCardsToLSHand(scn.GetLSCard("anakin"), scn.GetLSCard("mace"));
        assertEquals(7, DeployCost(scn, scn.GetLSCard("anakin"), market), scn.epsilon);
        assertEquals(8, DeployCost(scn, scn.GetLSCard("anakin"), scn.GetLSStartingLocation()), scn.epsilon);
        assertEquals(9, DeployCost(scn, scn.GetLSCard("mace"), market), scn.epsilon);
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("grievous"));
        return scn;
    }

    /** Light Side battles these opponents at the starting site without battle destiny, up to the end of the battle or an optional choice of Dark Side about the Effect. */
    private void Battle(VirtualTableScenario scn, String light, String dark) {
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(light), scn.GetDSCard(dark));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        for (int i = 0; i < 60 && !scn.AwaitingDSBattlePhaseActions(); ++i) {
            if (scn.LSDecisionAvailable("battle destiny?"))
                scn.LSChooseNo();
            else if (scn.DSDecisionAvailable("battle destiny?"))
                scn.DSChooseNo();
            else if (scn.AwaitingDSBattleDamagePayment())
                scn.DSPayBattleDamageFromReserveDeck();
            else if (scn.AwaitingLSBattleDamagePayment())
                scn.LSPayBattleDamageFromReserveDeck();
            else if (scn.DSDecisionAvailable("optional") && scn.DSCardActionAvailable(scn.GetLSCard("grievous")))
                return;
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void GrievousWillRunAndHideRelocatesToYourObjectiveWhenYouWinBattleAnywhere() {
        var scn = GetPreparedScenario();
        Battle(scn, "anakin", "fett");
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("objective"), scn.GetLSCard("grievous")));
    }

    @Test
    public void GrievousWillRunAndHideMayBeRelocatedByOpponentWhoWonBattle() {
        var scn = GetPreparedScenario();
        //test1: opponent chooses an [Episode I] battleground
        var grievous = scn.GetLSCard("grievous");
        var courtyard = scn.GetDSCard("courtyard");
        scn.MoveLocationToTable(courtyard);
        Battle(scn, "wedge", "vader");
        scn.DSUseCardAction(grievous, "Relocate to a battleground");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("swamp"), courtyard)); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation())); //test1
        scn.DSChooseCard(courtyard);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(courtyard, grievous));
    }

    @Test
    public void GrievousWillRunAndHideStaysWhenOpponentDeclines() {
        var scn = GetPreparedScenario();
        Battle(scn, "wedge", "vader");
        assertTrue(scn.DSCardActionAvailable(scn.GetLSCard("grievous"), "Relocate to a battleground"));
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("grievous")));
    }

    /** What the Effect is on after Light Side Force drained at the Marketplace, or at the other starting site. */
    private boolean RelocatesAfterForceDrain(boolean here) {
        var scn = GetPreparedScenario();
        var site = here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("wedge"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.IsAttachedTo(scn.GetLSCard("objective"), scn.GetLSCard("grievous"));
    }

    @Test
    public void GrievousWillRunAndHideRelocatesToYourObjectiveOnlyWhenYouForceDrainedHere() {
        assertTrue(RelocatesAfterForceDrain(true));
        assertFalse(RelocatesAfterForceDrain(false));
    }
}
