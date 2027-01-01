package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dioxis */
public class Card_12_147_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("obi", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "12_147"); // Dioxis
                    put("vader", "1_168"); // Darth Vader
                    put("exterior", "1_295"); // Tatooine: Mos Eisley
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_290"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DioxisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dioxis", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Qui-Gon, Han and (if wanted) Obi-Wan are with Vader, in the Cantina (interior battleground) or at an exterior site; it is your deploy phase and you have this much Force. */
    private VirtualTableScenario GetJediScenario(boolean twoJedi, boolean interior, int force) {
        var scn = GetScenario();
        var site = interior ? scn.GetDSStartingLocation() : scn.GetDSCard("exterior");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("exterior"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        if (twoJedi)
            scn.MoveCardsToLocation(site, scn.GetLSCard("obi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void DioxisUsesTwoForceToKeepTwoJediOutOfBattleForRemainderOfTurn() {
        var scn = GetJediScenario(true, true, 3);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Target two opponent's Jedi");
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCards(scn.GetLSCard("quigon"), scn.GetLSCard("obi"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("han"), scn.GetDSCard("vader")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("quigon")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("obi")));
    }

    @Test
    public void DioxisJediMayBattleAgainOnTheNextTurn() {
        var scn = GetJediScenario(true, true, 3);
        scn.DSPlayCard(scn.GetDSCard("card"), "Target two opponent's Jedi");
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCards(scn.GetLSCard("quigon"), scn.GetLSCard("obi"));
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("quigon"), scn.GetLSCard("obi")));
    }

    private boolean MayTargetTwoJedi(boolean twoJedi, boolean interior, int force) {
        var scn = GetJediScenario(twoJedi, interior, force);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "Cancel Jedi's game text"));
        return scn.DSCardPlayAvailable(scn.GetDSCard("card"), "Target two opponent's Jedi");
    }

    @Test
    public void DioxisNeedsTwoJediAtAnInteriorBattlegroundAndTwoForce() {
        assertTrue(MayTargetTwoJedi(true, true, 2));
        assertFalse(MayTargetTwoJedi(false, true, 2));
        assertFalse(MayTargetTwoJedi(true, false, 2));
        assertFalse(MayTargetTwoJedi(true, true, 1));
    }

    /** Obi-Wan's game text makes him immune to attrition < 5. */
    private boolean HasObiWansImmunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("obi")) == 5;
    }

    private VirtualTableScenario CancelObiWansGameText(int destiny) {
        var scn = GetJediScenario(true, true, 3);
        assertTrue(HasObiWansImmunity(scn));
        if (destiny >= 0)
            scn.PrepareDSDestiny(destiny);
        else
            scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel Jedi's game text");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("quigon"), scn.GetLSCard("obi")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("han")));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DioxisCancelsJedisGameTextForRemainderOfTurnWhenDestinyExceedsTwo() {
        var scn = CancelObiWansGameText(3);
        assertFalse(HasObiWansImmunity(scn));
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(HasObiWansImmunity(scn));
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertTrue(HasObiWansImmunity(scn));
    }

    @Test
    public void DioxisDoesNotCancelJedisGameTextWhenDestinyIsTwoOrFails() {
        var two = CancelObiWansGameText(2);
        assertTrue(HasObiWansImmunity(two));
        var failed = CancelObiWansGameText(-1);
        assertTrue(HasObiWansImmunity(failed));
    }
}
